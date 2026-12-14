package Learning;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolExecutorExample {
    void main() {
        ThreadPoolExecutor executorService = new ThreadPoolExecutor(
                2, 4, 10, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2), new ThreadPoolExecutor.AbortPolicy());

        for (int i = 0; i < 10; i++) {
            int taskId = i + 1;
            try {
                executorService.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " is processing taks: " + taskId);
                    try {
                        Thread.sleep(2000);
                    } catch (Exception e) {
                        Thread.currentThread().interrupt();
                    }
                    System.out.println("Active Threads: " + executorService.getActiveCount());
                    System.out.println("Queued Tasks: " + executorService.getQueue().size());

                });
            } catch (Exception e) {
                executorService.shutdown();
            }

        }

        executorService.shutdown();
    }
}
