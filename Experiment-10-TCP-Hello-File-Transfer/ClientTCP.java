
import java.io.*;
import java.net.*;

public class ClientTCP {

    public static void main(String[] args) {

        String serverIP = args.length > 0
            ? args[0] : "127.0.0.1";

        int port = 3333;

        try {
            Socket socket = new Socket(serverIP, port);

            DataInputStream din =
                new DataInputStream(socket.getInputStream());

            DataOutputStream dout =
                new DataOutputStream(socket.getOutputStream());

            BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in));

            System.out.println("Connected to server: " + serverIP);

            while (true) {

                System.out.print("Enter message: ");
                String message = keyboard.readLine();

                if (message == null) {
                    break;
                }

                dout.writeUTF(message);
                dout.flush();

                String reply = din.readUTF();

                System.out.println("Server says: " + reply);

                if (message.equalsIgnoreCase("stop")
                    || reply.equalsIgnoreCase("stop")
                    || reply.equalsIgnoreCase("Goodbye!")) {
                    break;
                }
            }

            din.close();
            dout.close();
            socket.close();

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
