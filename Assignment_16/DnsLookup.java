import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class DnsLookup {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=============================================");
        System.out.println("          DOMAIN NAME SYSTEM (DNS) UTILITY   ");
        System.out.println("=============================================");

        while (true) {
            System.out.println("\nSelect an option:");
            System.out.println("1. Forward Lookup (Domain Name -> IP Address)");
            System.out.println("2. Reverse Lookup (IP Address -> Domain Name)");
            System.out.println("3. Exit");
            System.out.print("Enter choice (1-3): ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("3") || choice.equalsIgnoreCase("exit")) {
                System.out.println("Exiting DNS Utility. Goodbye!");
                break;
            }

            switch (choice) {
                case "1":
                    System.out.print("Enter URL / Domain Name (e.g., google.com): ");
                    String domain = scanner.nextLine().trim();
                    resolveDomainToIp(domain);
                    break;

                case "2":
                    System.out.print("Enter IP Address (e.g., 8.8.8.8): ");
                    String ipStr = scanner.nextLine().trim();
                    resolveIpToDomain(ipStr);
                    break;

                default:
                    System.out.println("Invalid selection. Please enter 1, 2, or 3.");
                    break;
            }
            System.out.println("---------------------------------------------");
        }
        scanner.close();
    }

    // Task 1: Convert Domain / URL -> IP Address (Forward Lookup)
    private static void resolveDomainToIp(String domain) {
        try {
            System.out.println("Resolving...");
            // Fetches all associated IP addresses for the given domain name
            InetAddress[] addresses = InetAddress.getAllByName(domain);
           
            System.out.println("\n[Result] IP Addresses associated with '" + domain + "':");
            for (InetAddress addr : addresses) {
                System.out.println(" -> " + addr.getHostAddress());
            }
        } catch (UnknownHostException e) {
            System.out.println("\n[Error] Unable to resolve host domain: " + domain);
            System.out.println("Please check if the URL is correct or if you are connected to the Internet.");
        }
    }

    // Task 2: Convert IP Address -> Domain Name / Host (Reverse Lookup)
    private static void resolveIpToDomain(String ipStr) {
        try {
            System.out.println("Resolving...");
            // Converts the string format IP into a structural byte network address
            InetAddress addr = InetAddress.getByName(ipStr);
           
            // Reaches out to the DNS server to reverse resolve the domain map name
            String hostName = addr.getHostName();
           
            // If hostName matches the input IP string, it means no inverse map entry exists
            if (hostName.equals(ipStr)) {
                System.out.println("\n[Result] No registered domain name found for IP: " + ipStr);
            } else {
                System.out.println("\n[Result] Canonical Domain Name for IP '" + ipStr + "':");
                System.out.println(" -> " + hostName);
            }
        } catch (UnknownHostException e) {
            System.out.println("\n[Error] Invalid IP address format provided: " + ipStr);
        } catch (Exception e) {
            System.out.println("\n[Error] An error occurred during reverse mapping: " + e.getMessage());
        }
    }
}

