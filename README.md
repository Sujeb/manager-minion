# Manager Minion

A Hytale Game Plugin that exposes server status, player counts, and other metrics via a lightweight JSON HTTP API. Designed for external tools such as server managers, dashboards, or companion apps.

## Features

- **Lightweight HTTP Server**: Runs on a configurable port (default: 7777).
- **JSON Output**: Structured data accessible via simple HTTP GET requests.
- **Real-time Data**:
    - Server Status (BOOTING, RUNNING, SHUTTING_DOWN)
    - Player Count & Max Players
    - Uptime (Boot timestamp)
    - Player List with positions
    - World details (TPS, game time, ticking/paused)
    - Plugin listing with enabled state
    - System info (memory, OS, Java, server version)
    - Server & world configuration
- **Remote Command Execution**: Execute server commands via POST.
- **Redis Log Streaming**: Server logs pushed to Redis for external consumption.

## Installation

1.  **Download/Build** the `manager-minion-1.0.5-SNAPSHOT.jar`.
2.  Place the JAR file into your Hytale Server's `mods/` directory.
3.  **Start the Server**.
4.  The configuration file will be automatically generated at `config/ManagerMinion.json`.

## Configuration

The configuration file `config/ManagerMinion.json` allows you to customize the API server.

```json
{
  "Port": 7777,
  "LocalhostOnly": true,
  "RedisHost": "localhost",
  "RedisPort": 6379,
  "RedisKey": "hytale:logs",
  "RedisPassword": ""
}
```

-   **Port**: The TCP port the HTTP server will listen on.
-   **LocalhostOnly**: Redundant — the API **strictly enforces** localhost access (`127.0.0.1` or `0:0:0:0:0:0:0:1`) regardless of this value.
-   **Redis\***: Configuration for log streaming to Redis.

## API Endpoints

### `GET /`
Returns server status, player count, and player list with coordinates.

```bash
curl http://localhost:7777/
```

**Response:**
```json
{
  "status": "RUNNING",
  "max_players": 100,
  "boot_time": 1739138400000,
  "players": 2,
  "player_list": [
    {
      "name": "Steve",
      "uuid": "550e8400-e29b-41d4-a716-446655440000",
      "x": 100.5,
      "y": 64.0,
      "z": -200.5
    }
  ]
}
```

### `GET /system`
Returns system information (RAM, OS, Java, Hytale version).

### `GET /plugins`
Returns loaded plugins with name, version, state, and enabled status.

### `GET /worlds`
Returns worlds with player counts, TPS, game time, and ticking/paused state.

### `GET /config`
Returns the full server configuration and per-world configurations.

### `GET /players`
Returns detailed player info including position, world, game mode, and inventory.

### `POST /command`
Executes a server command. Accepts JSON (`{"command": "say hello"}`) or form-urlencoded data.

## Security & Access

**Strict Localhost Policy**: All endpoints are hardcoded to accept requests **only** from `127.0.0.1` or IPv6 loopback (`::1`). For external access, use a reverse proxy (e.g., Nginx) or SSH tunneling.

## Building from Source

### Prerequisites
-   Java JDK 25
-   Maven 3.6+
-   `HytaleServer.jar` (must be available on the system)

### Build Steps

1.  Clone this repository.
2.  Edit `pom.xml` if necessary to point to your local `HytaleServer.jar`:
    ```xml
    <systemPath>/path/to/your/HytaleServer.jar</systemPath>
    ```
3.  Run Maven:
    ```bash
    mvn clean package
    ```
4.  The compiled JAR will be in the `target/` directory.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
