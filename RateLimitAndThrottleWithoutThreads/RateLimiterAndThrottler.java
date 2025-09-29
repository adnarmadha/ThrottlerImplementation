package RateLimitAndThrottleWithoutThreads;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterAndThrottler {

    private final Map<String, TokenBucket> rateLimitTokenBuckets = new ConcurrentHashMap<>();
    private final int rateLimit;
    private final double rateLimitRefillPerSecond;
    private final TokenBucket throttleTokenBucket;

    public RateLimiterAndThrottler(int rateLimit, double rateLimitRefill, int throttleLimit, double throttleLimitRefill)
    {
        this.rateLimit = rateLimit;
        this.rateLimitRefillPerSecond = rateLimitRefill;
        this.throttleTokenBucket = new TokenBucket(throttleLimit, throttleLimitRefill);
    }

    private boolean isRequestAllowed(String user)
    {
        rateLimitTokenBuckets.putIfAbsent(user, new TokenBucket(rateLimit, rateLimitRefillPerSecond));
        System.out.println(rateLimitTokenBuckets.get(user));
        TokenBucket rateLimitBucket = rateLimitTokenBuckets.get(user);

        if(!rateLimitBucket.isRequestAllowed())
        {
            System.out.println("Rate Limit Exceeded");
            return false;
        }
        return throttleTokenBucket.isRequestAllowed();

    }


    public static void main(String[] args) throws InterruptedException
    {
        RateLimiterAndThrottler requestHandler = new RateLimiterAndThrottler(5,5,10,10);

        String userA = "UserA";
        String userB = "UserB";

        for(int i=0;i<20;i++)
        {
            boolean allowedA = requestHandler.isRequestAllowed(userA);
            boolean allowedB = requestHandler.isRequestAllowed(userB);
            System.out.println("Client A request " + i + " allowed? " + allowedA);
            System.out.println("Client B request " + i + " allowed? " + allowedB);
          //  Thread.sleep(200);
        }
    }
}
