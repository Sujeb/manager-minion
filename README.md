# Hytale Status API Mod

A simple Hytale Game Plugin that exposes server status, player counts, and player coordinates via a lightweight JSON HTTP API. This mod is designed to be used by external tools, such as server managers or companion apps (e.g., a Laravel dashboard).

## Features

- **Lightweight HTTP Server**: Runs on a configurable port (default: 7777).
- **JSON Output**: Provides structured data accessible via simple HTTP GET requests.
- **Real-time Data**:
    - Server Status (BOOTING, RUNNING, SHUTTING_DOWN)
    - Player Count & Max Players
    - Uptime (Boot timestamp)
    - **Player List**: Includes detailed information:
        - Username
        - UUID
        - Position (X, Y, Z)

## Installation

1.  **Download/Build** the `hytale-status-api-1.0.0-SNAPSHOT.jar`.
2.  Place the JAR file into your Hytale Server's `mods/` directory.
3.  **Start the Server**.
4.  The configuration file will be automatically generated at `config/StatusApi.json`.

## Configuration

The configuration file `config/StatusApi.json` allows you to customize the API server.

```json
{
  "Port": 7777,
  "LocalhostOnly": true,
  "LogLines": 100
}
```

-   **Port**: The TCP port the HTTP server will listen on.
-   **LocalhostOnly**: Restricts access to localhost.
-   **LogLines**: Number of recent log lines to keep in memory and serve via `/logs`.

## API Usage

### Endpoint: `GET /`
Returns server status (see above).

### Endpoint: `GET /logs`
Returns the recent console logs.

**Request:**
```bash
curl http://localhost:7777/logs
```

**Response:**
```json
{
  "logs": [
    "[INFO] Server started on port 25565",
    "[INFO] Player Megalomon joined the game"
  ]
}
```

### Endpoint: `GET /system`
Returns system information (RAM, OS, Java).

**Request:**
```bash
curl http://localhost:7777/system
```

### Endpoint: `GET /plugins`
Returns a list of loaded plugins and their versions.

**Request:**
```bash
curl http://localhost:7777/plugins
```

### Endpoint: `GET /worlds`
Returns a list of worlds with player counts, TPS, and time.

**Request:**
```bash
curl http://localhost:7777/worlds
```

### Endpoint: `GET /config`
Returns the full server configuration and per-world configurations.

**Request:**
```bash
curl http://localhost:7777/config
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
      "name": "Megalomon",
      "uuid": "550e8400-e29b-41d4-a716-446655440000",
      "x": 100.5,
      "y": 64.0,
      "z": -200.5
    },
    {
      "name": "AnotherPlayer",
      "uuid": "770e8400-e29b-41d4-a716-446655441111",
      "x": -50.0,
      "y": 70.0,
      "z": 10.0
    }
  ]
}
```

## Building from Source

### Prerequisites
-   Java JDK 21
-   Maven 3.6+
-   `HytaleServer.jar` (Must be available on the system)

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

Unless otherwise specified, this code is private/internal.
