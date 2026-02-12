package com.megalomon.hytalestatusapi;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class StatusApiConfig {
        public int port;
        public boolean localhostOnly;

        public boolean enabled; // New field

        // Redis Config
        public String redisHost;
        public int redisPort;
        public String redisKey;
        public String redisPassword;

        public StatusApiConfig(int port, boolean localhostOnly, boolean enabled, String redisHost, int redisPort,
                        String redisKey,
                        String redisPassword) {
                this.port = port;
                this.localhostOnly = localhostOnly;
                this.enabled = enabled;
                this.redisHost = redisHost;
                this.redisPort = redisPort;
                this.redisKey = redisKey;
                this.redisPassword = redisPassword;
        }

        public StatusApiConfig() {
                this(7777, true, false, "localhost", 6379, "hytale:logs", "");
        }

        public static final BuilderCodec<StatusApiConfig> CODEC = BuilderCodec
                        .builder(StatusApiConfig.class, StatusApiConfig::new)
                        .append(new KeyedCodec<>("Port", Codec.INTEGER), (config, port) -> config.port = port,
                                        config -> config.port)
                        .add()
                        .append(new KeyedCodec<>("LocalhostOnly", Codec.BOOLEAN),
                                        (config, localhost) -> config.localhostOnly = localhost,
                                        config -> config.localhostOnly)
                        .add()
                        .append(new KeyedCodec<>("Enabled", Codec.BOOLEAN),
                                        (config, enabled) -> config.enabled = enabled,
                                        config -> config.enabled)
                        .add()
                        .append(new KeyedCodec<>("RedisHost", Codec.STRING), (config, host) -> config.redisHost = host,
                                        config -> config.redisHost)
                        .add()
                        .append(new KeyedCodec<>("RedisPort", Codec.INTEGER), (config, port) -> config.redisPort = port,
                                        config -> config.redisPort)
                        .add()
                        .append(new KeyedCodec<>("RedisKey", Codec.STRING), (config, key) -> config.redisKey = key,
                                        config -> config.redisKey)
                        .add()
                        .append(new KeyedCodec<>("RedisPassword", Codec.STRING),
                                        (config, password) -> config.redisPassword = password,
                                        config -> config.redisPassword)
                        .add()
                        .build();
}
