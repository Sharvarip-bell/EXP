
import java.io.*;
import java.net.*;
import java.util.*;

public class UDPTextClient {

    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter text file name: ");
        String fileName = sc.nextLine();

        if (!fileName.toLowerCase().endsWith(".txt")) {
            throw new Exception("ERROR: Only .txt files are allowed.");
        }

        File file = new File(fileName);

        if (!file.exists()) {
            throw new FileNotFoundException("File not found.");
        }

        byte nameData[] = fileName.getBytes();

        DatagramPacket namePacket = new DatagramPacket(
            nameData, nameData.length, address, 4001);

        socket.send(namePacket);

        FileInputStream fin = new FileInputStream(file);
        byte buffer[] = new byte[60000];
        int bytesRead;

        while ((bytesRead = fin.read(buffer)) != -1) {

            DatagramPacket packet = new DatagramPacket(
                buffer, bytesRead, address, 4001);

            socket.send(packet);
        }

        fin.close();

        byte eof[] = "EOF".getBytes();

        DatagramPacket eofPacket = new DatagramPacket(
            eof, eof.length, address, 4001);

        socket.send(eofPacket);

        System.out.println("Text file sent successfully.");

        socket.close();
        sc.close();
    }
}
