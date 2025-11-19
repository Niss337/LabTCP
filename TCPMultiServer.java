import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPMultiServer {

    private int port;
    private int nextSessionId = 1; // session ID counter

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
            System.out.println("Multi-server ready. Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientIp = clientSocket.getInetAddress().getHostAddress();

                int sessionId = nextSessionId++;  // we assign a new session ID
                System.out.println("New client " + clientIp + " -> session " + sessionId);

                ConnectionThread clientThread = new ConnectionThread(clientSocket, sessionId);
                clientThread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                // ignore
            }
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
