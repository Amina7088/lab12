package mn.csm311.lab12.task4;

import java.util.function.Supplier;

/**
 * ДААЛГАВАР 4: Exponential backoff + jitter-тэй retry хэрэгжүүлэгч.
 *
 * Зорилго: Түр зуурын (transient) алдааг автоматаар дахин оролдож,
 * дуудлагын хооронд хүлээх хугацааг exponential байдлаар нэмэгдүүлнэ.
 *
 * Алхамууд:
 *  - Эхний оролдлого: оролдоно
 *  - Алдаа гарсан бол: base * 2^(attempt-1) ms хүлээнэ + 0..base ms санамсаргүй
 *    (энэ нь "thundering herd"-оос сэргийлдэг jitter)
 *  - maxAttempts хүртэл давтана
 *  - NonRetryableException гарвал шууд throw — дахин оролдохгүй
 *  - Бүх оролдлого бүтэлгүйтвэл хамгийн сүүлийн exception-ыг throw
 */
public class RetryExecutor {

    private final int maxAttempts;
    private final long baseDelayMs;
    private final Sleeper sleeper;

    /**
     * Sleeper нь Thread.sleep-ыг шууд дуудахын оронд тест боломжтой болгосон.
     * Production-д RealSleeper, тестэд RecordingSleeper ашиглана.
     */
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
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be >= 1");
        }
        if (baseDelayMs < 0) {
            throw new IllegalArgumentException("baseDelayMs must be >= 0");
        }
        this.maxAttempts = maxAttempts;
        this.baseDelayMs = baseDelayMs;
        this.sleeper = sleeper;
    }

    /**
     * op-ыг retry логиктайгаар ажиллуулна.
     *
     * TODO 4.1: Доорх псевдо-кодыг бодит Java болгож хэрэгжүүл.
     *
     *   for (attempt = 1 .. maxAttempts):
     *       try:
     *           return op.get()
     *       catch (NonRetryableException e):
     *           throw e                            // дахин оролдохгүй
     *       catch (RuntimeException e):
     *           lastError = e
     *           if attempt == maxAttempts: break   // хамгийн сүүлд — дахин хүлээхгүй
     *           long delay = baseDelayMs * 2^(attempt-1) + random(0..baseDelayMs)
     *           sleeper.sleep(delay)
     *
     *   throw lastError
     */
    public <T> T execute(Supplier<T> op) {
    RuntimeException lastError = null;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
        try {
            // Үйлдэл амжилттай бол шууд үр дүнг буцаана
            return op.get();
        } catch (NonRetryableException e) {
            // Дахин оролдох шаардлагагүй (жишээ нь: 400 Bad Request) бол шууд шиднэ
            throw e;
        } catch (RuntimeException e) {
            lastError = e;

            // Хэрэв сүүлийн оролдлого бол хүлээлгүй давталтаас гарна
            if (attempt == maxAttempts) {
                break;
            }

            // Exponential Backoff + Jitter тооцоолох
            // 1. Exponential: base * 2^(attempt-1)
            long exponentialBackoff = (long) (baseDelayMs * Math.pow(2, attempt - 1));
            // 2. Jitter: 0-ээс baseDelayMs хүртэлх санамсаргүй хугацаа
            long jitter = (long) (Math.random() * baseDelayMs);
            
            long delay = exponentialBackoff + jitter;

            try {
                // Sleeper ашиглан хүлээх
                sleeper.sleep(delay);
            } catch (InterruptedException ie) {
                // Thread тасалдсан тохиолдолд төлвийг сэргээж, алдаа шиднэ
                Thread.currentThread().interrupt();
                throw new RuntimeException("Retry interrupted", ie);
            }
        }
    }

    // Хэрэв бүх оролдлого бүтэлгүйтвэл хамгийн сүүлийн алдааг шиднэ
    throw lastError;
}
}
