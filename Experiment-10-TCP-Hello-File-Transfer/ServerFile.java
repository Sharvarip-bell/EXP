
import java.io.*;
import java.net.*;

public class ServerFile {

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(3333);

        System.out.println("Waiting for client...");

        Socket s = ss.accept();

        System.out.println("Client connected.");

        DataInputStream din =
            new DataInputStream(s.getInputStream());

        DataOutputStream dout =
            new DataOutputStream(s.getOutputStream());

        String fileName = din.readUTF();

        File file = new File(fileName);

        if (file.isFile()) {

            dout.writeUTF("File Found");
            dout.writeLong(file.length());
            dout.flush();

            FileInputStream fin = new FileInputStream(file);

            byte buffer[] = new byte[4096];
            int bytesRead;

            while ((bytesRead = fin.read(buffer)) != -1) {
                dout.write(buffer, 0, bytesRead);
            }

            dout.flush();
            fin.close();

            System.out.println("File sent successfully.");

        } else {

            dout.writeUTF("File Not Found");
            dout.flush();

            System.out.println("File not found.");
        }

        din.close();
        dout.close();
        s.close();
        ss.close();
    }
}
