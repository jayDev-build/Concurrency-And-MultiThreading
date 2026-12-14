package Learning;

class volatileExample {
    private volatile boolean running = true;

    public void runTask() {
        System.out.println("WorkerThread: Starting execution...");
        int counter = 0;
        // Continuously increment counter until 'running' becomes false.
        while (running) {
            counter++;
        }
        System.out.println("WorkerThread: Detected stop signal. Final counter value: " + counter);

    }

    public void stopTask() {
        running = false;
    }
}

public class Volatile {
    public static void main(String[] args) {
        volatileExample ve = new volatileExample();

        Thread threadExample = new Thread(new Runnable() {

            public void run() {
                try {
                    ve.runTask();
                } catch (Exception e) {
                    // TODO: handle exception
                }
            }

        }, "workerThread");

        threadExample.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("MainThread: Stopping the worker thread.");
        ve.stopTask();

        try {
            threadExample.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("MainThread: Execution finished.");
    }
}
