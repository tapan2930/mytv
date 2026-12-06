# LocalCast (My TV)

**LocalCast** is a local-network media casting, remote control, and APK sideloading suite for Android phones and Android TV—requiring no internet connection, cloud relay, or Google Cast / Play Services.

The repository contains two companion Android apps and two shared core modules:

- **Phone Server (`:app-phone` — *My TV*, `pro.tapan.mytvServer`)**: Turns an Android phone into a local HTTP/WebSocket media server, remote control, and APK sender running inside a foreground service (`LocalServerForegroundService`).
- **TV Client (`:app-tv` — *My TV Client*, `pro.tapan.mytvClient`)**: An Android TV Leanback app that auto-discovers phones on the LAN, browses the phone's shared library, streams video/audio/photos with Media3 (ExoPlayer), syncs queues and playback state, and receives/installs sideloaded APKs.

---

## Features

### Phone App (`My TV`)
- **Local Media Server**: Indexes local videos, audio, photos, and documents via Android `MediaStore` (with directory fallback and user-configurable folder/media-type filters).
- **Foreground Service & Quick Settings Tile**: Runs persistently with `WakeLock`, low-latency/high-perf `WifiLock`, `MediaSessionCompat` lock-screen/notification playback controls, and a Quick Settings tile (`ServerTileService`) showing live `IP:port`.
- **TV Remote & Queue Control**: Cast individual items, manage the playback queue, send playback/volume commands, and send D-Pad navigation events (`UP`, `DOWN`, `LEFT`, `RIGHT`, `CENTER`, `BACK`) to the TV UI.
- **APK Sideloading**: Share local APK files or installed apps to the TV with SHA-256 integrity verification and live install-status feedback.

### Android TV App (`My TV Client`)
- **Zero-Config Discovery & Auto-Reconnect**: Discovers servers via mDNS, UDP broadcast beacons, or `/24` subnet probing, and caches the paired server and session token in DataStore for automatic reconnection.
- **Media3 / ExoPlayer Playback**: Hardware/software decoder fallback (`DefaultRenderersFactory`), audio & subtitle track switching, format/channel badges (e.g., `5.1`, `7.1`), auto-fullscreen, and an optional external player handoff.
- **Pull Browsing & Playback History**: Browse the paired phone's media library directly from the TV, view quantized video scrub thumbnails, and resume from per-server playback history (up to 30 unpinned entries per server plus pinned favorites).
- **Safe APK Installer**: Downloads offered APKs to TV storage, verifies SHA-256 checksums, blocks accidental version downgrades, indexes APKs in `MediaStore.Downloads`, and launches Android's `PackageInstaller` flow.

---

## Project Structure

```text
.
├── app-phone/          # Phone server & remote app (pro.tapan.mytvServer)
├── app-tv/             # Android TV client & player app (pro.tapan.mytvClient)
├── core/
│   ├── model/          # Shared @Serializable models & SocketMessage protocol
│   └── network/        # Ktor HTTP/WS server & client, mDNS/UDP/subnet discovery, DataStore
├── gradle/
│   └── libs.versions.toml
└── .github/workflows/  # CI debug builds & signed SemVer release pipeline
```

| Module | Namespace / App ID | Min / Target SDK | Key Responsibilities |
| :--- | :--- | :--- | :--- |
| `:app-phone` | `com.localcast.phone` / `pro.tapan.mytvServer` | 26 / 35 | Foreground server service, Quick Settings tile, `MediaStore` scanner, phone UI & remote |
| `:app-tv` | `com.localcast.tv` / `pro.tapan.mytvClient` | 26 / 35 | Leanback UI, Media3 ExoPlayer (`TvPlayerManager`), `TvApkDownloadManager`, `TvPackageInstaller` |
| `:core:network` | `com.localcast.core.network` | 24 / 35 | `LocalHttpServer`, `LocalTvClient`, `NsdAdvertiser`/`NsdDiscoverer`, `SubnetFastProbe`, `SettingsRepository` |
| `:core:model` | `com.localcast.core.model` | 24 / 35 | `MediaItem`, `DeviceSpecs`, `PlaybackState`, `PlaybackCommand`, `PlaylistCommand`, `SocketMessage` |

---

## Network Architecture & Protocols

LocalCast operates entirely over local Wi-Fi or Ethernet LAN (cleartext HTTP/WebSockets on local interfaces) using three protocol layers: **Discovery**, **Control & Sync (WebSocket)**, and **Media/APK Transfer (HTTP)**.

### Ports Overview

