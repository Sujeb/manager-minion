package com.sujeb.managerminion;

import com.hypixel.hytale.server.core.util.Config;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.sujeb.managerminion.handlers.StatusHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;

import com.sujeb.managerminion.handlers.CommandHandler;
import com.sujeb.managerminion.handlers.ConfigHandler;
import com.sujeb.managerminion.handlers.PlayerHandler;
import com.sujeb.managerminion.handlers.PluginsHandler;
import com.sujeb.managerminion.handlers.RedisLogHandler;
import com.sujeb.managerminion.handlers.SystemHandler;
import com.sujeb.managerminion.handlers.WorldsHandler;

public class MinionMod extends JavaPlugin {
    private final Config<MinionConfig> config;
    private HttpServer httpServer;
    private RedisLogHandler redisLogHandler;

    public MinionMod(JavaPluginInit init) {
        super(init);
        this.config = new Config<>(Path.of("mods", "ManagerMinion"), "ManagerMinion", MinionConfig.CODEC);
    }

    @Override
    public void setup() {
        this.getLogger().at(java.util.logging.Level.INFO).log("Manager Minion loading...");
    }

    @Override
    public void start() {
        config.load().join();
        config.save().join();

        MinionConfig cfg = config.get();
        if (!cfg.enabled) {
            this.getLogger().at(java.util.logging.Level.INFO).log("Manager Minion disabled by config.");
            return;
        }

        this.getLogger().at(java.util.logging.Level.INFO).log("Config loaded from: mods/ManagerMinion/ManagerMinion.json");

        try {
            httpServer = HttpServer.create(new InetSocketAddress("localhost", cfg.port), 0);

            // Status Endpoint
            httpServer.createContext("/", new StatusHandler(cfg));

            // Redis Log Handler (No HTTP endpoint)
            this.redisLogHandler = new RedisLogHandler(cfg);
            if (!cfg.redisPassword.isEmpty()) {
                this.getLogger().at(java.util.logging.Level.INFO)
                        .log("Redis logging enabled to " + cfg.redisHost + ":" + cfg.redisPort);
            }

            // Extended Endpoints
            httpServer.createContext("/system", new SystemHandler(cfg));
            httpServer.createContext("/plugins", new PluginsHandler(cfg));
            httpServer.createContext("/worlds", new WorldsHandler(cfg));
            httpServer.createContext("/config", new ConfigHandler(cfg));
            httpServer.createContext("/players", new PlayerHandler(cfg));

            // Command Endpoint (Localhost Only, Strict)
            httpServer.createContext("/command", new CommandHandler(cfg));

            httpServer.setExecutor(null);
            httpServer.start();
            this.getLogger().at(java.util.logging.Level.INFO).log("Manager Minion API started on port " + cfg.port);
        } catch (IOException e) {
            this.getLogger().at(java.util.logging.Level.SEVERE).withCause(e).log("Failed to start Manager Minion server");
        }
    }

    @Override
    public void shutdown() {
        if (httpServer != null) {
            httpServer.stop(0);
            this.getLogger().at(java.util.logging.Level.INFO).log("Manager Minion stopped.");
        }
        if (redisLogHandler != null) {
            redisLogHandler.shutdown();
        }
    }
}
