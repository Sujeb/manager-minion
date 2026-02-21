# Manager Minion — AI Context

## Overview
Manager Minion is a **Hytale Game Plugin** (Java 25, Maven) that exposes server metrics via a localhost-only JSON HTTP API on port `7777`.

**Repository**: [github.com/Sujeb/manager-minion](https://github.com/Sujeb/manager-minion)

## Architecture
- **Main Class**: `com.sujeb.managerminion.MinionMod` (extends `JavaPlugin`)
- **Config**: `com.sujeb.managerminion.MinionConfig` — loaded from `mods/ManagerMinion/ManagerMinion.json`
- **Handlers** (in `com.sujeb.managerminion.handlers`):

| Handler | Endpoint | Description |
|---------|----------|-------------|
| `StatusHandler` | `GET /` | Server status, player list |
| `PlayerHandler` | `GET /players` | Detailed player info |
| `WorldsHandler` | `GET /worlds` | World list with TPS |
| `PluginsHandler` | `GET /plugins` | Loaded plugins |
| `ConfigHandler` | `GET /config` | Server/world configs |
| `SystemHandler` | `GET /system` | Memory, OS, Java, version |
| `CommandHandler` | `POST /command` | Execute server commands |
| `RedisLogHandler` | — | Pushes logs to Redis (no HTTP) |
| `HttpUtils` | — | Shared response helper |

## Dependencies
- **Hytale Server API** — system JAR (`pom.xml` systemPath)
- **Jedis** — Redis client (shaded into mod JAR)
- **Gson** / **SLF4J** — provided by Hytale runtime

## Security
All endpoints enforce `127.0.0.1` / `::1` only. Hardcoded, not configurable.

## Build & Test
```bash
mvn clean package       # Build shaded JAR
mvn clean compile       # Compile only
```

## License
Apache License 2.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
