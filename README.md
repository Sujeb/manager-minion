<div align="center">
  <h1>Manager Minion</h1>
  <p><strong>A Hytale Game Plugin that exposes server metrics via a local JSON HTTP API</strong></p>
  <p>
    <a href="https://github.com/Sujeb/manager-minion/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="License"></a>
    <img src="https://img.shields.io/badge/Java-25-orange" alt="Java 25">
    <img src="https://img.shields.io/badge/Hytale-Update_3_(2026.02.17--255364b8e)-brightgreen" alt="Hytale Update 3">
  </p>
</div>

> [!WARNING]
> **AI-Slop Notice**
> The documentation, structure, and code references in this repository have been generated and formatted entirely by AI (Large Language Models) using Google Antigravity. While we strive for accuracy by cross-referencing decompiled server code, please verify critical implementations manually. This repository is provided "as is" and serves primarily as a contextual resource for other AI agents to learn from.


---

## Features

- **Lightweight HTTP Server** — runs on a configurable port (default: `7777`)
- **JSON Output** — structured data accessible via simple HTTP requests
- **Real-time Data**:
  - Server status (BOOTING, RUNNING, SHUTTING_DOWN)
  - Player count, max players, uptime
  - Player list with positions and game modes
  - World details (TPS, game time, game mode, ticking/paused state)
  - Plugin listing with version and enabled state
  - System info (memory, OS, Java, server version)
  - Server & world configuration
- **Health Check** — `GET /health` for monitoring tools
- **Remote Command Execution** — execute server commands via POST
- **Redis Log Streaming** — server logs pushed to Redis for external consumption
- **API Versioning** — mod version exposed in `/health` endpoint

## Installation

1. Download the latest release from [Releases](https://github.com/Sujeb/manager-minion/releases) or [build from source](#building-from-source).
2. Place the `.jar` into your Hytale Server's `mods/` directory.
3. Start the server — a config file will be generated at `mods/ManagerMinion/ManagerMinion.json`.
4. Set `"Enabled": true` in the config and restart.

## Setup

### Basic Setup

After first start, edit `mods/ManagerMinion/ManagerMinion.json`:

```json
{
  "Enabled": true,
  "Port": 7777
}
```

Restart the server. The API will be accessible at `http://localhost:7777/`.

### Redis Log Streaming (Optional)

Manager Minion can stream server logs to a Redis instance. This is useful for external dashboards that need real-time log access.

**Requirements:**
- A running Redis server (local or remote)

**Configuration:**

```json
{
  "Enabled": true,
  "Port": 7777,
  "RedisHost": "localhost",
  "RedisPort": 6379,
  "RedisKey": "hytale:logs",
  "RedisPassword": ""
}
```

Logs are pushed as JSON objects to a Redis list. The list is automatically trimmed to keep the last 5000 entries.

> **Note:** Redis is entirely optional. If you don't need log streaming, leave the default config — no connection will be attempted if `RedisPassword` is empty.

## Configuration

`mods/ManagerMinion/ManagerMinion.json`:

| Option | Default | Description |
|--------|---------|-------------|
| `Port` | `7777` | TCP port for the HTTP API |
| `LocalhostOnly` | `true` | Redundant — localhost is always enforced (see [Security](#security)) |
| `Enabled` | `false` | Must be set to `true` to activate the API |
| `RedisHost` | `localhost` | Redis server hostname |
| `RedisPort` | `6379` | Redis server port |
| `RedisKey` | `hytale:logs` | Redis list key for log entries |
| `RedisPassword` | `""` | Redis auth password (empty = no auth, no connection) |

## API Endpoints

All responses are JSON. Error responses follow the format `{"error": "message", "code": 405}`.

All GET endpoints reject non-GET requests with `405 Method Not Allowed`.

### `GET /health` — Health Check

Simple health check for monitoring tools (Uptime Kuma, etc.).

```json
{"status": "ok", "version": "1.0.6"}
```

### `GET /` — Server Status

```json
{
  "status": "RUNNING",
  "max_players": 100,
  "boot_time": 1739138400000,
  "uptime_seconds": 3600,
  "players": 1,
  "player_list": [
    {
      "name": "Steve",
      "uuid": "550e8400-e29b-41d4-a716-446655440000",
      "x": 100.5, "y": 64.0, "z": -200.5
    }
  ]
}
```

### `GET /players` — Detailed Player Info

Returns connected players with position, world, and game mode.

```json
[
  {
    "uuid": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Steve",
    "world": "overworld",
    "location": {"x": 100.5, "y": 64.0, "z": -200.5},
    "gameMode": "Creative"
  }
]
```

### `GET /worlds` — World List

Returns worlds with player count, TPS, game mode, game time, and state.

```json
{
  "worlds": [
    {
      "name": "overworld",
      "players": 3,
      "tps": 20,
      "gameMode": "Adventure",
      "gameTime": "12000",
      "isTicking": true,
      "isPaused": false
    }
  ]
}
```

### `GET /plugins` — Plugin List

Returns loaded plugins with name, version, state, and enabled status.

### `GET /system` — System Info

Returns memory usage, OS details, Java version, and Hytale server version info.

### `GET /config` — Server Config

Returns the full server configuration and per-world configurations.

### `POST /command` — Execute Command

Executes a server command. Accepts JSON or form-urlencoded data.

```bash
curl -X POST http://localhost:7777/command \
  -H "Content-Type: application/json" \
  -d '{"command": "say Hello World"}'
```

```json
{"status": "success", "command": "say Hello World"}
```

## API Schema

Full JSON Schema definitions for all endpoints are available in [`docs/api-schema.json`](docs/api-schema.json).

## Security

> **All endpoints are strictly restricted to localhost.** Requests are only accepted from `127.0.0.1` or `::1` (IPv6 loopback). This is hardcoded and cannot be bypassed via configuration.

For remote access, use a reverse proxy (e.g., Nginx) with proper authentication, or SSH tunneling.

## Building from Source

### Prerequisites

- Java JDK 25
- Maven 3.6+
- `HytaleServer.jar`

### Build

```bash
git clone https://github.com/Sujeb/manager-minion.git
cd manager-minion
mkdir -p libs
cp /path/to/your/HytaleServer.jar libs/
mvn clean package
```

The compiled JAR will be in `target/`.

## Contributing

Contributions are welcome! Please open an issue or submit a pull request.

## License

Licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) for third-party attributions.
