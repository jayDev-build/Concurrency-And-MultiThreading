Notes: 

<H3>Extends Threads:</H3>
Issue with extend Threads is that we can not extend to any other class Since java do not support Multiple Inheritance

<H3>Implements Runnable:</H3>
But this increases the code overhead of creating runnable to pass in threads

| Feature | The Stack (Thread-Local) | The Heap (Shared) |
| :--- | :--- | :--- |
| **Scope** | Private to one specific thread. | Shared across all threads. |
| **Contents** | Local variables, object references, method execution order. | Actual objects, instance variables, arrays. |
| **Thread Safety** | 100% inherently thread-safe. | Not thread-safe. Requires synchronization (locks). |
| **Lifespan** | Data is destroyed the moment the method finishes. | Data stays until the Garbage Collector removes it. |

Here is the improved and nicely formatted version of those notes, ready to be appended directly to your `README.md` file. I continued the numbering from your previous notes to keep it cohesive!

---

### 5. `start()` vs `run()`: Threads Do Not Own Objects

In Java, threads do not "own" objects. **All objects live on the shared Heap.**

```java
MyThread t1 = new MyThread("Task-1");
t1.start(); // Spawns a new background worker thread

MyThread t2 = new MyThread("Task-2");
t2.run();   // Executes exactly like a normal method call on the main thread

```

Here is exactly what is happening between the `main` thread and the `t2` object:

* **Where `t2` lives (The Heap):** When you type `new MyThread("Task-2")`, the JVM builds the `t2` object on the shared Heap. It just sits there, waiting to be used.
* **What the `main` thread does (The Stack):** The `main` thread holds a reference (a remote control) to `t2` on its private Stack. When you call `t2.run()`, the `main` thread simply uses that remote control to execute the instructions inside the `run()` method itself.

> **The Kitchen Analogy**
> Think of the **Heap** as a shared kitchen, and the thread objects (`t1` and `t2`) as blenders sitting on the counter.
> * **`t1.start()`:** You (the `main` thread) hire a new worker (`Thread-0`), point to blender `t1`, and say, *"Go turn that on."* The worker goes and runs it in the background while you keep moving and doing other tasks.
> * **`t2.run()`:** You (the `main` thread) walk up to blender `t2` and turn it on yourself. You have to stand there and wait for it to finish blending before you can do anything else.
>
>
> The blender (`t2`) was never "transferred" to you—it always stayed on the shared kitchen counter. You just decided to operate it yourself instead of hiring a background worker!
---

## Java Concurrency: Locks, `wait()`, and `notify()`

### 1. The `IllegalMonitorStateException`

To call `wait()`, `notify()`, or `notifyAll()` on an object, a thread **must currently own that object's lock**. If it doesn't, Java will throw an `IllegalMonitorStateException`. You acquire this lock by executing the code inside a `synchronized` method or block.

### 2. Locks Belong to Objects, Not Methods

In Java, every single object has one built-in lock (a "monitor"). Adding the `synchronized` keyword to a method is shorthand for locking the **entire object**.

* **The Bathroom Analogy:** Think of the shared object as a bathroom with one lock on the door. The synchronized methods are just activities inside (showering, brushing teeth). If Thread A is inside using a synchronized method, the door is locked. Thread B cannot enter *any* synchronized method on that exact object until Thread A comes out and unlocks the door.

### 3. How `wait()` Works

When a thread is inside a synchronized method and calls `wait()`, it does two things simultaneously:

1. It goes to sleep.
2. **It drops the lock (the key).**
   Because the lock is dropped, other threads are now free to acquire the lock and enter the object's synchronized methods.

### 4. How `notify()` Actually Works

Calling `notify()` does **not** instantly restart the waiting thread, nor does it force it to jump to the end of the method.

1. **Wake Up:** `notify()` tells the waiting thread to wake up.
2. **Learning.Wait for the Key:** The notifying thread *still holds the lock* until it finishes its own synchronized method. The newly woken thread enters a `BLOCKED` state by the door, waiting for the lock to become available.
3. **Resume:** Once the notifying thread finishes and drops the lock, the woken thread grabs the key and resumes execution on the exact line of code directly below `wait()`.

---

### Code Example

Here is a complete, thread-safe example demonstrating `wait()` and `notify()` interacting on a single shared object.

