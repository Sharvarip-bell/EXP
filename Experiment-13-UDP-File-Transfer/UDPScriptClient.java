
import java.io.*;
import java.net.*;
import java.util.*;

public class UDPScriptClient {

    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter script file name: ");
        String fileName = sc.nextLine();

        String name = fileName.toLowerCase();

        if (!(name.endsWith(".py") || name.endsWith(".js") ||
              name.endsWith(".java") || name.endsWith(".sh"))) {
            throw new Exception("ERROR: Invalid script format.");
        }

        File file = new File(fileName);

        if (!file.exists()) {
            throw new FileNotFoundException("File not found.");
        }

        byte nameData[] = fileName.getBytes();

        DatagramPacket namePacket = new DatagramPacket(
            nameData, nameData.length, address, 4002);

        socket.send(namePacket);

        FileInputStream fin = new FileInputStream(file);
        byte buffer[] = new byte[60000];
        int bytesRead;

        while ((bytesRead = fin.read(buffer)) != -1) {

            DatagramPacket packet = new DatagramPacket(
                buffer, bytesRead, address, 4002);

            socket.send(packet);
        }

        fin.close();

        byte eof[] = "EOF".getBytes();

        DatagramPacket eofPacket = new DatagramPacket(
            eof, eof.length, address, 4002);

        socket.send(eofPacket);

        System.out.println("Script sent successfully.");

        socket.close();
        sc.close();
    }
}
