import java.io.*;
import java.net.*;

public class ClientTCP {

    public static void main(String[] args) {
        final String SERVER_IP = "127.0.0.1";
        final int PORT = 3333;

        try {
            System.out.println("=================================================");
            System.out.println("       ARITHMETIC CALCULATOR CLIENT (TCP)");
            System.out.println("=================================================");
            System.out.println("Connecting to server at " + SERVER_IP + ":" + PORT + "...");

            Socket s = new Socket(SERVER_IP, PORT);
            System.out.println("Connected to server successfully!\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Enter arithmetic expressions (e.g., '10 + 5', '20 / 4', '2 ^ 8').");
            System.out.println("Supported operators: +, -, *, /, %, ^");
            System.out.println("Type 'stop' to exit.\n");

            String str = "", str2 = "";
            while (!str.equalsIgnoreCase("stop")) {
                System.out.print("Enter Expression: ");
                str = br.readLine();

                if (str == null || str.trim().isEmpty()) {
                    continue;
                }

                dout.writeUTF(str.trim());
                dout.flush();

                if (str.trim().equalsIgnoreCase("stop")) {
                    System.out.println("\nExiting calculator client...");
                    break;
                }

                str2 = din.readUTF();
                System.out.println("Server Result: " + str2 + "\n");
            }

            dout.close();
            din.close();
            s.close();
            System.out.println("Connection closed.");

        } catch (ConnectException e) {
            System.out.println("Could not connect to server. Make sure ServerTCP is running on port " + PORT + ".");
        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
