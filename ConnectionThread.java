import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
public class ConnectionThread extends Thread {

    private Socket clientSocket;
    private int clientId;
    private long startTime; // used later for session duration

    public ConnectionThread(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {
        String clientIp = clientSocket.getInetAddress().getHostAddress();
        startTime = System.currentTimeMillis();

        System.out.println("[" + new java.util.Date() + "] Client " + clientId
                + " connected from " + clientIp);
        BufferedReader in = null;
        PrintWriter out = null;
        try {
            // we Set up input/output streams
            in  = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            // after we Send welcome message with client ID
            out.println("Welcome! You are client #" + clientId + ". Type 'quit' to disconnect.");

            // Echo loop from Session 3
            String line;
            while ((line = in.readLine()) != null) {
                String trimmed = line.trim();

                if ("quit".equalsIgnoreCase(trimmed)) {
                    out.println("Goodbye client #" + clientId + "!");
                    break;
                }

                System.out.println("Client " + clientId + " says: " + line);
                out.println("Echo to client " + clientId + ": " + line);
            }

        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());
        } finally {
            cleanup(in, out);
        }
    }

    private void cleanup(BufferedReader in, PrintWriter out) {
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}

        if (out != null) {
            out.close();
        }

        try {
            clientSocket.close();
        } catch (IOException ignored) {}

        long durationMs = System.currentTimeMillis() - startTime;
        long seconds = durationMs / 1000;

        System.out.println("[" + new java.util.Date() + "] Client " + clientId
                + " disconnected. Session duration: " + durationMs + " ms (" + seconds + " s).");
    }

}
