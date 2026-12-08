
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientFile {

    public static void main(String args[]) throws Exception {

        String serverIP = args.length > 0
            ? args[0] : "127.0.0.1";

        Socket s = new Socket(serverIP, 3333);

        DataInputStream din =
            new DataInputStream(s.getInputStream());

        DataOutputStream dout =
            new DataOutputStream(s.getOutputStream());

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter file name: ");
        String fileName = sc.nextLine();

        dout.writeUTF(fileName);
        dout.flush();

        String response = din.readUTF();

        System.out.println("Server says: " + response);

        if (response.equals("File Found")) {

            long remaining = din.readLong();

            String outputName =
                "received_" + new File(fileName).getName();

            FileOutputStream fout =
                new FileOutputStream(outputName);

            byte buffer[] = new byte[4096];

            while (remaining > 0) {

                int bytesToRead =
                    (int) Math.min(buffer.length, remaining);

                int bytesRead =
                    din.read(buffer, 0, bytesToRead);

                if (bytesRead == -1) {
                    throw new EOFException("Transfer incomplete.");
                }

                fout.write(buffer, 0, bytesRead);
                remaining -= bytesRead;
            }

            fout.close();

            System.out.println("File received successfully.");
            System.out.println("Saved as: " + outputName);
        }

        din.close();
        dout.close();
        s.close();
        sc.close();
    }
}
