public class ThreadTest extends Thread {

    private int counter = 0;

    public ThreadTest(String name) {
        super(name);
    }

    @Override
    public void run() {
        while (true) {
            System.out.println(getName() + " : " + counter++);
            try {
                Thread.sleep(100); // 100 ms
            } catch (InterruptedException e) {
                System.out.println(getName() + " interrupted. Stopping.");
                break;
            }
        }
    }

    public static void main(String[] args) {

        ThreadTest t1 = new ThreadTest("Thread-1");
        ThreadTest t2 = new ThreadTest("Thread-2");
        ThreadTest t3 = new ThreadTest("Thread-3");

        t1.start();
        t2.start();
        t3.start();


        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {

        }


        t1.interrupt();
        t2.interrupt();
        t3.interrupt();
    }
}
