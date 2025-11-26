import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class TCPMultiServer {

    private int port;
    private static AtomicInteger clientCounter = new AtomicInteger(0);

    public TCPMultiServer(int port) {
        this.port = port;
    }

    public TCPMultiServer() {
        this(8080);
    }

    public void launch() {
        ServerSocket serverSocket = null;

        try {
            System.out.println("Starting multi-client TCP server on port " + port + "...");
            serverSocket = new ServerSocket(port);
            System.out.println("Multithreaded server ready. Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientIp = clientSocket.getInetAddress().getHostAddress();

                int clientId = clientCounter.incrementAndGet(); // thread-safe ID
                System.out.println("New client " + clientIp + " -> clientId " + clientId);

                // Create and start thread for each client
                ConnectionThread clientThread = new ConnectionThread(clientSocket, clientId);
                clientThread.start();

                System.out.println("Active threads: " + (Thread.activeCount() - 1)); // exclude main thread
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException ignored) {}
            System.out.println("TCPMultiServer stopped.");
        }
    }

    public static void main(String[] args) {
        int port = 8080;

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port. Using 8080.");
            }
        }

        TCPMultiServer server = new TCPMultiServer(port);
        server.launch();
    }
}
