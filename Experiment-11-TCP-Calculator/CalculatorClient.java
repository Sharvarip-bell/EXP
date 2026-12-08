
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            System.out.println("Connected to calculator server.");
            System.out.println("Arithmetic: A ADD 10 5");
            System.out.println("Trigonometric: T SIN 30");
            System.out.println("Type QUIT to exit.");

            while (true) {

                System.out.print("\nEnter request: ");
                String request = sc.nextLine();

                out.println(request);

                if (request.equalsIgnoreCase("QUIT")) {
                    break;
                }

                String result = in.readLine();

                System.out.println("Server response: " + result);
            }

            in.close();
            out.close();
            socket.close();
            sc.close();

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
