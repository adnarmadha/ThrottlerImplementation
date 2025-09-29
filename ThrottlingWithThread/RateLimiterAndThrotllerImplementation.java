package ThrottlingWithThread;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterAndThrotllerImplementation
{

    private static final int MAX_CONCURRENT = 3;
    private static final long TOKEN_BUCKET_CAPACITY = 5;
    private static final long TOKEN_BUCKET_REFILL = 2;

    private final ThrottleHandler throttle = new ThrottleHandler(MAX_CONCURRENT);
    Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    public static void main(String[] args)
    {
            RateLimiterAndThrotllerImplementation requestHandler = new RateLimiterAndThrotllerImplementation();
            requestHandler.simulateRequests();
    }

    private void simulateRequests()
    {
            for (int i = 0; i < 20; i++)
            {
                final int requestId = i;
                new Thread  (() -> handleRequest("user", requestId)).start();
            }
    }

    private void handleRequest(String userID, int requestId)
    {

            TokenBucket bucket = buckets.computeIfAbsent(userID, k-> new TokenBucket(TOKEN_BUCKET_CAPACITY, TOKEN_BUCKET_REFILL));

            if (!bucket.isRequestAllowed())
            {
                System.out.println("Request " + requestId + ": Rate limit exceeded");
                return;
            }

            if (!throttle.isThrottleAllowed())
            {
                System.out.println("Request " + requestId + ": Too many concurrent requests");
                return;
            }

            System.out.println("Request " + requestId + ": Success");

            try
            {
                Thread.sleep(1000);
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
            }
            finally
            {
                throttle.clear();
            }
    }

}
