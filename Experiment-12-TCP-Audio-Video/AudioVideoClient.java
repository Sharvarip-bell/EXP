import java.io.*;
import java.net.*;
import java.util.Scanner;

public class AudioVideoClient {
    public static void main(String[] args) throws Exception {

        int port = 3333;
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter server IP address: ");
        String serverIP = sc.nextLine().trim();

        System.out.print("Enter full path of audio/video file: ");
        String filePath = sc.nextLine().trim();

        File file = new File(filePath);

        if (!file.isFile()) {
            System.out.println("File not found!");
            sc.close();
            return;
        }

        try (
            Socket socket = new Socket(serverIP, port);

            DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream()));

            DataInputStream in = new DataInputStream(
                new BufferedInputStream(socket.getInputStream()));

            FileInputStream fin = new FileInputStream(file)
        ) {

            // Send file name and size
            out.writeUTF(file.getName());
            out.writeLong(file.length());

            byte[] buffer = new byte[4096];
            int bytesRead;

            // Send file data
            while ((bytesRead = fin.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            out.flush();
            socket.shutdownOutput();

            String response = in.readUTF();

            System.out.println("Server response: " + response);
            System.out.println("File sent successfully!");
        }

        sc.close();
    }
}
