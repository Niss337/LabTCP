import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer {

    private int port;

    public TCPServer(int port) {
        this.port = port;
    }

    public TCPServer() {
        this(8080); // default port
    }

    public void launch() {
        ServerSocket serverSocket = null;
        Socket clientSocket = null;

        try {
            System.out.println("Starting TCP server on port " + port + "...");
            serverSocket = new ServerSocket(port);
            System.out.println("Server is ready. Waiting for a client...");

            // Wait for one client
            clientSocket = serverSocket.accept();
            String clientIp = clientSocket.getInetAddress().getHostAddress();
            System.out.println("Client connected: " + clientIp);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())); // default charset
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);


            String line;
            // we Read lines until the client closes the connection
            while ((line = in.readLine()) != null) {
                System.out.println("From " + clientIp + ": " + line);
                // Echo with IP in front
                out.println(clientIp + " : " + line);
            }

            System.out.println("Client disconnected.");

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            // Close  the sockets
            try {
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {

            }
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {

            }
            System.out.println("Server stopped.");
        }
    }

    @Override
    public String toString() {
        return "TCPServer on port " + port;
    }

    public static void main(String[] args) {
        int port = 8080;

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port, using 8080.");
            }
        }

        TCPServer server = new TCPServer(port);
        server.launch();
    }
}
