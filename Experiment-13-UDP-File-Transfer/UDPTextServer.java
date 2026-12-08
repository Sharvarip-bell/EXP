
import java.io.*;
import java.net.*;

public class UDPTextServer {

    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket(4001);
        byte buffer[] = new byte[65535];

        System.out.println("UDP Text Server started...");
        System.out.println("Waiting for file...");

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String fileName = new String(
            packet.getData(), 0, packet.getLength());

        System.out.println("File received: " + fileName);

        if (!fileName.toLowerCase().endsWith(".txt")) {
            throw new Exception("ERROR: Only .txt files are allowed.");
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

        System.out.println("Text file received successfully.");

        socket.close();
    }
}
