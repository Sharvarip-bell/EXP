
import java.io.*;
import java.net.*;
import java.util.*;

public class UDPVideoClient {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 4004;

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter video file name: ");
        String fileName = sc.nextLine();

        String name = fileName.toLowerCase();

        if (!(name.endsWith(".mp4") || name.endsWith(".avi") ||
              name.endsWith(".mkv"))) {
            throw new Exception(
                "ERROR: Only .mp4, .avi and .mkv files are allowed.");
        }

        File file = new File(fileName);

        if (!file.exists()) {
            throw new FileNotFoundException("File not found.");
        }

        // Send file name
        byte[] nameData = fileName.getBytes();
        socket.send(new DatagramPacket(nameData, nameData.length, address, port));

        // Send video data
        FileInputStream fin = new FileInputStream(file);
        byte[] buffer = new byte[60000];
        int bytesRead;

        while ((bytesRead = fin.read(buffer)) != -1) {
            socket.send(new DatagramPacket(buffer, bytesRead, address, port));
        }

        fin.close();

        // Send EOF
        byte[] eof = "EOF".getBytes();
        socket.send(new DatagramPacket(eof, eof.length, address, port));

        System.out.println("Video file sent successfully.");

        socket.close();
        sc.close();
    }
}
