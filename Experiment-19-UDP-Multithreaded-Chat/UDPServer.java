
import java.net.*;
import java.util.Scanner;

public class UDPServer {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5000);
        Scanner sc = new Scanner(System.in);

        InetAddress clientIP = InetAddress.getByName("127.0.0.1");
        int clientPort = 5001;

        System.out.println("UDP Server Started...");

        // Thread to receive messages
        Thread receive = new Thread(() -> {
            byte[] buffer = new byte[1024];

            while (!socket.isClosed()) {
                try {
                    DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String msg = new String(
                        packet.getData(), 0, packet.getLength());

                    System.out.println("\nClient: " + msg);
                    System.out.print("Server: ");

                } catch (Exception e) {
                    break;
                }
            }
        });

        receive.start();

        // Main thread to send messages
        while (true) {
            System.out.print("Server: ");
            String msg = sc.nextLine();

            byte[] data = msg.getBytes();

            DatagramPacket packet = new DatagramPacket(
                data, data.length, clientIP, clientPort);

            socket.send(packet);

            if (msg.equalsIgnoreCase("/quit")) {
                break;
            }
        }

        socket.close();
        sc.close();
    }
}
