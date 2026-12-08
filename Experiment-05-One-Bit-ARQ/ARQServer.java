
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ARQServer {
    public static void main(String args[]) throws Exception {

        ServerSocket ss = new ServerSocket(3333);

        System.out.println("Receiver waiting on port 3333...");

        Socket s = ss.accept();

        System.out.println("One-to-one connection established.\n");

        DataInputStream din =
            new DataInputStream(s.getInputStream());

        DataOutputStream dout =
            new DataOutputStream(s.getOutputStream());

        Scanner sc = new Scanner(System.in);

        int expectedSeq = 0;

        while (true) {

            String frame = din.readUTF();

            if (frame.equals("stop")) {
                System.out.println("Receiver: Communication ended.");
                break;
            }

            String[] parts = frame.split(":", 2);

            int receivedSeq = Integer.parseInt(parts[0]);
            String message = parts[1];

            System.out.println("\nReceiver: Frame received");
            System.out.println("Sequence Number: " + receivedSeq);
            System.out.println("Message: " + message);

            if (receivedSeq == expectedSeq) {

                System.out.println("Receiver: Correct frame received.");

                System.out.print("\nPress ENTER to send ACK "
                        + receivedSeq + " or type 'wait' to delay: ");

                String choice = sc.nextLine();

                if (choice.equalsIgnoreCase("wait")) {
                    System.out.println("Receiver: ACK not sent.");
                    continue;
                }

                System.out.println("Receiver: Sending ACK " + receivedSeq);

                dout.writeUTF("ACK:" + receivedSeq);
                dout.flush();

                expectedSeq = (expectedSeq + 1) % 2;

            } else {

                System.out.println("Receiver: Duplicate frame detected.");
                System.out.println("Receiver: Expected sequence = "
                        + expectedSeq);

                System.out.print("Press ENTER to resend ACK "
                        + receivedSeq + ": ");

                sc.nextLine();

                dout.writeUTF("ACK:" + receivedSeq);
                dout.flush();

                System.out.println("Receiver: ACK "
                        + receivedSeq + " resent.");
            }
        }

        din.close();
        dout.close();
        s.close();
        ss.close();
        sc.close();
    }
}
