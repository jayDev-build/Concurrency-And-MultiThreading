package Learning;

interface Counter {
    public void increment();

    public int getCount();
}

class SyncCounter implements Counter {
    int count = 0;

    @Override
    public synchronized void increment() {
        System.out.println("Synchronized Method - Start increment: " + Thread.currentThread().getName());
        // Critical section: updating the shared counter
        count++;
        System.out.println("Synchronized Method - Counter value after increment: " + count);
        System.out.println("Synchronized Method - End increment: " + Thread.currentThread().getName());
    }

    @Override
    public int getCount() {
        return count;
    }

}

class CounterSyncBlock implements Counter {
    int count = 0;

    @Override
    public void increment() {
        System.out.println("Synchronized Block - Start increment: " + Thread.currentThread().getName());
        // Critical section: updating the shared counter
        synchronized (this) {
            count++;
        }
        System.out.println("Synchronized Block - Counter value after increment: " + count);
        System.out.println("Synchronized Block - End increment: " + Thread.currentThread().getName());
    }

    @Override
    public int getCount() {
        return count;
    }

}

public class Synchronization {
    public static void main(String[] args) {

        SyncCounter counter = new SyncCounter();
        // runExample(counter);

        CounterSyncBlock blk = new CounterSyncBlock();
        runExample(blk);
    }

    public static void runExample(Counter counter) {
        Thread[] threads = new Thread[5];

        for (int i = 0; i < 5; i++) {
            threads[i] = new Thread(new Runnable() {

                public void run() {
                    counter.increment();
                }
            }, "Thread-" + i);

            threads[i].start();
        }

        for (int i = 0; i < 5; i++) {
            try {
                threads[i].join();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        System.out.println("Final counter value: " + counter.getCount());

    }

}
