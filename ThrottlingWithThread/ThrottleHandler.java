package ThrottlingWithThread;

import java.util.concurrent.atomic.AtomicInteger;

public class ThrottleHandler
{
    private final int maxConcurrent;
    private final AtomicInteger current = new AtomicInteger(0);

    public ThrottleHandler(int maxConcurrent)
    {
        this.maxConcurrent = maxConcurrent;
    }

    public boolean isThrottleAllowed()
    {
        while (true)
        {
            int c = current.get();
            if (c >= maxConcurrent)
                return false;
            if (current.compareAndSet(c, c + 1))
                return true;
        }
    }

    public void clear()
    {
        current.decrementAndGet();
    }
}

