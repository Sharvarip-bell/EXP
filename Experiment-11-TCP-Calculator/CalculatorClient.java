
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("127.0.0.1", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            while (true) {

                System.out.println("\n1. Arithmetic Calculator");
                System.out.println("2. Trigonometric Calculator");
                System.out.println("3. Exit");

                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                if (choice == 3) {
                    out.println("QUIT");
                    break;
                }

                String request;

                if (choice == 1) {

                    System.out.print("Enter operator (ADD/SUB/MUL/DIV): ");
                    String op = sc.next();

                    System.out.print("Enter first number: ");
                    double a = sc.nextDouble();

                    System.out.print("Enter second number: ");
                    double b = sc.nextDouble();

                    request = "A " + op + " " + a + " " + b;
                }

                else if (choice == 2) {

                    System.out.print("Enter operator (SIN/COS/TAN): ");
                    String op = sc.next();

                    System.out.print("Enter angle: ");
                    double a = sc.nextDouble();

                    request = "T " + op + " " + a;
                }

                else {
                    System.out.println("Invalid choice");
                    continue;
                }

                out.println(request);

                String result = in.readLine();

                System.out.println(result);
            }

            socket.close();
            sc.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
