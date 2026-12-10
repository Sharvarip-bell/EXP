
import java.io.*;
import java.net.*;

public class ArithmeticServer {
    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(5000);

            System.out.println("Arithmetic Server Started...");
            System.out.println("Waiting for client...");

            Socket s = server.accept();
            System.out.println("Client Connected!");

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            String request = in.readLine();
            System.out.println("Received: " + request);

            String[] data = request.split("\\s+");

            String op = data[0];
            double a = Double.parseDouble(data[1]);
            double b = Double.parseDouble(data[2]);

            double result = 0;
            String response;

            switch (op) {
                case "ADD":
                    result = a + b;
                    response = "Result: " + result;
                    break;

                case "SUB":
                    result = a - b;
                    response = "Result: " + result;
                    break;

                case "MUL":
                    result = a * b;
                    response = "Result: " + result;
                    break;

                case "DIV":
                    if (b == 0) {
                        response = "Error: Division by zero";
                    } else {
                        result = a / b;
                        response = "Result: " + result;
                    }
                    break;

                default:
                    response = "Invalid Operation";
            }

            out.println(response);
            System.out.println(response);

            s.close();
            server.close();

        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
