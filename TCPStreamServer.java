import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPStreamServer {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(9000);
        System.out.println("TCP stream server on port 9000...");

        Socket client = server.accept();
        System.out.println("Client connected.");

        InputStream in = client.getInputStream();
        byte[] buffer = new byte[8];

        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            String text = new String(buffer, 0, bytesRead);
            System.out.println("Received: [" + text + "]");
        }

        client.close();
        server.close();
    }
}
