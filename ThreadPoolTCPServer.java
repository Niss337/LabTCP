import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolTCPServer {

    private int port;
    private ExecutorService threadPool;
    private static AtomicInteger clientCounter = new AtomicInteger(0);

    public ThreadPoolTCPServer(int port) {
        this.port = port;
        this.threadPool = Executors.newFixedThreadPool(10);
    }

    public void launch() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Thread Pool Server started on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = clientCounter.incrementAndGet();

                System.out.println("Accepted client " + clientId);

                threadPool.execute(() -> {
                    ConnectionThread handler = new ConnectionThread(clientSocket, clientId);
                    handler.run();
                });

                // We print the server’s performance state here
                printThreadStats();
            }


        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private void printThreadStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== Thread Statistics ===");
        System.out.println("Active threads: " + (Thread.activeCount() - 1));
        System.out.println("Memory usage: " +
                (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
    }

    public void shutdown() {
        threadPool.shutdown();
        System.out.println("Server shutdown initiated");
    }

    public static void main(String[] args) {
        int port = 8080;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        new ThreadPoolTCPServer(port).launch();
    }
}
