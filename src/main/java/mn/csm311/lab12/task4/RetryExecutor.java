package mn.csm311.lab12.task4;

import java.util.function.Supplier;

public class RetryExecutor {

    private final int maxAttempts;
    private final long baseDelayMs;
    private final Sleeper sleeper;

    public interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    public static class RealSleeper implements Sleeper {
        @Override
        public void sleep(long millis) throws InterruptedException {
            Thread.sleep(millis);
        }
    }

    public RetryExecutor(int maxAttempts, long baseDelayMs) {
        this(maxAttempts, baseDelayMs, new RealSleeper());
    }

    public RetryExecutor(int maxAttempts, long baseDelayMs, Sleeper sleeper) {
        if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be >= 1");
        if (baseDelayMs < 0)  throw new IllegalArgumentException("baseDelayMs must be >= 0");
        this.maxAttempts = maxAttempts;
        this.baseDelayMs = baseDelayMs;
        this.sleeper = sleeper;
    }

    public <T> T execute(Supplier<T> op) {
        RuntimeException lastError = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return op.get();
            } catch (NonRetryableException e) {
                throw e;                          // дахин оролдохгүй
            } catch (RuntimeException e) {
                lastError = e;
                if (attempt == maxAttempts) break; // сүүлийн оролдлого — хүлээхгүй
                long delay = (long)(baseDelayMs * Math.pow(2, attempt - 1))
                           + (long)(Math.random() * baseDelayMs);
                try {
                    sleeper.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("interrupted during retry", ie);
                }
            }
        }

        throw lastError;
    }
}