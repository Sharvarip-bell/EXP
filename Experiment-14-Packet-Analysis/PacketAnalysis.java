
import java.util.*;

public class PacketAnalysis {

    static int num(byte[] b, int i) {
        return ((b[i] & 255) << 8) | (b[i+1] & 255);
    }

    static int getInt(byte[] b, int i) {
        return (b[i]&255)<<24 | (b[i+1]&255)<<16 |
               (b[i+2]&255)<<8 | (b[i+3]&255);
    }

    static String mac(byte[] b, int i) {
        return String.format("%02X:%02X:%02X:%02X:%02X:%02X",
            b[i]&255, b[i+1]&255, b[i+2]&255,
            b[i+3]&255, b[i+4]&255, b[i+5]&255);
    }

    static String ip(byte[] b, int i) {
        return (b[i]&255)+"."+(b[i+1]&255)+"."+
               (b[i+2]&255)+"."+(b[i+3]&255);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("Packet Format Analysis");
        System.out.println("Paste Wireshark hex bytes.");
        System.out.println("Press Enter on an empty line to analyze.");

        StringBuilder input = new StringBuilder();

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (line.trim().isEmpty()) break;
            input.append(line.replaceAll("\\s+", ""));
        }

        try {
            String hex = input.toString();

            if (!hex.matches("(?i)[0-9a-f]+") || hex.length()%2 != 0)
                throw new Exception();

            byte[] b = new byte[hex.length()/2];

            for (int i = 0; i < b.length; i++)
                b[i] = (byte) Integer.parseInt(
                    hex.substring(i*2, i*2+2), 16);

            System.out.println("\nPacket length: " + b.length + " bytes");

            int start;

            if (b.length >= 34 && num(b,12) == 0x0800) {

                System.out.println("\n--- Ethernet Header ---");
                System.out.println("Destination MAC: " + mac(b,0));
                System.out.println("Source MAC: " + mac(b,6));
                System.out.println("EtherType: IPv4 (0x0800)");
                start = 14;

            } else if (b.length >= 24 && (b[4]&240) == 64) {

                System.out.println("\n--- Loopback Header ---");
                System.out.println("Loopback framing detected.");
                System.out.println("Ethernet MAC addresses are not present.");
                start = 4;

            } else {
                System.out.println("Unsupported or incomplete packet format.");
                return;
            }

            int version = (b[start] >> 4) & 15;
            int hlen = (b[start] & 15) * 4;

            if (version != 4 || hlen < 20 || b.length < start+hlen)
                throw new Exception();

            int total = num(b,start+2);
            int protocol = b[start+9] & 255;

            System.out.println("\n--- IPv4 Header ---");
            System.out.println("IP Version: " + version);
            System.out.println("Header Length: " + hlen + " bytes");
            System.out.println("Total Length: " + total + " bytes");
            System.out.println("TTL: " + (b[start+8]&255));
            System.out.println("Source IP: " + ip(b,start+12));
            System.out.println("Destination IP: " + ip(b,start+16));

            String name = protocol == 6 ? "TCP (6)" :
                          protocol == 17 ? "UDP (17)" :
                          protocol == 1 ? "ICMP (1)" :
                          "Other (" + protocol + ")";

            System.out.println("Protocol: " + name);

            if (total < hlen || b.length < start+total)
                throw new Exception();

            int t = start + hlen;
            int remaining = total - hlen;

            if ((num(b,start+6) & 8191) != 0) {
                System.out.println("Non-initial IP fragment; transport skipped.");
            }
            else if (protocol == 6 && remaining >= 20) {

                System.out.println("\n--- TCP Header ---");
                System.out.println("Source Port: " + num(b,t));
                System.out.println("Destination Port: " + num(b,t+2));
                System.out.println("Sequence Number: " +
                    Integer.toUnsignedLong(getInt(b,t+4)));
                System.out.println("Acknowledgment Number: " +
                    Integer.toUnsignedLong(getInt(b,t+8)));
                System.out.println("TCP Header Length: " +
                    (((b[t+12]&255)>>4)*4) + " bytes");
                System.out.printf("TCP Flags: 0x%02X%n",b[t+13]&255);

            }
            else if (protocol == 17 && remaining >= 8) {

                System.out.println("\n--- UDP Header ---");
                System.out.println("Source Port: " + num(b,t));
                System.out.println("Destination Port: " + num(b,t+2));
                System.out.println("UDP Length: " + num(b,t+4));
                System.out.printf("UDP Checksum: 0x%04X%n",num(b,t+6));

            }
            else {
                System.out.println("Transport header incomplete or unsupported.");
            }

        } catch (Exception e) {
            System.out.println("Invalid input or incomplete packet.");
        }

        sc.close();
    }
}
