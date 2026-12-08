import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GBNClient {

    public static void main(String[] args) {

        int port = 3333;
        int timeout = 3000;
        int maxTimeouts = 30;

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("==============================================");
            System.out.println("      GO-BACK-N SLIDING WINDOW SENDER");
            System.out.println("==============================================");

            System.out.print("Enter number of sequence bits: ");
            int m = sc.nextInt();

            if (m < 1 || m > 10) {
                System.out.println("Enter sequence bits between 1 and 10.");
                return;
            }

            int sequenceSpace = 1 << m;
            int windowSize = sequenceSpace - 1;
            int totalFrames = sequenceSpace;

            String[] frames = new String[totalFrames];

            for (int i = 0; i < totalFrames; i++) {
                frames[i] = "DATA_PACKET_" + i;
            }

            System.out.println("\nSequence space: " + sequenceSpace);
            System.out.println("Sequence numbers: 0 to " + (sequenceSpace - 1));
            System.out.println("Window size: " + windowSize);
            System.out.println("Automatically generated frames: " + totalFrames);

            Socket socket = new Socket("localhost", port);

            DataInputStream in =
                new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

            socket.setSoTimeout(timeout);

            out.writeUTF("CONFIG:" + m + ":" + totalFrames);
            out.flush();

            int base = 0;
            int nextSeqNum = 0;
            int timeoutCount = 0;
            int retransmissions = 0;

            while (base < totalFrames) {

                // Send frames within the window
                while (nextSeqNum < base + windowSize &&
                       nextSeqNum < totalFrames) {

                    int seq = nextSeqNum % sequenceSpace;

                    System.out.println("\nSending frame " + nextSeqNum
                        + " | Sequence number: " + seq
                        + " | Data: " + frames[nextSeqNum]);

                    out.writeUTF(seq + ":" + nextSeqNum
                                 + ":" + frames[nextSeqNum]);
                    out.flush();

                    nextSeqNum++;
                }

                boolean timedOut = false;

                // Receive acknowledgements
                while (base < nextSeqNum) {

                    try {
                        String message = in.readUTF();

                        if (!message.startsWith("ACK:")) {
                            continue;
                        }

                        int ack = Integer.parseInt(message.substring(4));

                        System.out.println("\nACK received: " + ack);

                        if (ack > base && ack <= nextSeqNum) {

                            System.out.println("Frames " + base
                                + " to " + (ack - 1) + " acknowledged.");

                            base = ack;
                            timeoutCount = 0;

                        } else {
                            System.out.println("Duplicate or stale ACK ignored.");
                        }

                    } catch (SocketTimeoutException e) {

                        timeoutCount++;
                        timedOut = true;

                        System.out.println("\n*** TIMEOUT OCCURRED ***");
                        System.out.println("Oldest unacknowledged frame: " + base);

                        System.out.println("Retransmitting frames " + base
                            + " to " + (nextSeqNum - 1));

                        if (timeoutCount >= maxTimeouts) {
                            System.out.println("Too many timeouts. "
                                               + "Transmission stopped.");

                            out.writeUTF("STOP");
                            out.flush();
                            return;
                        }

                        // Go-Back-N: resend all outstanding frames
                        retransmissions += nextSeqNum - base;
                        nextSeqNum = base;

                        break;
                    }
                }

                if (timedOut) {
                    continue;
                }
            }

            System.out.println("\n==============================================");
            System.out.println("TRANSMISSION COMPLETED SUCCESSFULLY");
            System.out.println("Total frames acknowledged: " + totalFrames);
            System.out.println("Retransmitted frames: " + retransmissions);
            System.out.println("==============================================");

            out.writeUTF("STOP");
            out.flush();

            in.close();
            out.close();
            socket.close();

        } catch (Exception e) {
            System.out.println("Sender error: " + e.getMessage());
            System.out.println("Make sure GBNServer is running first.");
        }
    }
}
