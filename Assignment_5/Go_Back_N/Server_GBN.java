import java.io.*;
import java.net.*;
import java.util.Random;

public class Server_GBN {

    public static void main(String[] args) {

        final int PORT = 5000;

        try {
            ServerSocket serverSocket = new ServerSocket(PORT);

            System.out.println("=================================================");
            System.out.println("          GO-BACK-N (GBN) ARQ SERVER");
            System.out.println("=================================================");
            System.out.println("Server started... Listening on port: " + PORT);
            System.out.println("Waiting for client connection...\n");

            Socket socket = serverSocket.accept();
            System.out.println("Client connected: " + socket.getInetAddress() + "\n");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            Random random = new Random();

            int m = 0;
            int totalFrames = 0;
            int seqSpace = 0;
            int windowSize = 0;

            int expectedFrame = 1; // 1-based index of next expected frame
            int lastAckedFrame = 0;

            while (true) {
                String message = in.readLine();

                if (message == null || message.equals("END")) {
                    System.out.println("\n=================================================");
                    System.out.println("Transmission completed. All frames received!");
                    System.out.println("=================================================");
                    break;
                }

                // Handle initial configuration
                if (message.startsWith("GBN:CONFIG:")) {
                    String[] parts = message.split(":");
                    m = Integer.parseInt(parts[2]);
                    totalFrames = Integer.parseInt(parts[3]);

                    if (m <= 0) {
                        seqSpace = 1;
                        windowSize = 0;
                    } else {
                        seqSpace = 1 << m;
                        windowSize = seqSpace - 1;
                    }

                    System.out.println("----------------- CONFIGURATION -----------------");
                    System.out.println("Sequence Bits (m)     : " + m);
                    System.out.println("Sequence Number Space : " + (seqSpace <= 1 ? "0" : ("0 to " + (seqSpace - 1))));
                    System.out.println("Sender Window Size (N): " + windowSize + " [Formula: 2^m - 1]");
                    System.out.println("Receiver Window Size  : 1");
                    System.out.println("Total Expected Frames : " + totalFrames);
                    System.out.println("-------------------------------------------------\n");

                    if (windowSize <= 0) {
                        System.out.println("[ERROR] Sender Window Size is 0 (m = " + m + ")! No frames can be transmitted.");
                        System.out.println("Closing session for this connection.\n");
                        break;
                    }
                    continue;
                }

                /*
                 * Frame message format:
                 * GBN:FRAME:frameNumber:sequenceNumber
                 */
                if (message.startsWith("GBN:FRAME:")) {
                    String[] parts = message.split(":");
                    if (parts.length != 4) {
                        System.out.println("Invalid format: " + message);
                        continue;
                    }

                    int frameNumber = Integer.parseInt(parts[2]);
                    int seqNo = Integer.parseInt(parts[3]);

                    int expectedSeq = (expectedFrame - 1) % seqSpace;

                    System.out.println("-------------------------------------------------");
                    System.out.println("Received: Frame " + frameNumber + " (Seq No: " + seqNo + ")");
                    System.out.println("Expected: Frame " + expectedFrame + " (Seq No: " + expectedSeq + ")");

                    // Simulate processing delay
                    Thread.sleep(300);

                    // Simulate packet loss (25% chance)
                    int chance = random.nextInt(100);
                    if (chance < 25) {
                        System.out.println("!!! [SIMULATION] Frame " + frameNumber + " LOST / CORRUPTED in transit !!!");
                        System.out.println("No ACK sent. Sender will timeout.");
                        continue;
                    }

                    // Check if received frame is the expected in-order frame
                    if (frameNumber == expectedFrame && seqNo == expectedSeq) {
                        System.out.println("-> Frame " + frameNumber + " ACCEPTED!");

                        lastAckedFrame = expectedFrame;
                        expectedFrame++;
                        int nextExpectedSeq = (expectedFrame - 1) % seqSpace;

                        // Simulate ACK loss (15% chance)
                        int ackChance = random.nextInt(100);
                        if (ackChance < 15) {
                            System.out.println("!!! [SIMULATION] ACK for Frame " + frameNumber + " LOST in transit !!!");
                            continue;
                        }

                        // Send cumulative ACK
                        String ackMsg = "GBN:ACK:" + nextExpectedSeq + ":" + lastAckedFrame;
                        System.out.println("Sending: Cumulative ACK for Frame " + lastAckedFrame + " (Next Expected Seq: " + nextExpectedSeq + ")");
                        out.println(ackMsg);

                    } else {
                        // Out of order frame (discarded because receiver window size = 1 in GBN)
                        System.out.println("-> Out-of-order Frame! Expected Frame " + expectedFrame + ", received Frame " + frameNumber);
                        System.out.println("-> Discarding Frame " + frameNumber + ".");

                        // Re-send ACK for last acknowledged frame to trigger fast recovery / acknowledge already received frames
                        if (lastAckedFrame > 0) {
                            int nextExpectedSeq = (expectedFrame - 1) % seqSpace;
                            String ackMsg = "GBN:ACK:" + nextExpectedSeq + ":" + lastAckedFrame;
                            System.out.println("Re-sending ACK for last valid Frame " + lastAckedFrame + " (Seq: " + nextExpectedSeq + ")");
                            out.println(ackMsg);
                        }
                    }
                }
            }

            socket.close();
            serverSocket.close();

        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