```java
class SharedResource {

    // Thread-1 locks the object, then drops the lock when wait() is called
    public synchronized void waitForAction() {
        System.out.println(Thread.currentThread().getName() + " going to wait...");
        try {
            wait(); // Drops lock, goes to sleep. Resumes on the next line!
            System.out.println(Thread.currentThread().getName() + " back in action!");
        } catch (InterruptedException e) {
            System.out.println("Thread Interrupted: " + e.getMessage());
        }
    }

    // Thread-2 acquires the lock, notifies, and releases the lock when method ends
    public synchronized void notifyAction() {
        System.out.println(Thread.currentThread().getName() + " notifying a waiting thread...");
        notify(); 
        // Thread-1 is awake now, but MUST wait for Thread-2 to finish this method 
        // before Thread-1 can actually start running again.
    }
}

public class WaitNotifyExample {
    public static void main(String[] args) {
        SharedResource resource = new SharedResource();

        // Pass the shared resource to Thread-1
        Thread t1 = new Thread(() -> resource.waitForAction(), "Thread-1");
        
        // Pass the same shared resource to Thread-2
        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(1000); // Give Thread-1 time to start waiting
                resource.notifyAction();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }, "Thread-2");

        t1.start();
        t2.start();
    }
}

```

Not exactly! This is a very common misconception, but understanding the difference is crucial to understanding how Java talks to your computer.

When you type `new Thread()`, **you have not actually created a real thread yet.**

Here is the exact breakdown of what happens at each step:

### 1. `new Thread()`: Building the Object

When you use the `new` keyword, all you are doing is creating a standard, lifeless Java object on the Heap. It is no different than saying `new String()` or `new Scanner()`.

