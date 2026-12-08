
import java.io.*;
import java.net.*;

public class UDPVideoServer {

    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket(4004);
        byte buffer[] = new byte[65535];

        System.out.println("UDP Video Server started...");
        System.out.println("Waiting for video file...");

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String fileName = new String(
            packet.getData(), 0, packet.getLength());

        System.out.println("File received: " + fileName);

        String name = fileName.toLowerCase();

        if (!(name.endsWith(".mp4") || name.endsWith(".avi") ||
              name.endsWith(".mkv"))) {
            throw new Exception(
                "ERROR: Only .mp4, .avi and .mkv files are allowed.");
        }

        FileOutputStream fout =
            new FileOutputStream("received_" + new File(fileName).getName());

        while (true) {

            packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            String check = new String(
                packet.getData(), 0, packet.getLength());

            if (check.equals("EOF")) {
                break;
            }

            fout.write(packet.getData(), packet.getOffset(),
                       packet.getLength());
        }

        fout.close();

        System.out.println("Video file received successfully.");

        socket.close();
    }
}
