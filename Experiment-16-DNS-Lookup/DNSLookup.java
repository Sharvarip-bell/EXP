
import java.net.*;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("DNS Lookup Program");
        System.out.println("1. URL to IP Address");
        System.out.println("2. IP Address to Hostname");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        try {
            if (choice == 1) {
                System.out.print("Enter URL/Hostname: ");
                String host = sc.nextLine();

                InetAddress address = InetAddress.getByName(host);

                System.out.println("IP Address: " +
                        address.getHostAddress());

            } else if (choice == 2) {
                System.out.print("Enter IP Address: ");
                String ip = sc.nextLine();

                InetAddress address = InetAddress.getByName(ip);

                System.out.println("Hostname: " +
                        address.getCanonicalHostName());

            } else {
                System.out.println("Invalid choice!");
            }

        } catch (UnknownHostException e) {
            System.out.println("Unable to resolve the hostname or IP.");
        }

        sc.close();
    }
}
