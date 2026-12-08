
import java.io.*;
import java.net.*;

public class AudioVideoServer {
    public static void main(String[] args) throws Exception {

        int port = 3333;

        ServerSocket serverSocket = new ServerSocket(port);

        System.out.println("Server started on port " + port);
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected: " +
            socket.getInetAddress().getHostAddress());

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(socket.getInputStream()));

        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(socket.getOutputStream()));

        // Receive file name and size
        String fileName = in.readUTF();
        long fileSize = in.readLong();

        File outputFile = new File("received_" + fileName);

        FileOutputStream fileOut = new FileOutputStream(outputFile);

        byte[] buffer = new byte[4096];
        long remaining = fileSize;

        // Receive file data
        while (remaining > 0) {

            int bytesRead = in.read(buffer, 0,
                (int) Math.min(buffer.length, remaining));

            if (bytesRead == -1) {
                throw new EOFException("File transfer interrupted.");
            }

            fileOut.write(buffer, 0, bytesRead);
            remaining -= bytesRead;
        }

        fileOut.close();

        out.writeUTF("File received successfully");
        out.flush();

        System.out.println("File received: " + outputFile.getName());
        System.out.println("File size: " + fileSize + " bytes");

        in.close();
        out.close();
        socket.close();
        serverSocket.close();

        System.out.println("Server closed.");
    }
}
