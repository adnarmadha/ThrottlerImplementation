package ThrottlingWithThread;

import java.time.Instant;

public class TokenBucket
{
    private final long capacity;
    private final long refillPerSecond;
    private long tokens;
    private long lastRefillTime;

    public TokenBucket(long capacity, long refillPerSecond)
    {
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.tokens = capacity;
        this.lastRefillTime = Instant.now().getEpochSecond();
    }

    public synchronized boolean isRequestAllowed()
    {
        long now = Instant.now().getEpochSecond();
        long refill = (now - lastRefillTime) * refillPerSecond;
        tokens = Math.min(capacity, tokens + refill);
        lastRefillTime = now;

        if (tokens > 0)
        {
            tokens -= 1;
            return true;
        }
        else
        {
            return false;
        }
    }
}
