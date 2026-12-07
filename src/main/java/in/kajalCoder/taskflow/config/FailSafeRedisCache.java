
package in.kajalCoder.taskflow.config;

import java.util.concurrent.Callable;

import org.springframework.cache.Cache;

public class FailSafeRedisCache implements Cache {

    private final Cache delegate;
    private final RedisAvailabilityService redisAvailabilityService;

    public FailSafeRedisCache(
            Cache delegate,
            RedisAvailabilityService redisAvailabilityService) {

        this.delegate = delegate;
        this.redisAvailabilityService = redisAvailabilityService;
    }

    @Override
    public String getName() {
        return delegate.getName();
    }

    @Override
    public Object getNativeCache() {
        return delegate.getNativeCache();
    }

    @Override
    public ValueWrapper get(Object key) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return null;
        }

        return delegate.get(key);
    }

    @Override
    public <T> T get(Object key, Class<T> type) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return null;
        }

        return delegate.get(key, type);
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            try {
                return valueLoader.call();
            } catch (Exception exception) {
                throw new ValueRetrievalException(key, valueLoader, exception);
            }
        }

        return delegate.get(key, valueLoader);
    }

    @Override
    public void put(Object key, Object value) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return;
        }

        delegate.put(key, value);
    }

    @Override
    public ValueWrapper putIfAbsent(Object key, Object value) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return null;
        }

        return delegate.putIfAbsent(key, value);
    }

    @Override
    public void evict(Object key) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return;
        }

        delegate.evict(key);
    }

    @Override
    public boolean evictIfPresent(Object key) {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return true;
        }

        return delegate.evictIfPresent(key);
    }

    @Override
    public void clear() {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return;
        }

        delegate.clear();
    }

    @Override
    public boolean invalidate() {

        if (!redisAvailabilityService.isRedisAvailable()) {
            return true;
        }

        return delegate.invalidate();
    }

    public void clearUnderlyingCache() {
        delegate.clear();
    }
}
