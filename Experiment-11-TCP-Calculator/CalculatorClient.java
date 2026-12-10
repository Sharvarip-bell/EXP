
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {
    public static void main(String[] args) {

        try (Socket socket = new Socket("127.0.0.1", 5000);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(
                 socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Connected to Calculator Server");

            while (true) {

                System.out.println("\n===== CALCULATOR =====");
                System.out.println("1. Arithmetic Calculator");
                System.out.println("2. Trigonometric Calculator");
                System.out.println("3. Exit");

                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                String request;

                if (choice == 1) {

                    System.out.println("\n1. Addition");
                    System.out.println("2. Subtraction");
                    System.out.println("3. Multiplication");
                    System.out.println("4. Division");

                    System.out.print("Select operation: ");
                    int op = sc.nextInt();

                    System.out.print("Enter first number: ");
                    double a = sc.nextDouble();

                    System.out.print("Enter second number: ");
                    double b = sc.nextDouble();

                    String operation = "";

                    switch (op) {
                        case 1: operation = "ADD"; break;
                        case 2: operation = "SUB"; break;
                        case 3: operation = "MUL"; break;
                        case 4: operation = "DIV"; break;
                        default:
                            System.out.println("Invalid operation!");
                            continue;
                    }

                    request = "A " + operation + " " + a + " " + b;

                } else if (choice == 2) {

                    System.out.println("\n1. SIN");
                    System.out.println("2. COS");
                    System.out.println("3. TAN");

                    System.out.print("Select operation: ");
                    int op = sc.nextInt();

                    System.out.print("Enter angle in degrees: ");
                    double angle = sc.nextDouble();

                    String operation = "";

                    switch (op) {
                        case 1: operation = "SIN"; break;
                        case 2: operation = "COS"; break;
                        case 3: operation = "TAN"; break;
                        default:
                            System.out.println("Invalid operation!");
                            continue;
                    }

                    request = "T " + operation + " " + angle;

                } else if (choice == 3) {
                    out.println("QUIT");
                    System.out.println("Calculator closed.");
                    break;
                } else {
                    System.out.println("Invalid choice!");
                    continue;
                }

                out.println(request);

                String result = in.readLine();
                System.out.println("\n" + result);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
