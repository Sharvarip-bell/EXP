
import java.io.*;
import java.net.*;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        System.out.println("TCP Server waiting...");

        Socket socket = server.accept();

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        String msg = in.readLine();
        System.out.println("Received: " + msg);

        socket.close();
        server.close();
    }
}
