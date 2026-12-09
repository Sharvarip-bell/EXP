
import java.net.*;

public class UDPClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket client = new DatagramSocket();

        String msg = "Hello UDP Server";
        byte[] data = msg.getBytes();

        InetAddress ip = InetAddress.getByName("localhost");

        DatagramPacket packet = new DatagramPacket(
            data, data.length, ip, 5001);

        client.send(packet);
        System.out.println("Message sent!");

        client.close();
    }
}
