package com.megalomon.hytalestatusapi.handlers;

import com.google.gson.JsonObject;
import com.hypixel.hytale.logger.backend.HytaleLogFormatter;
import com.hypixel.hytale.logger.backend.HytaleLoggerBackend;
import com.megalomon.hytalestatusapi.StatusApiConfig;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.LogRecord;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.exceptions.JedisConnectionException;

public class RedisLogHandler extends CopyOnWriteArrayList<LogRecord> {
    private final StatusApiConfig config;
    private final JedisPool jedisPool;
    private final Thread workerThread;
    private final LinkedBlockingQueue<LogRecord> logQueue = new LinkedBlockingQueue<>();
    private final HytaleLogFormatter formatter = new HytaleLogFormatter(() -> true);
    private volatile boolean running = true;

    public RedisLogHandler(StatusApiConfig config) {
        this.config = config;

        // Setup Jedis Pool
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(2);

        int timeout = 2000;
        String password = (config.redisPassword != null && !config.redisPassword.isEmpty()) ? config.redisPassword
                : null;

        // Handle potentially empty host/port if config failed (fallback)
        String host = config.redisHost != null ? config.redisHost : "localhost";
        int port = config.redisPort > 0 ? config.redisPort : 6379;

        this.jedisPool = new JedisPool(poolConfig, host, port, timeout, password);

        this.workerThread = new Thread(this::processQueue, "StatusApi-RedisLogWorker");
        this.workerThread.start();

        HytaleLoggerBackend.subscribe(this);
    }

    public void shutdown() {
        running = false;
        HytaleLoggerBackend.unsubscribe(this);
        workerThread.interrupt();
        jedisPool.close();
    }

    @Override
    public boolean add(LogRecord record) {
        // Push to efficient blocking queue, ignore backing array of
        // CopyOnWriteArrayList
        return logQueue.offer(record);
    }

    private void processQueue() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                // Blocking take is much more efficient than sleep loop
                LogRecord record = logQueue.take();
                pushToRedis(record);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void pushToRedis(LogRecord record) {
        try (Jedis jedis = jedisPool.getResource()) {
            JsonObject logObj = new JsonObject();
            logObj.addProperty("timestamp", record.getMillis());
            logObj.addProperty("level", record.getLevel().getName());

            // Generate formatted message including ANSI colors
            // Trim to remove the trailing newline added by HytaleLogFormatter
            String formattedMessage = formatter.format(record).trim();
            logObj.addProperty("message", formattedMessage);

            logObj.addProperty("logger", record.getLoggerName());

            jedis.rpush(config.redisKey, logObj.toString());

            // Trim to keep last 10k logs (prevent infinite RAM usage in Redis)
            // Perform trim only 1% of the time to save bandwidth/ops?
            // Or just do it every time if volume is low.
            // Let's do it every time for now, rpush+ltrim is a common pattern.
            jedis.ltrim(config.redisKey, -5000, -1);
        } catch (JedisConnectionException e) {
            // Suppress spamming console if redis is down?
            // Hytale logger might catch System.err
        } catch (Exception e) {
            // Ignore for now
        }
    }
}
