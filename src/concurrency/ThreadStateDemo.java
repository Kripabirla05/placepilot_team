package concurrency;

public class ThreadStateDemo {

    private static int unsafeCount = 0;
    private static int safeCount = 0;

    private static void unsafeIncrement() {
        int temp = unsafeCount;
        Thread.yield();
        unsafeCount = temp + 1;
    }
    private static synchronized void safeIncrement() { safeCount++; }

    public void run() throws InterruptedException {
        stateDemo();
        daemonAndPriorityDemo();
        raceDemo();
    }

    private void stateDemo() throws InterruptedException {
        System.out.println("\n--- 1) Thread states ---");
        final Object lock = new Object();
        final Object waitLock = new Object();

        Thread holder = new Thread(() -> {
            synchronized (lock) {
                try { Thread.sleep(1000); } catch (InterruptedException e) { }
            }
        }, "Holder");

        Thread blocked = new Thread(() -> {
            synchronized (lock) { }
        }, "Blocked");

        Thread waiter = new Thread(() -> {
            synchronized (waitLock) {
                try { waitLock.wait(); } catch (InterruptedException e) { }
            }
        }, "Waiter");

        System.out.println("Holder before start() : " + holder.getState());
        holder.start();
        Thread.sleep(150);
        blocked.start();
        waiter.start();
        Thread.sleep(250);
        System.out.println("Holder (sleeping)     : " + holder.getState());
        System.out.println("Blocked (needs lock)  : " + blocked.getState());
        System.out.println("Waiter (wait())       : " + waiter.getState());

        synchronized (waitLock) {
            waitLock.notify();
        }
        holder.join();
        blocked.join();
        waiter.join();
        System.out.println("Holder after join()   : " + holder.getState());
    }

    private void daemonAndPriorityDemo() throws InterruptedException {
        System.out.println("\n--- 2) Daemon thread and priority ---");
        Thread t = new Thread(() -> { }, "DemoThread");
        t.setDaemon(true);
        t.setPriority(Thread.MAX_PRIORITY);
        System.out.println("Name=" + t.getName() + ", daemon=" + t.isDaemon() + ", priority=" + t.getPriority());
        System.out.println("Main thread priority = " + Thread.currentThread().getPriority() + " (normal = 5)");
    }

    private void raceDemo() throws InterruptedException {
        System.out.println("\n--- 3) Race condition ---");
        unsafeCount = 0;
        safeCount = 0;
        Runnable task = () -> {
            for (int i = 0; i < 20000; i++) {
                unsafeIncrement();
                safeIncrement();
            }
        };
        Thread a = new Thread(task, "A");
        Thread b = new Thread(task, "B");
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("Expected value       : 40000");
        System.out.println("Without synchronized : " + unsafeCount + "  (usually less: race condition)");
        System.out.println("With synchronized    : " + safeCount);
    }
}
