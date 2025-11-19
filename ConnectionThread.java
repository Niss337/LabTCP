import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ConnectionThread extends Thread {

    private Socket clientSocket;
    private int sessionId;
    private long startTime; // for connection duration

    public ConnectionThread(Socket clientSocket, int sessionId) {
        this.clientSocket = clientSocket;
        this.sessionId = sessionId;
    }


    private void logError(String message, Exception e) {
        long now = System.currentTimeMillis();
        System.err.println(
                "[ERROR] t=" + now +
                        " ms, session=" + sessionId +
                        " - " + message +
                        " (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")"
        );
    }

    @Override
    public void run() {
        String clientIp = clientSocket.getInetAddress().getHostAddress();
        startTime = System.currentTimeMillis();

        System.out.println("Session " + sessionId + " started for client " + clientIp);

        try {

            clientSocket.setSoTimeout(60000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            String line;

            while ((line = in.readLine()) != null) {

                System.out.println("Session " + sessionId + " raw: " + line);


                String[] parts = line.split("\\|", 4);
                if (parts.length != 4) {
                    System.out.println("Session " + sessionId + " - invalid message format.");
                    continue;
                }

                String type   = parts[0];
                String seqStr = parts[1];
                String lenStr = parts[2];
                String body   = parts[3];

                int declaredLength = -1;
                try {
                    declaredLength = Integer.parseInt(lenStr);
                } catch (NumberFormatException e) {
                    System.out.println("Session " + sessionId + " - invalid length field.");
                    continue;
                }

                if (body.length() != declaredLength) {
                    System.out.println(
                            "Session " + sessionId +
                                    " - length mismatch (declared " + declaredLength +
                                    ", actual " + body.length() + ")"
                    );
                }

                System.out.println(
                        "Session " + sessionId + " from " + clientIp +
                                " TYPE=" + type +
                                " SEQ=" + seqStr +
                                " LEN=" + declaredLength +
                                " BODY=\"" + body + "\""
                );


                String echoBody = clientIp + " : " + body;
                int echoLen = echoBody.length();
                String response = "ECHO" + "|" + seqStr + "|" + echoLen + "|" + echoBody;

                out.println(response);
            }

            System.out.println("Session " + sessionId + " - client closed connection.");

        } catch (SocketTimeoutException e) {
            // No data during 60s to see the changes
            logError("Inactivity timeout (no data for 60 seconds)", e);
        } catch (IOException e) {
            logError("I/O error while communicating with client " + clientIp, e);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {

            }
            long durationMs = System.currentTimeMillis() - startTime;
            long seconds = durationMs / 1000;
            System.out.println(
                    "Session " + sessionId +
                            " closed. Duration: " + durationMs + " ms (" + seconds + " s)."
            );
        }
    }
}
