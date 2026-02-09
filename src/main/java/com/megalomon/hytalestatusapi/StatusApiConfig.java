package com.megalomon.hytalestatusapi;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class StatusApiConfig {
    public int port;
    public boolean localhostOnly;
    public int logLines;

    public StatusApiConfig(int port, boolean localhostOnly, int logLines) {
        this.port = port;
        this.localhostOnly = localhostOnly;
        this.logLines = logLines;
    }

    public StatusApiConfig() {
        this(7777, true, 100);
    }

    public static final BuilderCodec<StatusApiConfig> CODEC = BuilderCodec.builder(StatusApiConfig.class, StatusApiConfig::new)
            .append(new KeyedCodec<>("Port", Codec.INTEGER), (config, port) -> config.port = port, config -> config.port)
            .add()
            .append(new KeyedCodec<>("LocalhostOnly", Codec.BOOLEAN), (config, localhost) -> config.localhostOnly = localhost, config -> config.localhostOnly)
            .add()
            .append(new KeyedCodec<>("LogLines", Codec.INTEGER), (config, lines) -> config.logLines = lines, config -> config.logLines)
            .add()
            .build();
}
