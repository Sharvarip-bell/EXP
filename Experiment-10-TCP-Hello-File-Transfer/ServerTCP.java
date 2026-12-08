import java.io.*;
import java.net.*;

public class ServerTCP {

    public static void main(String[] args) {

        int port = 3333;

        try {
            ServerSocket server = new ServerSocket(port);

            System.out.println("Server started on port " + port);
            System.out.println("Waiting for client...");

            Socket socket = server.accept();

            DataInputStream din =
                new DataInputStream(socket.getInputStream());

            DataOutputStream dout =
                new DataOutputStream(socket.getOutputStream());

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in));

            System.out.println("Client connected: "
                + socket.getInetAddress());

            while (true) {

                String message = din.readUTF();

                System.out.println("Client says: " + message);

                if (message.equalsIgnoreCase("stop")) {
                    dout.writeUTF("Goodbye!");
                    dout.flush();
                    break;
                }

                System.out.print("Enter reply: ");
                String reply = keyboard.readLine();

                dout.writeUTF(reply);
                dout.flush();

                if (reply.equalsIgnoreCase("stop")) {
                    break;
                }
            }

            System.out.println("Connection closed.");

            din.close();
            dout.close();
            socket.close();
            server.close();

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
