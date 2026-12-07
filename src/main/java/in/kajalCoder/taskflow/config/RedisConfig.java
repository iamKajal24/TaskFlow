
package in.kajalCoder.taskflow.config;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
public class RedisConfig implements CachingConfigurer {

        private static final Logger logger = LoggerFactory.getLogger(RedisConfig.class);

        private final RedisAvailabilityService redisAvailabilityService;

        public RedisConfig(RedisAvailabilityService redisAvailabilityService) {
                this.redisAvailabilityService = redisAvailabilityService;
        }

        // @Bean
        // public RedisCacheManager cacheManager(
        // RedisConnectionFactory connectionFactory) {

        @Bean
        public CacheManager cacheManager(
                        RedisConnectionFactory connectionFactory) {

                BasicPolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
                                .allowIfSubType("in.kajalCoder.taskflow.")
                                .allowIfSubType("java.util.")
                                .allowIfSubType("java.time.")
                                .build();

                RedisSerializer<Object> serializer = GenericJacksonJsonRedisSerializer.builder()
                                .enableDefaultTyping(validator)
                                .build();

                RedisCacheConfiguration cacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                                .entryTtl(Duration.ofMinutes(10))
                                .disableCachingNullValues()
                                .serializeKeysWith(
                                                SerializationPair.fromSerializer(
                                                                new StringRedisSerializer()))
                                .serializeValuesWith(
                                                SerializationPair.fromSerializer(serializer));

                RedisCacheManager redisCacheManager = RedisCacheManager.builder(connectionFactory)
                                .cacheDefaults(cacheConfiguration)
                                .build();

                return new FailSafeRedisCacheManager(
                                redisCacheManager,
                                redisAvailabilityService);
        }

        @Override
        public CacheErrorHandler errorHandler() {

                return new CacheErrorHandler() {

                        @Override
                        public void handleCacheGetError(
                                        RuntimeException exception, Cache cache, Object key) {

                                logger.warn(
                                                "Redis GET failed for cache '{}' and key '{}'. Proceeding without cache.",
                                                cache.getName(), key, exception);

                                redisAvailabilityService.setRedisAvailable(false);
                        }

                        @Override
                        public void handleCachePutError(
                                        RuntimeException exception, Cache cache, Object key, Object value) {

                                logger.warn(
                                                "Redis PUT failed for cache '{}' and key '{}'. Continuing without cache.",
                                                cache.getName(), key, exception);

                                redisAvailabilityService.setRedisAvailable(false);
                        }

                        @Override
                        public void handleCacheEvictError(
                                        RuntimeException exception, Cache cache, Object key) {

                                logger.warn(
                                                "Redis EVICT failed for cache '{}' and key '{}'.",
                                                cache.getName(), key, exception);

                                redisAvailabilityService.setRedisAvailable(false);
                        }

                        @Override
                        public void handleCacheClearError(
                                        RuntimeException exception, Cache cache) {

                                logger.warn(
                                                "Redis CLEAR failed for cache '{}'.",
                                                cache.getName(), exception);
                                redisAvailabilityService.setRedisAvailable(false);
                        }
                };
        }
}
