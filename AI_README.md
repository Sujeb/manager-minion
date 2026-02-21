# Manager Minion — AI Context

## Overview
Manager Minion is a **Hytale Game Plugin** (Java 25, Maven) that exposes server metrics via a localhost-only JSON HTTP API on port `7777`.

**Repository**: [github.com/Sujeb/manager-minion](https://github.com/Sujeb/manager-minion)

## Architecture
- **Main Class**: `com.sujeb.managerminion.MinionMod` (extends `JavaPlugin`)
- **Config**: `com.sujeb.managerminion.MinionConfig` — loaded from `mods/ManagerMinion/ManagerMinion.json`
- **Version**: `MinionMod.VERSION` constant (currently `1.0.6`)
- **Handlers** (in `com.sujeb.managerminion.handlers`):

| Handler | Endpoint | Method | Description |
|---------|----------|--------|-------------|
| `HealthHandler` | `/health` | GET | Health check + version |
| `StatusHandler` | `/` | GET | Server status, uptime, player list |
| `PlayerHandler` | `/players` | GET | Detailed player info |
| `WorldsHandler` | `/worlds` | GET | Worlds with TPS, gameMode |
| `PluginsHandler` | `/plugins` | GET | Plugin list with enabled state |
| `ConfigHandler` | `/config` | GET | Server/world configs |
| `SystemHandler` | `/system` | GET | Memory, OS, Java, version |
| `CommandHandler` | `/command` | POST | Execute server commands |
| `RedisLogHandler` | — | — | Log streaming to Redis |
| `HttpUtils` | — | — | Shared response + validation |

## Key Patterns
- All GET handlers validate method via `HttpUtils.validateGet()`
- All errors return JSON: `{"error":"...", "code":405}`
- Handlers don't store config — only `MinionMod` and `RedisLogHandler` use it
- `PlayerHandler` fetches data on the world's server thread via `CompletableFuture.supplyAsync()`

## Dependencies
- **Hytale Server API** — system JAR in `libs/HytaleServer.jar`
- **Jedis** — Redis client (shaded into mod JAR)
- **Gson** / **SLF4J** — provided by Hytale runtime

## Build
```bash
mkdir -p libs && cp /path/to/HytaleServer.jar libs/
mvn clean package
```

## License
Apache License 2.0
