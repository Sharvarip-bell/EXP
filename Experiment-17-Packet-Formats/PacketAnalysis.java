
import java.util.Scanner;

public class PacketAnalysis {

    static int getShort(byte[] b, int i) {
        return ((b[i] & 255) << 8) | (b[i + 1] & 255);
    }

    static String mac(byte[] b, int i) {
        return String.format("%02X:%02X:%02X:%02X:%02X:%02X",
                b[i] & 255, b[i+1] & 255, b[i+2] & 255,
                b[i+3] & 255, b[i+4] & 255, b[i+5] & 255);
    }

    static String ip(byte[] b, int i) {
        return (b[i] & 255) + "." + (b[i+1] & 255) + "." +
               (b[i+2] & 255) + "." + (b[i+3] & 255);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("Packet Format Analysis");
        System.out.println("Paste Wireshark hex bytes:");
        String hex = sc.nextLine().replaceAll("\\s+", "");

        try {
            if (hex.isEmpty() || !hex.matches("[0-9a-fA-F]+")
                    || hex.length() % 2 != 0) {
                throw new Exception("Invalid hexadecimal input");
            }

            byte[] b = new byte[hex.length() / 2];

            for (int i = 0; i < b.length; i++) {
                b[i] = (byte) Integer.parseInt(
                        hex.substring(i * 2, i * 2 + 2), 16);
            }

            if (b.length < 34 || getShort(b, 12) != 0x0800) {
                throw new Exception("Enter a complete Ethernet IPv4 packet");
            }

            System.out.println("\n--- Ethernet Header ---");
            System.out.println("Destination MAC: " + mac(b, 0));
            System.out.println("Source MAC: " + mac(b, 6));
            System.out.println("EtherType: IPv4");

            int start = 14;
            int version = (b[start] >> 4) & 15;
            int ipLength = (b[start] & 15) * 4;

            if (version != 4 || ipLength < 20 ||
                    b.length < start + ipLength) {
                throw new Exception("Invalid IPv4 header");
            }

            int total = getShort(b, start + 2);
            int ttl = b[start + 8] & 255;
            int protocol = b[start + 9] & 255;

            if (total < ipLength || b.length < start + total) {
                throw new Exception("Incomplete IP packet");
            }

            System.out.println("\n--- IPv4 Header ---");
            System.out.println("IP Version: " + version);
            System.out.println("Header Length: " + ipLength);
            System.out.println("Total Length: " + total);
            System.out.println("TTL: " + ttl);
            System.out.println("Source IP: " + ip(b, start + 12));
            System.out.println("Destination IP: " + ip(b, start + 16));

            int pos = start + ipLength;

            if (protocol == 6 && total - ipLength >= 20) {

                System.out.println("\n--- TCP Header ---");
                System.out.println("Source Port: " + getShort(b, pos));
                System.out.println("Destination Port: " + getShort(b, pos + 2));
                System.out.println("Sequence Number: " +
                        Integer.toUnsignedLong(
                                java.nio.ByteBuffer.wrap(b, pos + 4, 4).getInt()));
                System.out.println("Acknowledgment Number: " +
                        Integer.toUnsignedLong(
                                java.nio.ByteBuffer.wrap(b, pos + 8, 4).getInt()));
                System.out.println("TCP Header Length: " +
                        (((b[pos + 12] & 255) >> 4) * 4) + " bytes");
                System.out.println("TCP Flags: " +
                        (b[pos + 13] & 255));

            } else if (protocol == 17 && total - ipLength >= 8) {

                System.out.println("\n--- UDP Header ---");
                System.out.println("Source Port: " + getShort(b, pos));
                System.out.println("Destination Port: " + getShort(b, pos + 2));
                System.out.println("UDP Length: " + getShort(b, pos + 4));
                System.out.println("UDP Checksum: " +
                        getShort(b, pos + 6));

            } else {
                System.out.println("Transport header unsupported or incomplete.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        sc.close();
    }
}
