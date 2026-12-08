
import java.io.*;
import java.net.*;
import java.util.*;

public class SRServer {

    static final int PORT = 3333;
    static final boolean SIMULATE_LOSS = true;

    public static void main(String[] args) {

        try {
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Receiver waiting on port " + PORT + "...");

            Socket socket = server.accept();

            DataInputStream in =
                new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

            String config = in.readUTF();
            String[] settings = config.split(":");

            int m = Integer.parseInt(settings[1]);
            int bitsPerFrame = Integer.parseInt(settings[2]);
            int totalFrames = Integer.parseInt(settings[3]);

            int sequenceSpace = 1 << m;
            int windowSize = sequenceSpace / 2;

            System.out.println("Sender connected.");
            System.out.println("Sequence bits: " + m);
            System.out.println("Sequence number space: " + sequenceSpace);
            System.out.println("Window size: " + windowSize);

            HashMap<Integer, String> buffer = new HashMap<>();
            HashSet<Integer> droppedOnce = new HashSet<>();

            int receiveBase = 0;

            while (true) {

                String message = in.readUTF();

                if (message.equals("DONE")) {
                    System.out.println("\nSender finished transmission.");
                    break;
                }

                String[] parts = message.split(":", 4);

                if (parts.length != 4) {
                    System.out.println("Invalid frame received.");
                    continue;
                }

                int seq = Integer.parseInt(parts[1]);
                int index = Integer.parseInt(parts[2]);
                String bits = parts[3];

                System.out.println("\nReceived frame " + index
                    + " | Seq: " + seq + " | Data: " + bits);

                if (SIMULATE_LOSS && index == 2
                    && !droppedOnce.contains(index)) {

                    droppedOnce.add(index);
                    System.out.println(
                        "Demonstration: first copy discarded; no ACK sent.");
                    continue;
                }

                if (index < receiveBase) {
                    System.out.println("Duplicate old frame. Sending ACK again.");
                    out.writeUTF("ACK:" + seq + ":" + index);
                    out.flush();
                    continue;
                }

                if (index >= receiveBase + windowSize) {
                    System.out.println(
                        "Frame outside receiving window; not accepted.");
                    continue;
                }

                if (!buffer.containsKey(index)) {
                    buffer.put(index, bits);
                    System.out.println("Frame buffered.");
                } else {
                    System.out.println("Duplicate frame received.");
                }

                // Send an individual ACK
                out.writeUTF("ACK:" + seq + ":" + index);
                out.flush();

                // Deliver frames in the correct order
                while (buffer.containsKey(receiveBase)) {

                    String data = buffer.remove(receiveBase);

                    System.out.println("Delivered frame " + receiveBase
                        + " | Data: " + data);

                    receiveBase++;
                }
            }

            in.close();
            out.close();
            socket.close();
            server.close();

        } catch (Exception e) {
            System.out.println("Receiver error: " + e.getMessage());
        }
    }
}
