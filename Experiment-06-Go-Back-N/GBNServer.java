
import java.io.*;
import java.net.*;
import java.util.Random;

public class GBNServer {

    public static void main(String[] args) {

        int port = 3333;

        try {
            ServerSocket server = new ServerSocket(port);

            System.out.println("==============================================");
            System.out.println("       GO-BACK-N SLIDING WINDOW RECEIVER");
            System.out.println("==============================================");
            System.out.println("GBN Receiver waiting on port " + port + "...");

            Socket socket = server.accept();

            System.out.println("Sender connected.");

            DataInputStream in =
                new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

            String config = in.readUTF();
            String[] settings = config.split(":");

            int m = Integer.parseInt(settings[1]);
            int totalFrames = Integer.parseInt(settings[2]);

            int sequenceSpace = 1 << m;
            int windowSize = sequenceSpace - 1;
            int expectedFrame = 0;

            Random random = new Random();

            System.out.println("Sequence bits: " + m);
            System.out.println("Sequence numbers: 0 to " + (sequenceSpace - 1));
            System.out.println("Window size: " + windowSize);
            System.out.println("Total frames: " + totalFrames);
            System.out.println("\nReceiver ready.");

            while (true) {

                String message = in.readUTF();

                if (message.equals("STOP")) {
                    System.out.println("\nSender finished transmission.");
                    break;
                }

                String[] parts = message.split(":", 3);

                int receivedSeq = Integer.parseInt(parts[0]);
                int frameIndex = Integer.parseInt(parts[1]);
                String data = parts[2];

                System.out.println("\n----------------------------------------------");
                System.out.println("Frame received: " + frameIndex);
                System.out.println("Sequence number: " + receivedSeq);
                System.out.println("Data: " + data);

                // Simulate frame loss
                if (random.nextInt(100) < 30) {
                    System.out.println("*** FRAME " + frameIndex + " LOST ***");
                    System.out.println("No ACK sent.");
                    continue;
                }

                int expectedSeq = expectedFrame % sequenceSpace;

                if (frameIndex == expectedFrame &&
                    receivedSeq == expectedSeq) {

                    System.out.println("Frame accepted in correct order.");

                    expectedFrame++;

                    // Send cumulative ACK
                    out.writeUTF("ACK:" + expectedFrame);
                    out.flush();

                    System.out.println("Cumulative ACK sent: " + expectedFrame);

                } else {

                    System.out.println("Frame discarded: out of order or duplicate.");

                    out.writeUTF("ACK:" + expectedFrame);
                    out.flush();

                    System.out.println("Duplicate cumulative ACK sent: "
                                       + expectedFrame);
                }
            }

            System.out.println("\nReceiver closing.");

            in.close();
            out.close();
            socket.close();
            server.close();

        } catch (Exception e) {
            System.out.println("Receiver error: " + e.getMessage());
        }
    }
}
