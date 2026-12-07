
package in.kajalCoder.taskflow.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RedisRecoveryMonitor {

    private static final Logger logger = LoggerFactory.getLogger(RedisRecoveryMonitor.class);

    // Keep all application cache names here.
    private static final String[] CACHE_NAMES = {
            "tasks",
            "dashboard"
    };

    private final RedisConnectionFactory connectionFactory;
    private final CacheManager cacheManager;
    private final RedisAvailabilityService redisAvailabilityService;

    // private boolean redisWasAvailable = false;

    // Track Redis status so we can detect when it comes back online.
    // private enum RedisState {
    // UNKNOWN,
    // AVAILABLE,
    // UNAVAILABLE
    // }

    // private RedisState redisState = RedisState.UNKNOWN;

    public RedisRecoveryMonitor(
            RedisConnectionFactory connectionFactory,
            CacheManager cacheManager, RedisAvailabilityService redisAvailabilityService) {

        this.connectionFactory = connectionFactory;
        this.cacheManager = cacheManager;
        this.redisAvailabilityService = redisAvailabilityService;
    }

    // @Scheduled(fixedDelay = 10000)

    // Check Redis periodically and clear stale caches when it becomes available.
    @Scheduled(fixedDelayString = "${app.redis.recovery-check-interval:10s}")
    public void checkRedisRecovery() {

        // logger.info("Redis recover monitor is running");

        RedisConnection connection = null;

        try {
            connection = connectionFactory.getConnection();

            String response = connection.ping();

            logger.debug("Redis ping response: {}", response);

            // A successful health check must return PONG.
            if (!"PONG".equalsIgnoreCase(response)) {

                if (redisAvailabilityService.isRedisAvailable()) {
                    logger.warn(
                            "Redis health check returned an unexpected response: {}",
                            response);
                }

                redisAvailabilityService.setRedisAvailable(false);
                return;
            }

        } catch (Exception exception) {

            // logger.error("Redis recovery check failed: {}", exception.getMessage(),
            // exception);
            // redisWasAvailable = false;
            // logger.warn("Redis availability state reset to false");

            if (redisAvailabilityService.isRedisAvailable()) {
                logger.warn(
                        "Redis is unavailable. Application will continue without cache.",
                        exception);
            }

            redisAvailabilityService.setRedisAvailable(false);
            return;

        } finally {

            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception exception) {
                    logger.debug("Failed to close Redis health-check connection.", exception);
                }
            }
        }

        // logger.info("Redis available: {}", redisAvailable);
        // logger.info("Redis was previously available: {}", redisWasAvailable);
        // logger.info("Registered cache names: {}", cacheManager.getCacheNames());

        // Clear caches on startup and whenever Redis recovers after an outage.
        if (!redisAvailabilityService.isRedisAvailable()) {

            logger.info("Redis became available. Starting cache clearing...");

            if (clearAllCaches()) {

                redisAvailabilityService.setRedisAvailable(true);

                logger.info("Redis is available. All application caches cleared.");

            } else {

                logger.warn(
                        "Redis recovered, but cache clearing failed. Will retry.");
            }
        }
    }

    private boolean clearAllCaches() {

        boolean allCleared = true;

        for (String cacheName : CACHE_NAMES) {

            Cache cache = cacheManager.getCache(cacheName);

            if (cache == null) {

                logger.error("Cache not found: {}", cacheName);

                allCleared = false;
                continue;
            }

            try {

                if (cache instanceof FailSafeRedisCache failSafeCache) {

                    failSafeCache.clearUnderlyingCache();

                } else {

                    cache.clear();
                }

                logger.info("Cache successfully cleared: {}", cacheName);

            } catch (Exception exception) {

                allCleared = false;

                logger.error(
                        "Failed to clear cache: {}", cacheName, exception);
            }
        }

        return allCleared;
    }
}
