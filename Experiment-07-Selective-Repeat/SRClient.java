
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SRClient {

    static final int PORT = 3333;
    static final int TIMEOUT_MS = 2000;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter binary data: ");
            String data = sc.next().trim();

            if (!data.matches("[01]+")) {
                System.out.println(
                    "Error: Enter binary data using 0 and 1 only.");
                return;
            }

            System.out.print("Enter number of sequence bits: ");
            int m = sc.nextInt();

            if (m < 2 || m > 10) {
                System.out.println(
                    "Sequence bits must be between 2 and 10.");
                return;
            }

            int sequenceSpace = 1 << m;
            int windowSize = sequenceSpace / 2;
            int bitsPerFrame = windowSize;

            int totalFrames =
                (data.length() + bitsPerFrame - 1) / bitsPerFrame;

            String[] frames = new String[totalFrames];

            for (int i = 0; i < totalFrames; i++) {
                int start = i * bitsPerFrame;
                int end = Math.min(start + bitsPerFrame, data.length());

                frames[i] = data.substring(start, end);
            }

            System.out.println("\n--- Calculated Parameters ---");
            System.out.println("Total data bits: " + data.length());
            System.out.println("Sequence bits: " + m);

            System.out.println("Sequence number space = 2^" + m
                + " = " + sequenceSpace);

            System.out.println("Window size = 2^(m-1) = " + windowSize);

            System.out.println("Automatically selected bits per frame: "
                + bitsPerFrame);

            System.out.println(
                "Total frames = ceil(data length / bits per frame)");

            System.out.println("Total frames: " + totalFrames);

            System.out.println("\n--- Generated Frames ---");

            for (int i = 0; i < totalFrames; i++) {
                System.out.println("Frame " + i
                    + " | Sequence number: " + (i % sequenceSpace)
                    + " | Data: " + frames[i]);
            }

            Socket socket = new Socket("localhost", PORT);

            DataInputStream in =
                new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

            socket.setSoTimeout(200);

            out.writeUTF("CONFIG:" + m + ":" + bitsPerFrame
                + ":" + totalFrames);
            out.flush();

            boolean[] acked = new boolean[totalFrames];
            long[] sentAt = new long[totalFrames];

            int base = 0;
            int next = 0;

            System.out.println("\n--- Selective Repeat Transmission ---");

            while (base < totalFrames) {

                // Send frames inside the window
                while (next < totalFrames &&
                       next < base + windowSize) {

                    sendFrame(out, next, frames[next], sequenceSpace);

                    sentAt[next] = System.currentTimeMillis();
                    next++;
                }

                // Receive individual ACKs
                try {
                    String response = in.readUTF();

                    if (response.startsWith("ACK:")) {

                        String[] p = response.split(":");

                        if (p.length == 3) {

                            int seq = Integer.parseInt(p[1]);
                            int index = Integer.parseInt(p[2]);

                            if (index >= base && index < next &&
                                index < totalFrames &&
                                seq == index % sequenceSpace) {

                                if (!acked[index]) {
                                    acked[index] = true;

                                    System.out.println(
                                        "ACK received for frame " + index
                                        + " (Seq " + seq + ")");
                                }
                            }
                        }
                    }

                } catch (SocketTimeoutException e) {
                    // Check whether any frame needs retransmission
                }

                // Retransmit only frames without ACK
                long now = System.currentTimeMillis();

                for (int i = base; i < next; i++) {

                    if (!acked[i] &&
                        now - sentAt[i] >= TIMEOUT_MS) {

                        System.out.println(
                            "TIMEOUT: Retransmitting frame " + i);

                        sendFrame(out, i, frames[i], sequenceSpace);

                        sentAt[i] = System.currentTimeMillis();
                    }
                }

                // Move the window forward
                while (base < totalFrames && acked[base]) {
                    base++;
                }
            }

            out.writeUTF("DONE");
            out.flush();

            System.out.println("\nAll " + totalFrames
                + " frames acknowledged successfully.");

            in.close();
            out.close();
            socket.close();

        } catch (ConnectException e) {
            System.out.println(
                "Connection refused. Start SRServer first.");
        } catch (Exception e) {
            System.out.println("Sender error: " + e.getMessage());
        }
    }

    static void sendFrame(DataOutputStream out, int index,
                          String bits, int sequenceSpace)
                          throws IOException {

        int seq = index % sequenceSpace;

        out.writeUTF("DATA:" + seq + ":" + index + ":" + bits);
        out.flush();

        System.out.println("Sent frame " + index
            + " | Seq: " + seq + " | Data: " + bits);
    }
}
