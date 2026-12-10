import java.io.*;
import java.net.*;

public class ClientTCP {

    public static void main(String[] args) {
        final String SERVER_IP = "localhost";
        final int PORT = 3333;

        try {
            System.out.println("=================================================");
            System.out.println("      TRIGONOMETRIC CALCULATOR CLIENT (TCP)");
            System.out.println("=================================================");
            System.out.println("Connecting to server at " + SERVER_IP + ":" + PORT + "...");

            Socket s = new Socket(SERVER_IP, PORT);
            System.out.println("Connected to server successfully!\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Usage examples:");
            System.out.println("  - Degrees: 'sin 30', 'cos 45', 'tan 60', 'cot 45', 'sec 60', 'cosec 30'");
            System.out.println("  - Radians: 'sin 1.57 rad', 'cos 3.14 rad'");
            System.out.println("Type 'stop' to exit.\n");

            String str = "", str2 = "";
            while (!str.equalsIgnoreCase("stop")) {
                System.out.print("Enter Trig Request (e.g. 'sin 30'): ");
                str = br.readLine();

                if (str == null || str.trim().isEmpty()) {
                    continue;
                }

                dout.writeUTF(str.trim());
                dout.flush();

                if (str.trim().equalsIgnoreCase("stop")) {
                    System.out.println("\nExiting trigonometric calculator client...");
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