| Port | Transport | Protocol | Purpose |
| :--- | :--- | :--- | :--- |
| `5353` | UDP Multicast | **mDNS / DNS-SD** | Primary zero-config service advertisement & discovery (`_localcast._tcp`) |
| `8845` | UDP Broadcast | **LocalCast UDP Beacon** | Fallback discovery broadcast to `255.255.255.255` when routers filter mDNS |
| `8844` *(default)* | TCP | **HTTP/1.1 & WebSocket** | Embedded Ktor CIO server for REST APIs, byte-range streaming, APK transfer, and `/ws` |

---

### 1. Service Discovery Protocols

Home routers and mesh Wi-Fi networks frequently block or drop multicast mDNS packets. To keep discovery reliable, LocalCast combines three mechanisms in `core/network`:

#### A. mDNS / DNS-SD (`NsdAdvertiser` & `NsdDiscoverer`)
- Uses Android's `NsdManager` (`NsdManager.PROTOCOL_DNS_SD`) with service type **`_localcast._tcp`**.
- The phone advertises `LocalCast-<first 8 chars of deviceName>` on the active server port (default `8844`) with DNS-SD TXT attributes:
  - `deviceName`
  - `deviceId`
- Both phone and TV acquire a `WifiManager.MulticastLock` so the Wi-Fi hardware does not filter out multicast discovery frames.
- The TV queues discovered services and resolves host IP, port, and TXT attributes sequentially to avoid `NsdManager` concurrent-resolve errors.

#### B. UDP Broadcast Beacon (`UdpBeaconBroadcaster` & `UdpBeaconReceiver`)
- Runs alongside mDNS as an automatic fallback.
- Every **2,000 ms**, the phone broadcasts a UTF-8 JSON datagram to `255.255.255.255:8845`:
  ```json
  {
    "service": "LocalCast",
    "name": "Pixel 8",
    "port": 8844,
    "ip": "192.168.1.42"
  }
  ```
- The TV listens on UDP port `8845` and merges discovered hosts into the same `discoveredPhones` stream as mDNS.

#### C. `/24` Subnet Fast Probe (`SubnetFastProbe`)
- Triggered on demand from the TV connection screen when neither mDNS nor UDP broadcast reaches the TV (e.g., AP client isolation with allowed unicast).
- Scans `.1` through `.254` on the device's `/24` subnet with bounded concurrency (`Semaphore(32)`):
  1. Opens a TCP socket to `<ip>:8844` with a `600 ms` timeout.
  2. If the port is open, requests `GET http://<ip>:8844/api/status` (`800 ms` timeout) and verifies `"service": "LocalCastPhoneServer"`.

---

### 2. WebSocket Control & Sync Protocol (`/ws`)

Real-time control, queue synchronization, and APK offers run over a persistent WebSocket connection at `ws://<phone-ip>:<port>/ws` powered by **Ktor CIO** and serialized as JSON text frames via `kotlinx.serialization` (`SocketMessage` sealed hierarchy in `core/model`).

- **Heartbeat**: Server and client configure WebSocket `pingPeriod = 3s` and `timeout = 4s`, alongside explicit `SocketMessage.Ping` / `SocketMessage.Pong` messages.

#### Connection & Authentication Flow

```text
TV Client (LocalTvClient)                   Phone Server (LocalHttpServer)
         |                                                |
         |--- WebSocket Connect (/ws) ------------------->|
         |--- AuthRequest(token, clientName, "AndroidTV")->|
         |                                                |  Validate password ("cast123" default)
         |                                                |  or saved session token
         |<-- AuthResponse(success, sessionToken,         |
         |                 serverDeviceName, serverId) ---|
         |--- DeviceInfo(DeviceSpecs) ------------------->|
         |--- PlaylistAction(REQUEST_SYNC) -------------->|
         |<-- PlaylistUpdate(items, currentIndex) --------|
```

#### Message Types (`SocketMessage`)

| Message | Direction | Purpose |
| :--- | :--- | :--- |
| `AuthRequest` / `AuthResponse` | TV ↔ Phone | Password or token authentication; issues `sessionToken` & `serverDeviceId` for auto-reconnect |
| `DeviceInfo` | TV ↔ Phone | Exchanges `DeviceSpecs` (device name, model, `supportedAbis`, `freeStorageBytes`, `appVersionCode`) |
| `PlayMedia` | Phone → TV | Instructs TV to play a `MediaItem` at `streamUrl` from `startPositionMs` |
| `ControlCommand` | Phone ↔ TV | Playback (`PLAY`, `PAUSE`, `SEEK`, `STOP`, `SEEK_FORWARD`, `SEEK_BACKWARD`, `NEXT`, `PREVIOUS`), volume (`VOLUME_UP`, `VOLUME_DOWN`, `SET_VOLUME`), and D-Pad remote keys (`DPAD_UP/DOWN/LEFT/RIGHT/CENTER`, `BACK`) |
| `StateUpdate` | TV → Phone | Reports `PlaybackState` (`isPlaying`, `positionMs`, `durationMs`, `currentMediaId`, `title`, `volume`, `isEnded`) |
| `PlaylistUpdate` / `PlaylistAction` | Phone ↔ TV | Queue sync and actions (`PLAY_INDEX`, `REMOVE_INDEX`, `REQUEST_SYNC`, `CAST_MEDIA_ID`, `ADD_MEDIA_ID`) |
| `ApkTransferOffer` / `ApkTransferAccept` | Phone ↔ TV | Offers an APK with `packageName`, `appName`, `versionCode`, `sizeBytes`, `sha256`, and `supportedAbis` |
| `InstallStatusUpdate` | TV → Phone | Reports install progress (`OFFERED`, `DOWNLOADING`, `VERIFYING`, `PROMPTING_USER`, `INSTALLED`, `FAILED`) |
| `Ping` / `Pong` | TV ↔ Phone | Application-level keepalive |

