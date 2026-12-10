
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TrigonometryClient {
    public static void main(String[] args) {
        try {
            Socket s = new Socket("127.0.0.1", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            System.out.println("TRIGONOMETRY CALCULATOR");
            System.out.println("1. SIN");
            System.out.println("2. COS");
            System.out.println("3. TAN");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            String op = "";

            switch (choice) {
                case 1: op = "SIN"; break;
                case 2: op = "COS"; break;
                case 3: op = "TAN"; break;
                default:
                    System.out.println("Invalid choice");
                    s.close();
                    return;
            }

            System.out.print("Enter angle in degrees: ");
            double angle = sc.nextDouble();

            out.println("T " + op + " " + angle);

            System.out.println(in.readLine());

            out.println("QUIT");
            s.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
