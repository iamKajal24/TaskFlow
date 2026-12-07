
package in.kajalCoder.taskflow.config;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

public class FailSafeRedisCacheManager implements CacheManager {

    private final CacheManager delegate;
    private final RedisAvailabilityService redisAvailabilityService;

    private final ConcurrentMap<String, Cache> cacheMap = new ConcurrentHashMap<>();

    public FailSafeRedisCacheManager(
            CacheManager delegate,
            RedisAvailabilityService redisAvailabilityService) {

        this.delegate = delegate;
        this.redisAvailabilityService = redisAvailabilityService;
    }

    @Override
    public Cache getCache(String name) {

        Cache cache = delegate.getCache(name);

        if (cache == null) {
            return null;
        }

        return cacheMap.computeIfAbsent(
                name,
                cacheName -> new FailSafeRedisCache(
                        cache,
                        redisAvailabilityService));
    }

    @Override
    public Collection<String> getCacheNames() {
        return delegate.getCacheNames();
    }

}
