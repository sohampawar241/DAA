import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5001;

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter client name: ");
        String name = scanner.nextLine();

        InetAddress serverAddress = InetAddress.getByName(HOST);

        // One UDP socket for sending and receiving
        DatagramSocket socket = new DatagramSocket();

        // Receiver thread
        Thread receiver = new Thread(() -> {
            byte[] buffer = new byte[4096];

            try {
                while (!socket.isClosed()) {
                    DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String message = new String(
                            packet.getData(),
                            packet.getOffset(),
                            packet.getLength(),
                            StandardCharsets.UTF_8);

                    if (message.startsWith("WELCOME|")) {
                        System.out.println(
                                "Connected to UDP chat as " + name);
                    } else if (message.startsWith("MSG|")) {
                        String[] parts = message.split("\\|", 3);

                        if (parts.length == 3) {
                            System.out.println(
                                    "\n[" + parts[1] + "]: " + parts[2]);
                            System.out.print("You: ");
                        }
                    }
                }
            } catch (Exception e) {
                if (!socket.isClosed()) {
                    System.out.println(
                            "Receiver stopped: " + e.getMessage());
                }
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        // Register this client with the server
        send(socket, serverAddress, "HELLO|" + name);

        System.out.println("Type messages. Enter exit to leave.");

        while (true) {
            System.out.print("You: ");
            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                send(socket, serverAddress, "EXIT|" + name);
                break;
            }

            // Send immediately; no application-level ACK wait
            send(socket, serverAddress, "MSG|" + name + "|" + message);
        }

        socket.close();
        scanner.close();
    }

    private static void send(
            DatagramSocket socket,
            InetAddress address,
            String message) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, address, PORT);

        socket.send(packet);
    }
}