* At this point, your operating system has absolutely no idea that you want to run things concurrently.
* The Java object is simply holding data (like the thread's name, priority, and a reference to the `run()` method).
* In Java terminology, this thread is in the **NEW** state.

### 2. `thread.start()`: Spawning the Real Thread

This is where the magic happens. When you call `start()`, you are pulling the trigger.

* The JVM (Java Virtual Machine) makes a system call to your actual Operating System (Windows, Mac, Linux).
* The OS creates a **brand new, real, native operating system thread**.
* The OS assigns that new native thread its own private memory space (the Stack).
* Finally, the OS tells that new thread to look inside your Java object and execute the `run()` method.

> **The "Job Listing" Analogy**
> * **`new Thread()`** is like writing a job description, buying a uniform, and setting up a desk. You have everything prepared, but *there is no actual worker yet*.
> * **`thread.start()`** is the moment you actually hire a human being. They walk into the office, put on the uniform, sit at the desk, and start doing the work (the `run()` method).
>
>

So, `start()` doesn't just mean "run the thread you already created." It means **"ask the computer to create the real thread, and then run it."**

**You have the exact right idea!** When you call `run()` directly instead of `start()`, you are completely skipping the "hire a new worker" step.

However, I just want to gently correct one small technical detail in your phrasing: **The `main` thread itself does not live in the Heap.**

Here is how the pieces actually fit together when you call `t2.run()`:

### The Setup

* **The `t2` Object:** The Java object you created (`new MyThread()`) lives on the **Heap**. It contains the "description" or instructions (the `run()` method).
* **The `main` Thread:** This is the active worker (created by the OS when you started your Java program). It has its own private **Stack** where it executes code line by line.

### What happens when you hit `t2.run()`

Because you didn't call `start()`, you never asked the OS to create a new background worker.

Instead, the `main` thread (the worker already doing the job) simply looks at the `t2` object on the Heap, reads the instructions inside the `run()` method, and executes them directly on its own Stack.

To the JVM, calling `t2.run()` is no different than calling `System.out.println()` or `Math.max()`. It is just a standard method call. The `main` thread has to finish executing every single line of that `run()` method before it can move on to the next line of code in your program.

### Summary

* **`t2.start()`:** Main thread asks the OS for a new worker. The new worker executes `run()`. Main thread keeps moving.
* **`t2.run()`:** Main thread does the work itself. It pauses its normal flow, executes the `run()` instructions, and then continues.


### How Threads Handle I/O Operations (Like User Input)
When a thread asks for I/O (like reading a file or waiting for Scanner.nextLine()), it does not constantly check for the data or waste CPU power.

Kicked off the CPU: The OS realizes the thread cannot do any more math/logic. It immediately forces a context switch, giving the CPU to another thread.

The Learning.Wait Queue (0% CPU): The OS places the thread into a BLOCKED (or WAITING) state and parks it in a specific Learning.Wait Queue. During normal context switching, the OS completely ignores this thread. It consumes zero CPU cycles.

Hardware Interrupt: When the user finally types and hits Enter, the keyboard sends a physical electrical signal (Hardware Interrupt) to the CPU.

Waking Up: The OS sees the signal, grabs the data, wakes the thread up from the Learning.Wait Queue, and puts it back in the Ready Queue so it can resume executing on the CPU.


### Thread Lifecycle
1. NEW: The thread object is created on the Heap (new Thread()), but start() has not been called yet. The OS knows nothing about it.

2. RUNNABLE: You called start(). The thread is now ready to run. (Note: Java combines the "Ready to run" and "Actively running on the CPU" states into this single RUNNABLE state).

3. BLOCKED: The thread tried to enter a synchronized block/method, but another thread already holds the lock. It waits at the door until the lock is released.

4. WAITING: The thread is waiting indefinitely for another thread to perform a specific action. This happens when you call wait() or join() without a timeout limit.

5. TIMED_WAITING: Similar to WAITING, but with a built-in timer. This happens when you call Thread.sleep(1000) or wait(1000). Once the timer expires, it goes back to RUNNABLE.

6. TERMINATED: The run() method has completely finished executing. The thread is dead and cannot be restarted.

![Thread LifeCycle](https://cwa-prod.s3.ap-south-1.amazonaws.com/1744454857662-Frame-267-(1).png)

### The ThreadPool (`ExecutorService`) Lifecycle

A Thread Pool changes the rules of the standard thread lifecycle. Instead of a thread dying (`TERMINATED`) immediately after finishing one task, the pool keeps the thread alive to be reused for future tasks, saving the massive CPU overhead of constantly creating and destroying threads.

Here is how the lifecycle works inside a Thread Pool:

1. **Submission:** The `main` thread (Task Submitter) calls `executor.submit(task)`. The `ExecutorService` places this task into an internal **Blocking Queue** (Task Queue).
2. **Execution:** An idle worker thread in the pool grabs the task from the queue and executes its `run()` method. During this time, the thread is in the `RUNNABLE` state.
3. **The Idle Phase (Zero Context Switching):** When the worker finishes the task, it does *not* terminate. Instead, it goes back to the empty Blocking Queue and calls `take()`.
   * Because the queue is blocking, the OS immediately puts the worker thread into a `WAITING` state.
   * It consumes **0% CPU** and is ignored by the OS context scheduler until a new task arrives in the queue.
4. **Destruction:** The worker threads only reach the `TERMINATED` state when you explicitly call `executor.shutdown()`, or if the pool is a `CachedThreadPool` and the thread has been idle for too long (usually 60 seconds).

### 11. Waiting for Thread Pools to Finish: `awaitTermination()`

The `executor.awaitTermination(10, TimeUnit.SECONDS)` method pauses the current thread (usually the `main` thread) to wait for an `ExecutorService` to finish all its running tasks after a shutdown request.

**How It Works**
* **Blocking Behavior:** The thread that calls this line immediately stops and waits.
* **The Time Limit:** It waits for a maximum of the specified time (e.g., 10 seconds). If all background tasks finish *before* the 10 seconds pass, the method unblocks and returns right away.
* **Return Value:** It returns a `boolean` indicating success or failure:
   * `true`: All tasks finished successfully within the time limit.
   * `false`: The time limit ran out before the tasks could finish.

**Important Rules**
* **You MUST shutdown first:** You must call `executor.shutdown()` *before* calling `awaitTermination()`. If you do not shut down the executor first, the pool remains open to new tasks, and this method will simply wait until the timer runs out.
* **Early Exit on Timeout:** If the time limit is reached and background tasks are still running, the method stops waiting and the `main` thread moves on to the next line of code. (Note: It does *not* automatically kill the running tasks when it gives up).

## Concurrency Note: `synchronized (this)` vs. `synchronized (ClassName.class)`

In Java, synchronization behavior depends entirely on which monitor lock is acquired:

| Attribute | `synchronized (this)` | `synchronized (ClassName.class)` |
| :--- | :--- | :--- |
| **Lock Target** | Specific object instance | The JVM-wide `java.lang.Class` object |
| **Lock Scope** | Object-level (one lock per instance) | Class-level (one lock per `ClassLoader`) |
| **Equivalent To** | `public synchronized void method()` | `public static synchronized void method()` |
| **Primary Purpose** | Guarding **instance variables** (`private int x;`) | Guarding **static variables** (`private static int x;`) |

### Key Differences

1. **Instance Isolation:**
   ```java
   Counter c1 = new Counter();
   Counter c2 = new Counter();

   // Thread A calls c1.increment(); -> Locks c1
   // Thread B calls c2.increment(); -> Locks c2 (Runs concurrently, no blocking)



## 📑 Java ExecutorService: Shutdown vs. Termination Reference

### 1. The Core Difference
* **Shutdown (`shutdown()` / `shutdownNow()`)**: The **action** of starting the closing process. It is completely *non-blocking* and returns immediately.
* **Termination (`isTerminated()` / `awaitTermination()`)**: The final **state** of the executor being completely dead.

---

### 2. `awaitTermination()` Behavior
* **Blocks the Caller Thread:** It pauses the thread that invokes it (e.g., the `main` or UI thread), **not** the background worker threads.
* **No Automatic Force-Kill:** It does **NOT** forcefully stop tasks when the timeout expires. It simply pauses execution, waits for the pool to clean up, and returns a boolean:
    * `true`: All tasks finished before the timeout.
    * `false`: Timeout reached, but tasks are still running.
* **Pattern for Force Stopping:** To force tasks to stop after a timeout, you must manually capture a `false` return value and trigger `shutdownNow()` yourself.

---

### 3. Task Fates: `shutdown()` vs. `shutdownNow()`

| Task State | `shutdown()` Behavior | `shutdownNow()` Behavior |
| :--- | :--- | :--- |
| **Currently Running** | Allowed to run until **completed**. | **Interrupted** immediately via `Thread.interrupt()`. |
| **Waiting in Queue** | Allowed to start and **completed**. | **Drained/Removed** from queue and returned as a `List<Runnable>`. |
| **New Submissions** | Rejected (`RejectedExecutionException`). | Rejected (`RejectedExecutionException`). |

---

### 4. The Catch with "Forceful" Shutdown (`shutdownNow()`)
* **No Instant Kill:** `shutdownNow()` does not abruptly terminate the OS-level thread. Java cannot safely kill a running thread from the outside.
* **Relies on Cooperation:** It only sends a `Thread.interrupt()` signal.
    * **Blocking Tasks:** If a task is blocked (e.g., `Thread.sleep()`, `Object.wait()`), it throws an `InterruptedException` and exits.
    * **CPU-Bound Tasks:** If a task is doing heavy calculations or pure loops, it **will run forever** unless you explicitly check `Thread.currentThread().isInterrupted()`.

---

### 5. Why `isTerminated()` is Not Immediate After `shutdownNow()`
Even though `shutdownNow()` signals an immediate stop, `isTerminated()` will return `false` for a brief moment because:
* **Asynchronous Cleanup:** The worker threads need a few milliseconds to process their `catch` blocks and exit their execution loops.
* **Thread Vitality:** An executor pool is only considered *Terminated* when every single worker thread inside it has completely died. Because the calling thread moves faster than the worker threads' cleanup code, you must use `awaitTermination()` to block until they fully exit.

---

### 🛠️ Standard Robust Shutdown Patterns

#### Pattern A: The Recommended Three-Step Shutdown
```java
public void safeShutdown(ExecutorService executor) {
    executor.shutdown(); // 1. Stop accepting new tasks
    try {
        // 2. Wait a reasonable time for existing tasks to finish
        if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
            System.out.println("Timeout reached. Forcing cancellation...");
            List<Runnable> droppedTasks = executor.shutdownNow(); // 3. Cancel currently executing tasks
            System.out.println("Dropped " + droppedTasks.size() + " tasks that never started.");
            
            // Optional: Wait a bit for tasks to respond to the interrupt signal
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                System.err.println("Pool did not terminate even after shutdownNow()");
            }
        }
    } catch (InterruptedException ie) {
        // (Re-)Cancel if current thread also interrupted
        executor.shutdownNow();
        // Preserve interrupt status
        Thread.currentThread().interrupt();
    }
}
```

#### Pattern B: Cooperative Interrupt-Checking Task
```java
executor.submit(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        try {
            // Your core application logic goes here
            
            // Example of a blocking operation
            Thread.sleep(2000); 
        } catch (InterruptedException e) {
            // Crucial: Re-assert the interrupt flag so the loop condition catches it
            Thread.currentThread().interrupt(); 
            System.out.println("Task was safely interrupted during sleep. Exiting...");
            break;
        }
    }
});
```

---

## Java Exceptions: Checked vs. Unchecked

You don't need to memorize a giant list—you can tell them apart using one simple rule of thumb based on why the error happens, plus a few quick checks in your IDE.

### 1. The Practical Rule of Thumb ("Whose Fault Is It?")

Java designers separated exceptions based on whether the problem is outside your code's control or a bug in your code:

* **Checked Exceptions = External Environment Problems**
  These happen even when your code is written perfectly. They involve things outside your program, like files, networks, or databases.
  * **Examples:** File doesn't exist (`FileNotFoundException`), network drops (`IOException`), database fails (`SQLException`), or a thread is interrupted (`InterruptedException`).
* **Unchecked Exceptions = Programming Bugs**
  These happen because of a mistake in your code logic that you should fix rather than catch.
  * **Examples:** Calling a method on `null` (`NullPointerException`), dividing by zero (`ArithmeticException`), going past an array's end (`ArrayIndexOutOfBoundsException`), or passing bad data (`IllegalArgumentException`).

### 2. How to Check in Your Code Editor (IDE)

In daily programming, developers don't memorize lists—they let their editor (IntelliJ, Eclipse, VS Code) tell them:

* **Hover over the method:** When you call a method (like `FileReader()`), hover your mouse over it. If the popup signature shows `throws IOException`, it is almost always a checked exception.
* **Go to Definition:** `Ctrl+Click` (or `Cmd+Click`) on the exception name to open its source file. Look at the top line:
  * `extends RuntimeException` (or a child of it) → **Unchecked**
  * `extends Exception` (and not `RuntimeException`) → **Checked**

### 3. The Most Common Ones to Know

While there are dozens of exceptions in Java, 90% of what you will see in real projects comes down to this short list:

| Common Checked Exceptions | Common Unchecked Exceptions |
| :--- | :--- |
| `IOException` | `NullPointerException` |
| `FileNotFoundException` | `IllegalArgumentException` |
| `SQLException` | `IndexOutOfBoundsException` |
| `ClassNotFoundException` | `ArithmeticException` |
| `InterruptedException` | `NumberFormatException` |
| `ParseException` | `ClassCastException` |

### 4. When Exceptions Happen vs. When They Are Checked

All exceptions actually happen at **runtime**—the difference is when the compiler checks that you have a backup plan for them.

A common misconception is that "checked exceptions happen at compile time." Neither type actually occurs during compilation because your code isn't running yet. Instead, the timing refers to when the rules are enforced.

#### How the Timing Works

| Aspect | Checked Exceptions | Unchecked Exceptions |
| :--- | :--- | :--- |
| **When the error happens** | At runtime (when the program is running). | At runtime (when the program is running). |
| **When the compiler checks your code** | At compile time. The compiler blocks you from building the app until you write a `try-catch` or `throws` plan. | Never. The compiler assumes your logic is fine and lets you build the app without forcing any `try-catch` blocks. |
| **What happens if you don't handle it** | Your code fails to compile (you cannot even start the program). | Your code compiles fine, and the program crashes at runtime when it hits the bug. |

#### Why This Timing Difference Matters in Real Life

* **Safety for risky operations (Checked):** Because the compiler forces you to handle checked exceptions before the program can even run, you cannot accidentally forget that a file might be missing or a network might drop. It forces you to write recovery logic (like showing a `"File not found"` message to the user) upfront.
* **Cleaner code without clutter (Unchecked):** Imagine if you had to write `try-catch` around every single division (`/`) or every object call (`.`) in case something was `null` or `0`. Your code would become unreadable. Leaving unchecked exceptions to runtime keeps code clean and lets bugs surface immediately during testing so you can fix the root logic.

> **A Simple Analogy**
> * **Checked Exception:** Like an airport security check before boarding. They verify you have a parachute (`try-catch`) before you are allowed to take off (compile).
> * **Unchecked Exception:** Like forgetting to tie your shoelaces. Nobody stops you at the door (compile time), so you walk out fine, and you only trip (crash) while you are actually running (runtime).

---

## FastAPI (`async`/`await`) vs. Java (`ExecutorService`)

| Feature | FastAPI (`async`/`await`) | Java (`ExecutorService`) |
| :--- | :--- | :--- |
| **Core Model** | Asynchronous Event Loop (Cooperative) | Multi-threading (Preemptive) |
| **Number of Threads** | Usually 1 main thread handling thousands of tasks. | A pool of multiple OS threads (e.g., 10 or 50 threads). |
| **When Switching Happens** | Explicitly when your code hits an `await` keyword. | Automatically at any microsecond, decided by the OS/JVM. |
| **Cost of Switching** | Extremely cheap (just swapping function pointers in memory). | Expensive (OS must save/load CPU registers and thread stacks). |
| **Best Use Case** | High I/O workloads (APIs, database queries, network calls). | CPU-heavy calculations or traditional blocking I/O. |

### When `ExecutorService` Switches Context

Unlike FastAPI—where you control the exact pause points with `await`—you do not control when `ExecutorService` switches tasks. Switching happens in two ways:

1. **OS Time-Slicing (Preemption):** If you have 20 active threads running on an 8-core CPU, the operating system rapidly pauses and resumes threads every few milliseconds so every task gets a fair turn on the CPU. This can happen mid-line in your code.
2. **Blocking Operations:** If a thread in the pool hits a blocking call—like `Thread.sleep()`, reading a file, or waiting on a slow database response—the OS puts that thread to sleep and immediately assigns the CPU core to another runnable thread in the pool.

---

## `ThreadPoolExecutor` Incident: Why `AbortPolicy` Caused the Terminal to Hang

**Context:** `ThreadPoolExecutorExample.java` created a pool with `corePoolSize = 2`, `maximumPoolSize = 4`, `keepAliveTime = 10s`, `ArrayBlockingQueue<>(2)`, and `ThreadPoolExecutor.AbortPolicy()`, then submitted 10 tasks in a loop followed by `executorService.shutdown()`.

### What Happened

1. **Capacity Limit Hit on Task 7:**
   * Maximum concurrent capacity = `maximumPoolSize (4)` + `queue capacity (2)` = **6 tasks**.
   * Tasks 1, 2, 5, and 6 ran on the 4 worker threads, and tasks 3 and 4 filled the queue.
   * When the loop tried to submit **task 7**, `AbortPolicy` threw an uncaught `RejectedExecutionException` on the `main` thread.
2. **`shutdown()` Was Never Reached:**
   * Because `RejectedExecutionException` crashed `main` inside the loop, execution never reached `executorService.shutdown()`.
   * The pool stayed in the `RUNNING` state even though `main` had exited.
3. **Why the JVM / Terminal Did Not Terminate:**
   * `ThreadPoolExecutor` creates **non-daemon** worker threads by default, and the JVM only exits once all non-daemon threads finish.
   * After tasks 1–6 completed, the 2 extra threads above `corePoolSize` exited after the `10s` `keepAliveTime`.
   * However, **the 2 core threads stayed alive forever** waiting on the empty queue (`allowCoreThreadTimeOut` defaults to `false`), keeping the process hanging indefinitely.

### Fix: Always Call `shutdown()` in `finally`

Wrap task submission in `try / finally` so `shutdown()` runs even if a task is rejected, and optionally catch `RejectedExecutionException` per task if you want the loop to keep submitting/handling remaining items:

```java
try {
    for (int i = 0; i < 10; i++) {
        int taskId = i + 1;
        try {
            executorService.submit(() -> {
                // task work
            });
        } catch (RejectedExecutionException e) {
            System.out.println("Task " + taskId + " rejected");
        }
    }
} finally {
    executorService.shutdown(); // Always runs so core threads can terminate after queued work finishes
}
```

---

## `Wait.java` Doubts: `wait()`, `notify()`, and `synchronized`

### 1. Can a waiting thread notify?
**No.** When a thread calls `wait()`, it pauses in the `WAITING` state and stops executing instructions—so it cannot run `notify()` or `notifyAll()` until another thread wakes (or interrupts) it.
* In `Wait.java`, calling `resource.run()` inside **both** `t1` and `t2` causes both threads to hit `wait()` and pause forever, so `t2` never reaches `NotifyExample()`.

### 2. Why is `synchronized` used in `Wait.java`?
* `wait()`, `notify()`, and `notifyAll()` belong to `Object` and **require the calling thread to own that object's monitor lock** (`this` / `resource`). Calling them without `synchronized` throws `IllegalMonitorStateException` at runtime.
* `wait()` atomically releases the lock while suspending the thread and re-acquires it before returning after `notify()`, preventing race conditions and lost wakeups.

---

## Thread Starvation, Priority & `ThreadPoolExecutor` Fair Scheduling (`ThreadStarvation.java`)

### 1. Why High-Priority Threads Didn't Do More Work Initially
* **`Thread.sleep()` avoids CPU contention:** Sleeping puts threads into `TIMED_WAITING` (zero CPU usage). Thread priorities are OS scheduler hints for **CPU-bound (`RUNNABLE`)** threads competing for CPU cores.
* **`synchronized` is unfair:** Java's intrinsic monitor lock does not pick waiting threads by priority.
* **Unequal work & iteration caps:** Sleeping `20 + (10 * priority)` ms made high-priority threads hold the lock longer, small priorities (`1, 3, 5`) showed little contrast, and a fixed 10-iteration loop capped everyone at 100 completions.

### 2. Why CPU-Bound Priority Contention Produces Millions of Iterations & Starvation
When switching to pure CPU work (`Math.sqrt` loop) with `while (running)`, **no `sleep`**, **no `synchronized`**, full priority spread (`MIN_PRIORITY = 1`, `NORM_PRIORITY = 5`, `MAX_PRIORITY = 10`), and more threads than CPU cores:
* **Millions of iterations in 3 seconds:** Each 1,000-step math loop takes microseconds (and HotSpot JIT heavily optimizes fixed loops), so all CPU cores combined execute millions of iterations.
* **True Starvation on Windows:** Windows maps Java `1 / 5 / 10` directly to `LOWEST / NORMAL / HIGHEST` OS thread priorities. Because threads stay `RUNNABLE` 100% of the time, the OS gives almost all CPU time to High (`10`), leftovers to Medium (`5`), and only tiny anti-starvation bursts to Low (`1`).

### 3. Thread Lifecycle & Why `threads[]` + `join()` Matters
* **During the `3000 ms` `while (running)` loop:** Worker threads stay `RUNNABLE` (alternating between running on a core and waiting in the OS ready queue) and **never reach `TERMINATED`** until `main` sets `running = false`.
* **Why `running` must be `volatile`:** Without `volatile`, worker threads could cache `running = true` in CPU registers/caches and never exit the loop.
* **Why `for (Thread t : threads) { t.join(); }` is needed (vs. just `thread.start()`):**
  1. Without `join()`, `main` reads `completedTask` while some threads are still mid-iteration and about to increment the counter.
  2. If you reset `completedTask` and set `running = true` for a second run without `join()`, a starved Low-priority thread from the first run might not check `running` before it flips back to `true`, leaking old threads into the second run.

### 4. `ThreadPoolExecutor` Doubt: Do Queued Tasks Wait or Get Switched Mid-Execution?
**Queued tasks keep waiting until a worker thread completely finishes its current `task.run()`.**

There are two separate levels of switching:
1. **OS Scheduler (switches *threads*, not *tasks*):** The OS preempts worker threads on CPU cores every few milliseconds, but when a worker resumes, it continues the **same** `task.run()` call where it left off.
2. **`ThreadPoolExecutor` Worker Loop (runs one task to completion):**
   ```java
   while (task != null || (task = getTask()) != null) {
       task.run(); // Worker stays bound to this task until run() returns
   }
   ```
   A worker only calls `getTask()` for the next queued task **after `task.run()` returns**.

### 5. Why `while (running)` & `setDaemon(true)` Failed in `workWithPool()`—And the Fair Fix
* **`t.setDaemon(true)` does NOT make scheduling fair:** It only allows the JVM to exit without calling `shutdown()`.
* **Why `while (running)` starved queued tasks:** In a 4-thread pool (`corePoolSize = 4`, `maximumPoolSize = 4`), the first 4 `PriorityTask`s (`i = 0, 1, 2, 3` → groups `0, 1, 2, 0`) hold all 4 workers for the entire 3 seconds while tasks `4..29` sit idle in the queue (and Group 0 gets 2 threads while Groups 1 and 2 only get 1).
* **How to get Fair Scheduling in `ThreadPoolExecutor`:**
  1. **Use finite units of work (`runOneUnit(group)`)** instead of `while (running)` inside each pooled task, so workers finish quickly and keep pulling from the queue.
  2. **Use a fair FIFO queue** (`new ArrayBlockingQueue<>(100, true)`) with equal-priority pool threads and `CallerRunsPolicy` (to throttle submission cleanly without OOM).
  3. **Always call `executor.shutdown()` + `executor.awaitTermination(...)`** so all queued tasks finish before printing results.

---

## `execute()` vs. `submit()` & `Future` (`FutureExample.java`)

### 1. `Executor.execute()` vs. `ExecutorService.submit()`

| Feature | `execute(Runnable)` | `submit(Runnable / Callable)` |
| :--- | :--- | :--- |
| **Defined in** | `Executor` interface | `ExecutorService` interface |
| **Task types** | `Runnable` only | `Runnable` and `Callable<T>` |
| **Return type** | `void` (fire-and-forget) | `Future<?>` / `Future<T>` |
| **Uncaught exceptions** | Propagates to worker's `UncaughtExceptionHandler` (prints immediately) | **Captured inside the `Future`** (silent until `future.get()` throws `ExecutionException`) |

*(Internally, `submit()` wraps the task in a `FutureTask` and delegates to `execute()`.)*

### 2. Key Notes from `FutureExample.java`
* **Avoid Naming Collisions:** Never name your class `Future` if importing `java.util.concurrent.Future` (Java rejects importing a class with the same simple name as the class defined in that file). Use a distinct name like `FutureExample`.
* **Checked Exceptions on `future.get()`:** `future.get()` throws both `InterruptedException` and `ExecutionException`.
* **How `service.invokeAll(tasks)` Works:**
  * Submits all `10` `Callable` tasks to the `2`-thread fixed pool (`Executors.newFixedThreadPool(2)`).
  * **Blocks `main`** until all 10 tasks finish, then returns `List<Future<String>> fts`.
  * Because `invokeAll()` has already waited for every task, `f.get()` in the loop returns immediately without blocking.

### 3. Streams vs. `for` Loops (and Why `fts.stream()` Is Sequential)
* **`.stream()` is sequential:** `fts.stream().forEach(...)` runs one item at a time on the calling (`main`) thread—NOT in parallel.
* **`.parallelStream()` is NOT 1 thread per item:** It uses `ForkJoinPool.commonPool()` (`CPU cores - 1` worker threads), which is designed for CPU-bound work, not blocking calls like `Thread.sleep()` or blocking `future.get()`.
* **Vertical (Element-by-Element) Execution:** Streams push each element vertically through stateless stages (`filter` → `map` → terminal op) one by one—allowing lazy evaluation and short-circuiting (`findFirst`, `anyMatch`, `limit`). Stateful ops like `sorted()` act as a barrier that buffers upstream elements first.
* **When a `for-each` loop is cleaner:** Stream lambdas cannot throw checked exceptions, forcing a `try-catch` inside `fts.stream().forEach(...)`. A `for (Future<String> f : fts)` loop lets `main`'s `throws InterruptedException, ExecutionException` handle `f.get()` cleanly.

---

## `ScheduledExecutorService` (`Schedulers.java`)

### 1. Three Scheduling Modes

| Method | Behavior |
| :--- | :--- |
| `schedule(task, 3, SECONDS)` | Runs **once** after a 3-second delay. |
| `scheduleWithFixedDelay(task, 0, 2, SECONDS)` | Waits **2 seconds after the previous run finishes** before starting the next run. |
| `scheduleAtFixedRate(task, 0, 2, SECONDS)` | Targets a **fixed cadence** (`0s, 2s, 4s, 6s...`). If a run overruns, the next run starts immediately once the current run finishes. |

### 2. Fixed-Rate Overrun & Catch-Up in `Schedulers.java`
* **No self-overlap:** Even with multiple threads (`newScheduledThreadPool(N)`), a single `scheduleAtFixedRate` task **never runs concurrently with itself**. The next execution is only queued after the current one finishes.
* **Immediate catch-up when delayed:** In `Schedulers.java` (`period = 2s`), Turn 0 sleeps `5s` (`Thread.sleep(5000)`), missing the `2s` and `4s` scheduled slots. Once Turn 0 finishes at `5s`:
  * **Turn 1** (`2s` slot) starts **immediately at `5s`** (`0.5s` work → ends ~`5.5s`).
  * **Turn 2** (`4s` slot) starts **immediately at ~`5.5s`** (`0.5s` work → ends `6s`).
  * **Turn 3** (`6s` slot) runs at `6s` and resumes the normal `2s` cadence.

### 3. Lambda Scope (`effectively final`) & Time Diffs
* **Why `AtomicInteger turn` instead of `int turn`:** Lambdas can only capture local variables that are `final` or **effectively final** (never reassigned), so `turn++` inside the lambda fails to compile. `AtomicInteger` keeps the reference unchanged while providing thread-safe `turn.getAndIncrement()`.
* **Why `System.currentTimeMillis()` instead of `LocalTime.getSecond()`:** `getSecond()` wraps from `59` back to `0` each minute, producing negative time differences; `System.currentTimeMillis() - startMs` measures elapsed time monotonically.

---

## `synchronized` & `join()` (`Synchronization.java`)

### 1. Why `SyncCounter.increment()` Needs `synchronized`
* **`count++` is NOT atomic:** Even though it is one line of Java, it executes in 3 steps: **read `count` → add `1` → write `count` back**. Without synchronization, two threads could read the same value and overwrite each other (lost update).
* **Object-level mutual exclusion:** Marking `increment()` as `synchronized` forces each thread (`Thread-0` through `Thread-4`) to acquire the intrinsic monitor lock on the shared `SyncCounter` instance (`counter`) before entering.
  * Each thread runs `Start increment` → `count++` → `End increment` without another thread interleaving inside `increment()`.
  * The final count is reliably `5`.

### 2. Why `threads[i].join()` Is Used Before `getCount()`
* Calling `threads[i].join()` pauses **`main` only** (all 5 workers are already running concurrently from `start()`) until every worker thread finishes `run()`.
* **Prevents premature reads:** Without `join()`, `main` would run `counter.getCount()` immediately while workers are still running and print `0`, `1`, `2`, etc.
* **Memory visibility (`happens-before`):** When `threads[i].join()` returns, all writes made by `threads[i]` before exiting are guaranteed to be visible to `main`—even though `getCount()` itself is not `synchronized`.

---

## `volatile` Visibility (`Volatile.java`)

### 1. Why `running` Is Marked `volatile`
* In `Volatile.java`, `workerThread` spins inside `while (running) { counter++; }` (`runTask()`), while `main` sleeps `1000 ms` and calls `ve.stopTask()` (`running = false`).
* **Without `volatile`:** The JIT compiler or CPU can cache `running = true` in a thread-local CPU register/cache. `workerThread` might never notice `main` set `running = false` and **hang in an infinite loop** (so `threadExample.join()` never returns).
* **With `volatile`:** Every write to `running` is immediately visible across threads, and every read fetches the latest value from main memory—so `workerThread` detects `false`, exits `runTask()`, and `threadExample.join()` completes cleanly.

### 2. Why `counter` in `runTask()` Does NOT Need `volatile` or `synchronized`
* `int counter = 0` is a **local variable** inside `runTask()`. Local variables live on `workerThread`'s private Stack and are never shared with `main`.

### 3. `volatile` vs. `synchronized` vs. `Atomic*`

| Mechanism | Guarantees Visibility? | Guarantees Atomicity (`count++`)? | Best Used For |
| :--- | :--- | :--- | :--- |
| **`volatile`** | Yes | **No** (read-modify-write still races) | Simple status flags (`running = false`) where one thread writes or writes don't depend on the current value. |
| **`synchronized`** | Yes | Yes (mutual exclusion via lock) | Multi-step critical sections (`SyncCounter.increment()`), compound invariants, `wait()`/`notify()`. |
| **`AtomicInteger` / `AtomicLong`** | Yes | Yes (lock-free CPU CAS) | Single shared counters/flags updated concurrently (`completedTask[group].incrementAndGet()`). |






