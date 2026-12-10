import java.io.*;
import java.net.*;
import java.util.Random;

public class Server_SR {

    public static void main(String[] args) {

        final int PORT = 5000;

        try {
            ServerSocket serverSocket = new ServerSocket(PORT);

            System.out.println("=================================================");
            System.out.println("      SELECTIVE REPEAT (SR) ARQ SERVER");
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

            int rcvBase = 1; // 1-based index of receiver base
            boolean[] receivedBuffer = null;

            while (true) {
                String message = in.readLine();

                if (message == null || message.equals("END")) {
                    System.out.println("\n=================================================");
                    System.out.println("Transmission completed. All frames delivered to application layer!");
                    System.out.println("=================================================");
                    break;
                }

                // Handle configuration handshake
                if (message.startsWith("SR:CONFIG:")) {
                    String[] parts = message.split(":");
                    m = Integer.parseInt(parts[2]);
                    totalFrames = Integer.parseInt(parts[3]);

                    if (m <= 0) {
                        seqSpace = 1;
                        windowSize = 0;
                    } else {
                        seqSpace = 1 << m;
                        windowSize = 1 << (m - 1);
                    }

                    System.out.println("----------------- CONFIGURATION -----------------");
                    System.out.println("Sequence Bits (m)       : " + m);
                    System.out.println("Sequence Number Space   : " + (seqSpace <= 1 ? "0" : ("0 to " + (seqSpace - 1) + " (Total " + seqSpace + ")")));
                    System.out.println("Sender Window Size (W)  : " + windowSize + " [Formula: 2^(m-1)]");
                    System.out.println("Receiver Window Size (W): " + windowSize + " [Formula: 2^(m-1)]");
                    System.out.println("Total Expected Frames   : " + totalFrames);
                    System.out.println("-------------------------------------------------\n");

                    if (windowSize <= 0 || totalFrames <= 0) {
                        System.out.println("[ERROR] Window Size is 0 (m = " + m + ") or total frames is invalid! No frames can be transmitted.");
                        System.out.println("Closing session for this connection.\n");
                        break;
                    }

                    receivedBuffer = new boolean[totalFrames + 1];
                    continue;
                }

                /*
                 * Frame message format:
                 * SR:FRAME:frameNumber:sequenceNumber
                 */
                if (message.startsWith("SR:FRAME:")) {
                    String[] parts = message.split(":");
                    if (parts.length != 4) {
                        System.out.println("Invalid format: " + message);
                        continue;
                    }

                    int frameNumber = Integer.parseInt(parts[2]);
                    int seqNo = Integer.parseInt(parts[3]);

                    System.out.println("-------------------------------------------------");
                    System.out.println("Received: Frame " + frameNumber + " (Seq No: " + seqNo + ")");
                    int rcvEnd = Math.min(rcvBase + windowSize - 1, totalFrames);
                    System.out.println("Current Receiver Window: [" + rcvBase + " to " + rcvEnd + "]");

                    // Simulate processing delay
                    Thread.sleep(250);

                    // Simulate frame loss (25% chance)
                    int chance = random.nextInt(100);
                    if (chance < 25) {
                        System.out.println("!!! [SIMULATION] Frame " + frameNumber + " LOST in transit !!!");
                        System.out.println("No ACK sent. Sender will timeout for this specific frame.");
                        continue;
                    }

                    // Case 1: Frame falls within current receiver window [rcvBase, rcvBase + windowSize - 1]
                    if (frameNumber >= rcvBase && frameNumber <= rcvEnd) {
                        receivedBuffer[frameNumber] = true;
                        System.out.println("-> Frame " + frameNumber + " accepted and buffered in receive window.");

                        // Simulate ACK loss (15% chance)
                        int ackChance = random.nextInt(100);
                        if (ackChance < 15) {
                            System.out.println("!!! [SIMULATION] Individual ACK for Frame " + frameNumber + " LOST in transit !!!");
                        } else {
                            String ackMsg = "SR:ACK:" + seqNo + ":" + frameNumber;
                            System.out.println("Sending: Individual ACK for Frame " + frameNumber + " (Seq: " + seqNo + ")");
                            out.println(ackMsg);
                        }

                        // If frame received is the rcvBase, deliver contiguous buffered frames & slide window
                        if (frameNumber == rcvBase) {
                            int oldBase = rcvBase;
                            while (rcvBase <= totalFrames && receivedBuffer[rcvBase]) {
                                System.out.println("   [DELIVERED] Frame " + rcvBase + " delivered to Application Layer.");
                                rcvBase++;
                            }
                            int newEnd = Math.min(rcvBase + windowSize - 1, totalFrames);
                            System.out.println(">>> Receiver Window SLID: [" + oldBase + " to " + rcvEnd + "] -> [" + rcvBase + " to " + newEnd + "]");
                        }

                    }
                    // Case 2: Frame is already delivered (duplicate frame due to lost ACK previously)
                    else if (frameNumber < rcvBase && frameNumber >= 1) {
                        System.out.println("-> Duplicate Frame " + frameNumber + " (already delivered).");
                        System.out.println("Re-sending individual ACK for Frame " + frameNumber + " (Seq: " + seqNo + ")");
                        out.println("SR:ACK:" + seqNo + ":" + frameNumber);
                    }
                    // Case 3: Outside receiver window
                    else {
                        System.out.println("-> Frame " + frameNumber + " outside receiver window! Discarded.");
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
