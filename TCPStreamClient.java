import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class TCPStreamClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 9000);
        System.out.println("Connected to stream server.");

        OutputStream out = socket.getOutputStream();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter text: ");
            String msg = sc.nextLine();
            if (msg.equalsIgnoreCase("exit")) break;

            out.write(msg.getBytes());
        }

        socket.close();
    }
}
