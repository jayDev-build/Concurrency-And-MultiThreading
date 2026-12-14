package Learning;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class ThreadStarvation {

    private static final AtomicLong[] completedTask = new AtomicLong[3];
    private static volatile boolean running = true;

    static {
        for (int i = 0; i < completedTask.length; i++) {
            completedTask[i] = new AtomicLong(0);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Example 1: Without Thread Pool (Priority Starvation) ---");
        workWithoutPool();

        for (int i = 0; i < completedTask.length; i++) {
            completedTask[i].set(0);
        }

        System.out.println("\n--- Example 2: With ThreadPoolExecutor (Fair FIFO Scheduling) ---");
        workWithPool();
    }

    public static void workWithPool() throws InterruptedException {
        // Fair ArrayBlockingQueue (FIFO) + equal-priority worker threads = fair scheduling
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                4,
                4,
                0,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(100, true),
                new ThreadPoolExecutor.CallerRunsPolicy());

        long endTime = System.currentTimeMillis() + 3000;
        long taskIndex = 0;
        while (System.currentTimeMillis() < endTime) {
            int group = (int) (taskIndex++ % 3);
            // Submit finite units of work instead of an infinite loop so tasks share the pool fairly
            executor.submit(() -> runOneUnit(group));     
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Tasks completed by group:");
        System.out.println("Group 0 (Low):    " + completedTask[0].get());
        System.out.println("Group 1 (Medium): " + completedTask[1].get());
        System.out.println("Group 2 (High):   " + completedTask[2].get());
    }

    public static void workWithoutPool() throws InterruptedException {
        int[] javaPriorities = {
                Thread.MIN_PRIORITY, // 1
                Thread.NORM_PRIORITY, // 5
                Thread.MAX_PRIORITY // 10
        };

        // Ensure more threads than CPU cores so the OS scheduler must prioritize
        int totalThreads = Math.max(30, Runtime.getRuntime().availableProcessors() * 3);
        Thread[] threads = new Thread[totalThreads];

        for (int i = 0; i < totalThreads; i++) {
            int group = i % 3;
            threads[i] = new Thread(new PriorityTask(group));
            threads[i].setPriority(javaPriorities[group]);
            threads[i].start();
        }

        Thread.sleep(3000);
        running = false; // Signal all threads to stop

        for (Thread t : threads) {
            t.join();
        }

        System.out.println("Tasks completed by priority:");
        System.out.println("Low priority    (1):  " + completedTask[0].get());
        System.out.println("Medium priority (5):  " + completedTask[1].get());
        System.out.println("High priority   (10): " + completedTask[2].get());
    }

    public static class PriorityTask implements Runnable {
        private final int priorityGroup;

        PriorityTask(int priorityGroup) {
            this.priorityGroup = priorityGroup;
        }

        @Override
        public void run() {
            double dummy = 0;
            while (running) {
                dummy += runOneUnit(priorityGroup);
            }
            if (dummy == -1)
                System.out.println(dummy); // Prevent JIT from optimizing loop away
        }
    }

    private static double runOneUnit(int group) {
        double dummy = 0;
        for (int i = 0; i < 1000; i++) {
            dummy += Math.sqrt(i);
        }
        completedTask[group].incrementAndGet();
        return dummy;
    }
}