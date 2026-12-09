
import java.net.*;

public class UDPServer {
    public static void main(String[] args) throws Exception {
        DatagramSocket server = new DatagramSocket(5001);

        byte[] data = new byte[1024];
        DatagramPacket packet = new DatagramPacket(data, data.length);

        System.out.println("UDP Server waiting...");
        server.receive(packet);

        String msg = new String(
            packet.getData(), 0, packet.getLength());

        System.out.println("Received: " + msg);
        server.close();
    }
}
