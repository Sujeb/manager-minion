package com.sujeb.managerminion.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.hypixel.hytale.common.util.java.ManifestUtil;
import com.hypixel.hytale.server.core.update.UpdateModule;
import com.hypixel.hytale.server.core.update.UpdateService;
import com.sujeb.managerminion.MinionConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class SystemHandler implements HttpHandler {
    private final MinionConfig config;
    private final Gson gson = new Gson();

    public SystemHandler(MinionConfig config) {
        this.config = config;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        JsonObject root = new JsonObject();

        // Memory
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        JsonObject memory = new JsonObject();
        memory.addProperty("max", maxMemory);
        memory.addProperty("total", totalMemory);
        memory.addProperty("free", freeMemory);
        memory.addProperty("used", usedMemory);
        root.add("memory", memory);

        // OS & Java
        JsonObject osInfo = new JsonObject();
        osInfo.addProperty("name", System.getProperty("os.name"));
        osInfo.addProperty("arch", System.getProperty("os.arch"));
        osInfo.addProperty("version", System.getProperty("os.version"));
        osInfo.addProperty("cores", runtime.availableProcessors());
        root.add("os", osInfo);

        JsonObject javaInfo = new JsonObject();
        javaInfo.addProperty("version", System.getProperty("java.version"));
        javaInfo.addProperty("vendor", System.getProperty("java.vendor"));
        root.add("java", javaInfo);

        // Hytale Server Version & Updates
        JsonObject versionInfo = new JsonObject();
        versionInfo.addProperty("current", ManifestUtil.getImplementationVersion());

        UpdateModule updateModule = UpdateModule.get();
        if (updateModule != null) {
            UpdateService.VersionManifest latest = updateModule.getLatestKnownVersion();
            versionInfo.addProperty("latest", latest != null ? latest.version : (String) null);
        } else {
            versionInfo.addProperty("latest", (String) null);
        }

        versionInfo.addProperty("patchline", UpdateService.getEffectivePatchline());
        versionInfo.addProperty("staged", UpdateService.getStagedVersion());
        root.add("version", versionInfo);

        String jsonResponse = gson.toJson(root);
        HttpUtils.sendResponse(exchange, 200, jsonResponse);
    }
}
