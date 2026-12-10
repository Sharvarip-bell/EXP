
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ArithmeticClient {
    public static void main(String[] args) {
        try {
            Socket s = new Socket("127.0.0.1", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            System.out.println("ARITHMETIC CALCULATOR");
            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();

            String op;

            switch (ch) {
                case 1: op = "ADD"; break;
                case 2: op = "SUB"; break;
                case 3: op = "MUL"; break;
                case 4: op = "DIV"; break;
                default:
                    System.out.println("Invalid choice");
                    s.close();
                    return;
            }

            System.out.print("Enter first number: ");
            double a = sc.nextDouble();

            System.out.print("Enter second number: ");
            double b = sc.nextDouble();

            out.println(op + " " + a + " " + b);

            String response = in.readLine();
            System.out.println(response);

            s.close();

        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
