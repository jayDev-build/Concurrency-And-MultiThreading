package Learning;

import java.time.LocalTime;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Schedulers {
    public static void main(String[] args) {
        ScheduledExecutorService service = Executors.newScheduledThreadPool(1);
        service.schedule(() -> System.err.println("executed after 3 seconds"), 3, TimeUnit.SECONDS);
        service.shutdown();

        // ScheduledExecutorService servieFixedDelay =
        // Executors.newScheduledThreadPool(1);
        // servieFixedDelay.scheduleWithFixedDelay(() -> System.err.println("Scheduled
        // after fixed delay of 2 seconds"),
        // 0, 2, TimeUnit.SECONDS);

        ScheduledExecutorService serviceAtFixedRate = Executors.newScheduledThreadPool(1);
        long startMs = System.currentTimeMillis();
        AtomicInteger turn = new AtomicInteger(0);

        serviceAtFixedRate.scheduleAtFixedRate(() -> {
            int currentTurn = turn.getAndIncrement();
            long startedAt = (System.currentTimeMillis() - startMs) / 1000;
            System.err.println("Turn " + currentTurn + " STARTED at " + startedAt + "s");

            try {
                // Turn 0 takes 5s (misses 2s & 4s slots); later turns take 0.5s
                Thread.sleep(currentTurn == 0 ? 5000 : 500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            long endedAt = (System.currentTimeMillis() - startMs) / 1000;
            System.err.println("Turn " + currentTurn + " ENDED   at " + endedAt + "s");
        }, 0, 2, TimeUnit.SECONDS);
        // serviceAtFixedRate.shutdown();
    }
}
