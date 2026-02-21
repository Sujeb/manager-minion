# Manager Minion — AI Context

## Overview
Manager Minion is a **Hytale Game Plugin** (Java 25, Maven) that exposes server status, player counts, and other metrics via a lightweight JSON HTTP API (`localhost:7777`).

## Architecture
- **Main Class**: `com.sujeb.managerminion.MinionMod` (extends `JavaPlugin`)
- **Config**: `com.sujeb.managerminion.MinionConfig` — loaded from `config/ManagerMinion.json`
- **Handlers** (in `com.sujeb.managerminion.handlers`):
  - `StatusHandler` — `GET /` — server status, player list
  - `PlayerHandler` — `GET /players` — detailed player info
  - `WorldsHandler` — `GET /worlds` — world list with TPS
  - `PluginsHandler` — `GET /plugins` — loaded plugins
  - `ConfigHandler` — `GET /config` — server/world configs
  - `SystemHandler` — `GET /system` — memory, OS, Java, version
  - `CommandHandler` — `POST /command` — execute commands
  - `RedisLogHandler` — pushes logs to Redis (not HTTP)
  - `HttpUtils` — shared response helper

## Key Dependencies
- **Hytale Server API** (system JAR)
- **Jedis** (Redis client, shaded into mod JAR)
- **Gson** / **SLF4J** (provided by Hytale)

## Security
All endpoints enforce localhost-only access (`127.0.0.1` / `::1`).

## Building
```bash
mvn clean package
```