---

### 3. HTTP REST & Streaming Endpoints

The phone runs an embedded Ktor CIO server (`LocalHttpServer`) bound to `0.0.0.0:<port>` (default `8844`) with `PartialContent` (`maxRangeCount = 10`), `CORS`, `ContentNegotiation` (JSON), and `StatusPages`.

| Method & Path | Auth | Protocol Details |
| :--- | :--- | :--- |
| `GET /api/status` | None | Returns `{"status": "online", "service": "LocalCastPhoneServer", "deviceName": "..."}` for probe verification |
| `GET /api/media/list?type=...` | Bearer / `X-Auth-Token` | Returns JSON `List<MediaItem>`; optional `type` filter (`ALL`, `VIDEO`, `AUDIO`, `IMAGE`, `DOCUMENT`) |
| `GET /api/media/stream/{id}` | None | Serves the media file with `Accept-Ranges: bytes` and **HTTP 206 Partial Content** support for ExoPlayer seeking |
| `GET /api/media/thumbnail/{id}?timeMs=...` | None | Extracts a scaled `320×180` JPEG frame via `MediaMetadataRetriever` (cached in a 64-entry `LruCache`, `max-age=86400`) or serves images directly |
| `GET /api/apk/download/{packageName}` | None | Streams the offered `.apk` (`application/vnd.android.package-archive`); TV validates SHA-256 against `ApkTransferOffer` |
| `POST /api/apk/upload` | None | Receives an APK stream into `received_apks/`, optionally verifying `X-File-SHA256` |

---

## Tech Stack

- **Language & Build**: Kotlin `2.1.0`, Android Gradle Plugin `8.7.3`, JDK `17`, Gradle Version Catalog (`gradle/libs.versions.toml`)
- **UI**: Jetpack Compose (BOM `2025.01.00`), Material 3 (`app-phone`), AndroidX TV Foundation & TV Material (`app-tv`), Coil `2.7.0`
- **Media Playback**: AndroidX Media3 / ExoPlayer `1.5.1`, AndroidX Media (`MediaSessionCompat`)
- **Networking & Serialization**: Ktor `3.0.3` (Server & Client CIO, WebSockets, PartialContent, CORS, ContentNegotiation), `kotlinx-serialization-json` `1.8.0`, `kotlinx-coroutines-android` `1.10.1`
- **Persistence**: AndroidX DataStore Preferences `1.1.2`

---

## Building & Running

### Prerequisites
- JDK 17
- Android SDK with **Compile SDK 35**

### Build Debug APKs
```bash
./gradlew :app-phone:assembleDebug :app-tv:assembleDebug
```
Debug APKs will be generated at:
- `app-phone/build/outputs/apk/debug/app-phone-debug.apk`
- `app-tv/build/outputs/apk/debug/app-tv-debug.apk`

### Run Unit Tests
```bash
./gradlew :core:network:testDebugUnitTest
```

### Build Signed Release APKs
Release builds require signing credentials configured either via environment variables (`ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) or `signing.*` entries in `local.properties`:

```bash
./gradlew :app-phone:assembleRelease :app-tv:assembleRelease
```

---

## CI/CD Workflows

- **CI ([`.github/workflows/ci.yml`](.github/workflows/ci.yml))**: Runs on pushes to `main` and on pull requests, assembling debug APKs for both `:app-phone` and `:app-tv`.
- **Release ([`.github/workflows/release.yml`](.github/workflows/release.yml))**: Triggered by SemVer tags (`v*.*.*`) or manual `workflow_dispatch`. Computes a monotonic `versionCode`, builds and signs release APKs, verifies signatures with `apksigner`, generates `SHA256SUMS.txt`, and publishes a GitHub Release with `localcast-server-v<version>-b<code>.apk` and `localcast-client-v<version>-b<code>.apk`.
