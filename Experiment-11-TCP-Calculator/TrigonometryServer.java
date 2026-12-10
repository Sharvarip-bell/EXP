
import java.io.*;
import java.net.*;

public class TrigonometryServer {
    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(5000);

            System.out.println("Trigonometry Server Started...");
            System.out.println("Waiting for client...");

            Socket s = server.accept();
            System.out.println("Client Connected!");

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            String request = in.readLine();
            String[] data = request.split(" ");

            String op = data[0];
            double angle = Double.parseDouble(data[1]);

            double rad = Math.toRadians(angle);
            double result = 0;

            switch (op) {
                case "SIN":
                    result = Math.sin(rad);
                    break;

                case "COS":
                    result = Math.cos(rad);
                    break;

                case "TAN":
                    if (Math.abs(Math.cos(rad)) < 1e-10) {
                        out.println("Tangent is undefined");
                        s.close();
                        server.close();
                        return;
                    }
                    result = Math.tan(rad);
                    break;

                default:
                    out.println("Invalid Operation");
                    s.close();
                    server.close();
                    return;
            }

            out.println("Result: " + result);

            System.out.println("Request: " + request);

            s.close();
            server.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
