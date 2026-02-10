package com.megalomon.hytalestatusapi;

import com.hypixel.hytale.server.core.util.Config;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.megalomon.hytalestatusapi.handlers.StatusHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import org.slf4j.Logger;

import com.megalomon.hytalestatusapi.handlers.CommandHandler;
import com.megalomon.hytalestatusapi.handlers.ConfigHandler;
import com.megalomon.hytalestatusapi.handlers.PlayerHandler;
import com.megalomon.hytalestatusapi.handlers.PluginsHandler;
import com.megalomon.hytalestatusapi.handlers.RedisLogHandler;
import com.megalomon.hytalestatusapi.handlers.StatusHandler;
import com.megalomon.hytalestatusapi.handlers.SystemHandler;
import com.megalomon.hytalestatusapi.handlers.WorldsHandler;

public class StatusApiMod extends JavaPlugin {
    private final Config<StatusApiConfig> config;
    private HttpServer httpServer;
    private RedisLogHandler redisLogHandler; // Changed type

    public StatusApiMod(JavaPluginInit init) {
        super(init);
        this.config = this.withConfig("StatusApi", StatusApiConfig.CODEC);
    }

    @Override
    public void setup() {
        this.getLogger().at(java.util.logging.Level.INFO).log("Status API Mod loading...");
    }

    @Override
    public void start() {
        StatusApiConfig cfg = config.get();
        try {
            httpServer = HttpServer.create(new InetSocketAddress(cfg.port), 0);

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

            httpServer.setExecutor(null); // Default executor
            httpServer.start();
            this.getLogger().at(java.util.logging.Level.INFO).log("Status API started on port " + cfg.port);
        } catch (IOException e) {
            this.getLogger().at(java.util.logging.Level.SEVERE).withCause(e).log("Failed to start Status API server");
        }
    }

    @Override
    public void shutdown() {
        if (httpServer != null) {
            httpServer.stop(0);
            this.getLogger().at(java.util.logging.Level.INFO).log("Status API stopped.");
        }
        if (redisLogHandler != null) {
            redisLogHandler.shutdown();
        }
    }
}
