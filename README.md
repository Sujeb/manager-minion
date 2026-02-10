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
  "RedisHost": "localhost",
  "RedisPort": 6379,
  "RedisKey": "hytale:logs",
  "RedisPassword": ""
}
```

-   **Port**: The TCP port the HTTP server will listen on.
-   **LocalhostOnly**: **Note**: This setting is currently redundant. The API **strictly enforces** localhost access (`127.0.0.1` or `0:0:0:0:0:0:0:1`) for security reasons, regardless of this value.
-   **MsgLines**: (Removed/Legacy)

## API Usage

### Endpoint: `GET /`
Returns server status (see above).

### Endpoint: `GET /logs`
**Removed**. Logs are now pushed to Redis (key: `hytale:logs`).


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

### Endpoint: `GET /players`
Returns a list of connected players, their position, world, and inventory.

**Request:**
```bash
curl http://localhost:7777/players
```

**Response:**
```json
[
  {
    "uuid": "player-uuid",
    "name": "PlayerName",
    "world": "world_name",
    "location": {
      "x": 100.5,
      "y": 64.0,
      "z": -200.5
    },
    "inventory": {
      "hotbar": [
        {
          "slot": 0,
          "itemId": "hytale:sword",
          "quantity": 1
        }
      ],
      "storage": [],
      "armor": [],
      "utility": [],
      "backpack": []
    }
  }
]
```

## Security & Access
**Strict Localhost Policy**:
All endpoints, including `/command`, are hardcoded to accept requests **ONLY** from `127.0.0.1` or IPv6 loopback. External access involves setting up a reverse proxy (e.g., Nginx) or SSH tunneling.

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
