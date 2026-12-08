
import java.io.*;
import java.net.*;

public class CalculatorServer {

    public static void main(String[] args) {

        try {
            ServerSocket server = new ServerSocket(5000);

            System.out.println("Server started on port 5000");
            System.out.println("Waiting for client...");

            Socket socket = server.accept();

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

            System.out.println("Client connected.");

            String request;

            while ((request = in.readLine()) != null) {

                if (request.equalsIgnoreCase("QUIT")) {
                    break;
                }

                String result;

                try {
                    String[] p = request.trim().split("\\s+");

                    String type = p[0].toUpperCase();
                    String op = p[1].toUpperCase();

                    double a = Double.parseDouble(p[2]);
                    double r;

                    if (type.equals("A") && p.length == 4) {

                        double b = Double.parseDouble(p[3]);

                        switch (op) {
                            case "ADD": r = a + b; break;
                            case "SUB": r = a - b; break;
                            case "MUL": r = a * b; break;

                            case "DIV":
                                if (b == 0)
                                    throw new ArithmeticException(
                                        "Division by zero");
                                r = a / b;
                                break;

                            default:
                                throw new IllegalArgumentException(
                                    "Invalid operator");
                        }

                    } else if (type.equals("T") && p.length == 3) {

                        double rad = Math.toRadians(a);

                        switch (op) {
                            case "SIN": r = Math.sin(rad); break;
                            case "COS": r = Math.cos(rad); break;

                            case "TAN":
                                if (Math.abs(Math.cos(rad)) < 1e-10)
                                    throw new ArithmeticException(
                                        "Tangent undefined");
                                r = Math.tan(rad);
                                break;

                            default:
                                throw new IllegalArgumentException(
                                    "Invalid operator");
                        }

                    } else {
                        throw new IllegalArgumentException(
                            "Invalid request");
                    }

                    result = String.format(
                        java.util.Locale.US,
                        "Result: %.6f", r);

                } catch (Exception e) {
                    result = "Error: " + e.getMessage();
                }

                System.out.println("Received: " + request);
                out.println(result);
            }

            System.out.println("Client disconnected.");

            in.close();
            out.close();
            socket.close();
            server.close();

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
