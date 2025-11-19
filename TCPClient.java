import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;

public class TCPClient {

    private String host;
    private int port;
    private int sequenceNumber = 1;

    private static final int MAX_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 2000;

    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // we Try to connect with retries
    private Socket connectWithRetry() throws NetworkException {
        int attempt = 1;

        while (attempt <= MAX_RETRIES) {
            try {
                System.out.println("Connecting to " + host + ":" + port +
                        " (attempt " + attempt + "/" + MAX_RETRIES + ")...");
                Socket socket = new Socket(host, port);
                System.out.println("Connected to server.");
                return socket;
            } catch (IOException e) {
                System.out.println("Connection attempt " + attempt + " failed: " + e.getMessage());
                if (attempt == MAX_RETRIES) {
                    throw new NetworkException(
                            NetworkException.ErrorType.CONNECTION_FAILED,
                            "Unable to connect to server after " + MAX_RETRIES + " attempts.",
                            e
                    );
                }
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {

                }
                attempt++;
            }
        }


        throw new NetworkException(
                NetworkException.ErrorType.CONNECTION_FAILED,
                "Unknown connection error.");
    }

    public void start() {
        Socket socket = null;

        try {
            // Use our retry-based connection
            socket = connectWithRetry();

            BufferedReader serverIn = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader userIn = new BufferedReader(
                    new InputStreamReader(System.in));

            System.out.println("Type a message (or 'exit' to quit):");

            String userLine;
            while ((userLine = userIn.readLine()) != null) {

                if (userLine.equalsIgnoreCase("exit")) {
                    System.out.println("Goodbye.");
                    break;
                }

                // Build protocol message for  TYPE|SEQ|LENGTH|BODY
                String type = "MSG";
                int seq = sequenceNumber++;
                int length = userLine.length();

                String formattedMessage = type + "|" + seq + "|" + length + "|" + userLine;

                try {
                    serverOut.println(formattedMessage);
                    if (serverOut.checkError()) {
                        throw new NetworkException(
                                NetworkException.ErrorType.SEND_FAILED,
                                "Error while sending data to server.");
                    }
                } catch (NetworkException ne) {
                    System.out.println("Network error (" + ne.getType() + "): " + ne.getMessage());
                    break;
                }


                String response;
                try {
                    response = serverIn.readLine();
                    if (response == null) {
                        throw new NetworkException(
                                NetworkException.ErrorType.RECEIVE_FAILED,
                                "Server closed the connection.");
                    }
                } catch (IOException e) {
                    throw new NetworkException(
                            NetworkException.ErrorType.RECEIVE_FAILED,
                            "Error while receiving data from server.",
                            e
                    );
                }

                String[] parts = response.split("\\|", 4);
                if (parts.length != 4) {
                    System.out.println("Invalid response format from server: " + response);
                    continue;
                }

                String respType = parts[0];
                String respSeq  = parts[1];
                String respLen  = parts[2];
                String respBody = parts[3];

                System.out.println("[type=" + respType +
                        ", seq=" + respSeq +
                        ", len=" + respLen +
                        "] " + respBody);
            }

        } catch (NetworkException ne) {
            System.out.println("FATAL network error (" + ne.getType() + "): " + ne.getMessage());
        } catch (IOException e) {
            System.out.println("Client I/O error: " + e.getMessage());
        } finally {
            try {
                if (socket != null) socket.close();
            } catch (IOException e) {

            }
            System.out.println("Client stopped.");
        }
    }

    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println("Usage: java TCPClient <host> <port>");
            System.out.println("Example: java TCPClient localhost 8080");
            return;
        }

        String host = args[0];
        int port;

        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port.");
            return;
        }

        TCPClient client = new TCPClient(host, port);
        client.start();
    }
}
