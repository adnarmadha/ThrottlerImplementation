package RateLimitAndThrottleWithoutThreads;

import java.time.Instant;

public class TokenBucket {

    private final int capacity;
    private final double refillRate;
    private double tokens;
    private long lastRefillTime;

    public TokenBucket(int capacity, double refillRatePerSecond)
    {
        this.refillRate = refillRatePerSecond;
        this.capacity = capacity;
        this.tokens = capacity;
        this.lastRefillTime = Instant.now().toEpochMilli();
    }

    public boolean isRequestAllowed()
    {
        refill();

        if(tokens > 0)
        {
            tokens -= 1;
            return true;
        }
        return false;
    }

    private void refill()
    {
        long now = Instant.now().toEpochMilli();
        double timeIntervalInSeconds = (now - lastRefillTime)/1000;
        tokens = capacity < (tokens + (timeIntervalInSeconds * refillRate)) ? capacity : (tokens + (timeIntervalInSeconds * refillRate));
        lastRefillTime = now;
    }
}
