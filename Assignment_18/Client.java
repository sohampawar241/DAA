import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;

    private static final Object responseLock = new Object();

    private static int lastResponseSequence = 0;
    private static String lastResponseType = "";

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter client name: ");
        String name = scanner.nextLine();

        Socket socket = new Socket(HOST, PORT);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        out.println("HELLO|" + name);

        // Receiving thread works independently of keyboard input
        Thread receiver = new Thread(() -> {
            try {
                String line;

                while ((line = in.readLine()) != null) {

                    if (line.startsWith("ACK|") ||
                            line.startsWith("BUSY|")) {

                        String[] parts = line.split("\\|", 2);
                        String type = parts[0];
                        int sequence = Integer.parseInt(parts[1]);

                        synchronized (responseLock) {
                            lastResponseType = type;
                            lastResponseSequence = sequence;
                            responseLock.notifyAll();
                        }

                    } else if (line.startsWith("MSG|")) {
                        String[] parts = line.split("\\|", 3);

                        if (parts.length == 3) {
                            System.out.println(
                                    "\n[" + parts[1] + "]: " +
                                    parts[2]);
                        }

                    } else if (line.startsWith("WELCOME|")) {
                        System.out.println(
                                "Connected as " + name);
                    }
                }

            } catch (IOException e) {
                System.out.println("Server connection closed.");
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        int sequence = 0;

        System.out.println(
                "Send a message. Type exit to quit.");

        while (true) {
            System.out.print("You: ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            sequence++;

            synchronized (responseLock) {
                // Reset response state for this message
                lastResponseSequence = 0;
                lastResponseType = "";
            }

            out.println("MSG|" + sequence + "|" + message);

            System.out.println(
                    "Waiting for server response...");

            synchronized (responseLock) {
                while (lastResponseSequence != sequence) {
                    responseLock.wait();
                }

                if (lastResponseType.equals("ACK")) {
                    System.out.println(
                            "ACK received for message " + sequence +
                            ". You may send the next message.");
                } else {
                    System.out.println(
                            "MESSAGE REJECTED: Server is busy " +
                            "waiting for another message's ACK.");
                    System.out.println(
                            "Please try sending again.");
                }
            }
        }

        socket.close();
        scanner.close();
    }
}
