import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class Server {

    private static final int PORT = 5001;

    // Stores each client's address and name
    private static final Map<SocketAddress, String> clients =
            new LinkedHashMap<>();

    public static void main(String[] args) throws Exception {
        DatagramSocket serverSocket = new DatagramSocket(PORT);

        System.out.println("UDP Chat Server started on port " + PORT);
        System.out.println("Waiting for clients...");

        byte[] buffer = new byte[4096];

        while (true) {
            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            serverSocket.receive(packet);

            // Copy the received bytes before reusing the buffer
            byte[] data = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), packet.getOffset(),
                    data, 0, packet.getLength());

            SocketAddress sender = packet.getSocketAddress();

            String message = new String(
                    data, StandardCharsets.UTF_8);

            // Process each datagram in its own thread
            Thread handler = new Thread(() -> {
                synchronized (clients) {
                    processMessage(
                            serverSocket, sender, message);
                }
            });

            handler.start();
        }
    }

    private static void processMessage(
            DatagramSocket socket,
            SocketAddress sender,
            String message) {

        try {
            if (message.startsWith("HELLO|")) {
                String name = message.substring(6);
                clients.put(sender, name);

                send(socket, sender, "WELCOME|" + name);

                System.out.println(name + " joined the chat.");
                return;
            }

            if (message.startsWith("EXIT|")) {
                String name = clients.remove(sender);

                if (name != null) {
                    System.out.println(name + " left the chat.");
                }
                return;
            }

            if (message.startsWith("MSG|")) {
                String[] parts = message.split("\\|", 3);

                if (parts.length < 3 ||
                        !clients.containsKey(sender)) {
                    return;
                }

                String name = clients.get(sender);
                String text = parts[2];

                System.out.println(name + ": " + text);

                // Forward to all other clients
                for (Map.Entry<SocketAddress, String> entry
                        : clients.entrySet()) {

                    if (!entry.getKey().equals(sender)) {
                        send(socket, entry.getKey(),
                                "MSG|" + name + "|" + text);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Could not process datagram: " + e.getMessage());
        }
    }

    private static void send(
            DatagramSocket socket,
            SocketAddress destination,
            String message) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, destination);

        socket.send(packet);
    }
}
