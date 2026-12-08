
import java.io.*;
import java.net.*;

public class UDPAudioServer {

    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket(4003);
        byte buffer[] = new byte[65535];

        System.out.println("UDP Audio Server started...");
        System.out.println("Waiting for audio file...");

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        String fileName = new String(
            packet.getData(), 0, packet.getLength());

        System.out.println("File received: " + fileName);

        String name = fileName.toLowerCase();

        if (!(name.endsWith(".mp3") || name.endsWith(".wav"))) {
            throw new Exception(
                "ERROR: Only .mp3 and .wav files are allowed.");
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

        System.out.println("Audio file received successfully.");

        socket.close();
    }
}
