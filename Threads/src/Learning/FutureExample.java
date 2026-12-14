package Learning;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class FutureExample {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService service = Executors.newFixedThreadPool(2);
        Future<String> future = service.submit(() -> "This is the Callable return");
        System.err.println(future.get());
        // service.shutdown();

        AtomicInteger id = new AtomicInteger(0);
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tasks.add(new Callable<String>() {
                Random rndm = new Random();

                @Override
                public String call() {
                    try {
                        double sleeptime = rndm.nextFloat(1000, 3000);
                        Thread.sleep((int) sleeptime);
                        return "this is task: " + id.getAndIncrement() + " slept for: " + sleeptime;
                    } catch (Exception e) {
                        return "Task failed with: " + e.getMessage();
                    }
                }
            });
        }

        List<Future<String>> fts = service.invokeAll(tasks);
        fts.stream().forEach(f -> {
            try {
                System.out.println(f.get());
            } catch (Exception e) {
                System.out.println("task failed: " + e.getMessage());
            }
        });

        service.shutdown();
    }
}
