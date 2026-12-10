import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 5000;
    private static final int ACK_DELAY_MS = 10000; // 10 seconds

    private static final List<ClientHandler> clients =
            Collections.synchronizedList(new ArrayList<>());

    // Shared state for ALL clients
    private static final Object globalLock = new Object();
    private static boolean messagePending = false;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);

        System.out.println("TCP Chat Server started on port " + PORT);
        System.out.println("Waiting for clients...");

        while (true) {
            Socket socket = serverSocket.accept();

            System.out.println("New client connected.");

            // One handler thread per client
            new Thread(new ClientHandler(socket)).start();
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name = "Unknown";

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                out = new PrintWriter(
                        socket.getOutputStream(), true);

                String hello = in.readLine();

                if (hello == null || !hello.startsWith("HELLO|")) {
                    return;
                }

                name = hello.substring(6);

                synchronized (clients) {
                    clients.add(this);
                }

                out.println("WELCOME|" + name);
                System.out.println(name + " joined the chat.");

                String line;

                while ((line = in.readLine()) != null) {
                    String[] parts = line.split("\\|", 3);

                    if (parts.length != 3 ||
                            !parts[0].equals("MSG")) {
                        continue;
                    }

                    int sequence = Integer.parseInt(parts[1]);
                    String message = parts[2];

                    // Atomically check and reserve the global chat
                    synchronized (globalLock) {
                        if (messagePending) {
                            out.println("BUSY|" + sequence);
                            System.out.println(
                                    "Rejected message from " + name +
                                    ": another message awaits ACK.");
                            continue;
                        }

                        messagePending = true;
                    }

                    // This client owns the current pending message
                    try {
                        System.out.println(
                                name + " sent: " + message);

                        broadcast(
                                "MSG|" + name + "|" + message,
                                this);

                        System.out.println(
                                "Global chat locked for 10 seconds.");

                        Thread.sleep(ACK_DELAY_MS);

                        // Application-level ACK to the sender
                        out.println("ACK|" + sequence);

                        System.out.println(
                                "ACK sent to " + name +
                                " for message " + sequence);

                    } finally {
                        // Always release the global lock
                        synchronized (globalLock) {
                            messagePending = false;
                        }

                        System.out.println(
                                "Global chat unlocked.");
                    }
                }

            } catch (IOException e) {
                System.out.println(name + " disconnected.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                synchronized (clients) {
                    clients.remove(this);
                }

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        void sendMessage(String message) {
            out.println(message);
        }
    }
}

