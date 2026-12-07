
package in.kajalCoder.taskflow.config;

import org.springframework.stereotype.Component;

@Component
public class RedisAvailabilityService {

    private volatile boolean redisAvailable = false;

    public boolean isRedisAvailable() {
        return redisAvailable;
    }

    public void setRedisAvailable(boolean available) {
        this.redisAvailable = available;
    }
}
