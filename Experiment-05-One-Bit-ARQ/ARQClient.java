import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ARQClient {
    public static void main(String args[]) throws Exception {

        Socket s = new Socket("localhost", 3333);
        s.setSoTimeout(3000);

        DataInputStream din =
            new DataInputStream(s.getInputStream());

        DataOutputStream dout =
            new DataOutputStream(s.getOutputStream());

        Scanner sc = new Scanner(System.in);

        int seqNum = 0;

        System.out.println("One-to-One Stop-and-Wait ARQ");
        System.out.println("ACK Timeout = 3 seconds\n");

        while (true) {

            System.out.print("Enter message to send (or 'stop'): ");
            String msg = sc.nextLine();

            if (msg.equalsIgnoreCase("stop")) {
                dout.writeUTF("stop");
                dout.flush();
                break;
            }

            boolean ackReceived = false;

            while (!ackReceived) {

                System.out.println("\nPress ENTER to send frame " + seqNum);
                sc.nextLine();

                String frame = seqNum + ":" + msg;

                System.out.println("Sender: Sending " + frame);

                dout.writeUTF(frame);
                dout.flush();

                try {
                    System.out.println("Sender: Waiting for ACK...");

                    String ack = din.readUTF();

                    System.out.println("Sender: Received " + ack);

                    int ackNum = Integer.parseInt(ack.split(":")[1]);

                    if (ackNum == seqNum) {
                        System.out.println("Sender: ACK " + ackNum
                                + " received successfully.");

                        ackReceived = true;
                        seqNum = (seqNum + 1) % 2;

                    } else {
                        System.out.println("Sender: Wrong ACK received.");
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("\n[TIMEOUT] No ACK received within 3 seconds.");
                    System.out.print("Press ENTER to retransmit the frame...");
                    sc.nextLine();
                }
            }

            System.out.println("\nFrame successfully transmitted.\n");
        }

        dout.close();
        din.close();
        s.close();
        sc.close();
    }
}
