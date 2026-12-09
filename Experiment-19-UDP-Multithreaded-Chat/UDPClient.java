
import java.net.*;
import java.util.Scanner;

public class UDPClient {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(5001);
        Scanner sc = new Scanner(System.in);

        InetAddress serverIP = InetAddress.getByName("127.0.0.1");
        int serverPort = 5000;

        System.out.println("UDP Client Started...");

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

                    System.out.println("\nServer: " + msg);
                    System.out.print("Client: ");

                } catch (Exception e) {
                    break;
                }
            }
        });

        receive.start();

        // Main thread to send messages
        while (true) {
            System.out.print("Client: ");
            String msg = sc.nextLine();

            byte[] data = msg.getBytes();

            DatagramPacket packet = new DatagramPacket(
                data, data.length, serverIP, serverPort);

            socket.send(packet);

            if (msg.equalsIgnoreCase("/quit")) {
                break;
            }
        }

        socket.close();
        sc.close();
    }
}
