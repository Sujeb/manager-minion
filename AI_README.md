# AI Usage Documentation - Hytale Status API

## Overview
This document is intended for AI agents interacting with or modifying the **Hytale Status API** mod. This mod exposes a lightweight JSON HTTP API on port 7777 (default) to provide real-time server information.

## Key Information
- **Port**: 7777 (Configurable in `config/StatusApi.json`)
- **Authentication**: None (STRICTLY restricted to localhost).
- **Communication Format**: JSON
- **Mod ID**: `status-api` (in `manifest.json`)
- **Main Class**: `com.megalomon.hytalestatusapi.StatusApiMod`

## Endpoints

### 1. Server Status (`GET /`)
Use this to check if the server is up and responsive.
**Response Schema:**
```json
{
  "status": "RUNNING", // Enum: BOOTING, RUNNING, SHUTTING_DOWN
  "max_players": 100, // Integer
  "boot_time": 1700000000000, // Long (Epoch Millis)
  "players": 5, // Integer (Connected Player Count)
  "player_list": [ // Array of basic player info
    {
      "name": "PlayerName",
      "uuid": "string-uuid",
      "x": 100.0,
      "y": 64.0,
      "z": -200.0
    }
  ]
}
```

### 2. Player Details (`GET /players`)
Use this to get detailed player information, including inventories.
**Response Schema:**
```json
[
  {
    "uuid": "string-uuid",
    "name": "PlayerName",
    "world": "world_name",
    "location": { "x": 100.5, "y": 64.0, "z": -200.5 },
    "inventory": {
      "hotbar": [ { "slot": 0, "itemId": "hytale:sword", "quantity": 1 } ],
      "storage": [], // Main inventory
      "armor": [],
      "utility": [], // Offhand
      "backpack": []
    }
  }
]
```

### 3. World Information (`GET /worlds`)
Use this to analyze world load and performance.
**Response Schema:**
```json
[
  {
    "name": "world_name",
    "players": 2, // Integer
    "tps": 20, // Integer
    "game_time": 12000, // Long (Ticks)
    "ticking": true // Boolean
  }
]
```

### 4. Plugin Status (`GET /plugins`)
Use this to debug loaded mods/plugins.
**Response Schema:**
```json
[
  {
    "name": "PluginName",
    "version": "1.0.0",
    "enabled": true // Boolean
  }
]
```

### 5. System Metrics (`GET /system`)
Use this to monitor server health.
**Response Schema:**
```json
{
  "os": "Linux (amd64)",
  "java_version": "21.0.1",
  "ram": {
    "total": 8589934592, // Bytes
    "free": 4294967296, // Bytes
    "used": 4294967296 // Bytes
  }
}
```

### 6. Full Configuration (`GET /config`)
Use this to inspect the active server configuration.
**Response Schema:**
```json
{
  "server": {
    "ServerName": "Hytale Server",
    "MOTD": "Welcome!",
    "Password": "",
    "MaxPlayers": 100,
    "MaxViewRadius": 32,
    "Defaults": {
      "World": "default",
      "GameMode": "Adventure"
    },
    // ...
  },
  "worlds": {
    "world_name": {
      "UUID": "uuid-string",
      "DisplayName": "World Name",
      "GameMode": "Survival",
      // ...
    }
  }
}
```

### 7. Server Logs (Redis)
Logs are no longer exposed via HTTP. Instead, they are pushed to a Redis list.
- **Key**: `hytale:logs` (Configurable)
- **Format**: JSON Object
  ```json
  {
    "timestamp": 123456789,
    "level": "INFO",
    "message": "Player joined",
    "logger": "net.hytalestatusapi"
  }
  ```
- **Method**: `RPUSH`
- **Retention**: Trims to last 5000 entries.

### 8. Execute Command (`POST /command`)
Executes a console command.
**Security:** Strictly limited to `localhost` (IP `127.0.0.1` or `0:0:0:0:0:0:0:1`).

**Request:**
```bash
curl -X POST -d "command=say Hello" http://localhost:7777/command
# OR JSON
curl -X POST -H "Content-Type: application/json" -d '{"command": "stop"}' http://localhost:7777/command
```

**Response:**
```json
{
  "command": "say Hello",
  "success": true,
  "message": "Command dispatched"
}
```

## Security Note for Developers
- **Strict Localhost Enforcement:** All endpoints are hardcoded to accept requests ONLY from `127.0.0.1` or `0:0:0:0:0:0:0:1`.
- **No External Access:** The API is designed for local companions/managers only.
- **Configuration:** `localhostOnly` in `StatusApi.json` exists but the code enforces localhost regardless of its value for safety.
