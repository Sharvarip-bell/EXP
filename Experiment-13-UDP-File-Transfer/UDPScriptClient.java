
import java.io.*;
import java.net.*;
import java.util.*;

public class UDPScriptClient {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 4002;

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

        // Send file name
        byte[] nameData = fileName.getBytes();
        socket.send(new DatagramPacket(nameData, nameData.length, address, port));

        // Send file contents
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

        System.out.println("Script sent successfully.");

        socket.close();
        sc.close();
    }
}
