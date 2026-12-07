package in.kajalCoder.taskflow.controller;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedisHealthController {

    private final RedisConnectionFactory redisConnectionFactory;

    public RedisHealthController(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @GetMapping("/api/health/redis")
    public String checkRedisHealth() {

        try (RedisConnection connection = redisConnectionFactory.getConnection()) {

            String response = connection.ping();

            if ("PONG".equalsIgnoreCase(response)) {
                return "Redis connection successfully established!";
            }

            return "Redis returned an unexpected response.";

        } catch (Exception e) {
            return "Redis connection failed: " + e.getMessage();
        }
    }
}