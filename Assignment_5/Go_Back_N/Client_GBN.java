import java.io.*;
import java.net.*;
import java.util.*;

public class Client_GBN {

    public static void main(String[] args) {

        final String SERVER_IP = "127.0.0.1";
        final int PORT = 5000;
        final int TIMEOUT = 2000; // Timer timeout in ms

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("=================================================");
            System.out.println("          GO-BACK-N (GBN) ARQ CLIENT");
            System.out.println("=================================================");

            System.out.print("Enter number of sequence bits (m): ");
            int m = sc.nextInt();

            if (m <= 0) {
                System.out.println("\n-------------------------------------------------");
                System.out.println("Sequence Bits (m)      : " + m);
                System.out.println("Sender Window Size (N) : 0 [Formula: 2^m - 1]");
                System.out.println("-------------------------------------------------");
                System.out.println("\n[ERROR] Window size is 0 (or non-positive).");
                System.out.println("In Go-Back-N ARQ, Sender Window Size N = 2^m - 1.");
                System.out.println("When m = 0, Window Size = 2^0 - 1 = 0.");
                System.out.println("With a window size of 0, no frames can be loaded into the sender window or transmitted.");
                System.out.println("Transmission aborted.");
                sc.close();
                return;
            }

            // Dynamic calculation of sequence space and window size
            int seqSpace = 1 << m;          // 2^m
            int windowSize = seqSpace - 1;  // 2^m - 1

            System.out.println("\n-------------------------------------------------");
            System.out.println("Sequence Bits (m)      : " + m);
            System.out.println("Sequence Number Space  : 0 to " + (seqSpace - 1) + " (Total " + seqSpace + ")");
            System.out.println("Sender Window Size (N) : " + windowSize + " [Formula: 2^m - 1]");
            System.out.println("-------------------------------------------------");

            if (windowSize <= 0) {
                System.out.println("\n[ERROR] Sender Window Size is 0. Cannot transmit frames with window size 0.");
                System.out.println("Transmission aborted.");
                sc.close();
                return;
            }

            System.out.print("\nEnter total number of frames to transmit: ");
            int totalFrames = sc.nextInt();

            if (totalFrames <= 0) {
                System.out.println("\n[ERROR] Total number of frames must be greater than 0. Transmission aborted.");
                sc.close();
                return;
            }

            System.out.println("\nConnecting to server at " + SERVER_IP + ":" + PORT + "...");
            Socket socket = new Socket(SERVER_IP, PORT);
            socket.setSoTimeout(TIMEOUT);

            System.out.println("Connected to server successfully!\n");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Send configuration handshake to server
            out.println("GBN:CONFIG:" + m + ":" + totalFrames);

            int base = 1;        // First unacknowledged frame index (1-based)
            int nextSeqNum = 1;  // Next frame index to send (1-based)

            while (base <= totalFrames) {

                // 1. Send all frames within the current sender window
                while (nextSeqNum < base + windowSize && nextSeqNum <= totalFrames) {
                    int seqNo = (nextSeqNum - 1) % seqSpace;
                    String frameMsg = "GBN:FRAME:" + nextSeqNum + ":" + seqNo;

                    System.out.println("[SENDER] Sending Frame " + nextSeqNum + " (Seq No: " + seqNo + ")");
                    out.println(frameMsg);

                    nextSeqNum++;
                    Thread.sleep(200); // Small transmission delay
                }

                // Display current window status
                int currentWindowEnd = Math.min(base + windowSize - 1, totalFrames);
                System.out.println(">>> Current Window: [" + base + " to " + currentWindowEnd + "] | Base: " + base + " | Next to Send: " + nextSeqNum);
                System.out.println(">>> Waiting for ACK for Base Frame " + base + "...");

                // 2. Wait for ACK from server
                try {
                    String response = in.readLine();

                    if (response != null && response.startsWith("GBN:ACK:")) {
                        // Response format: GBN:ACK:<nextExpectedSeq>:<lastAckedFrame>
                        String[] parts = response.split(":");
                        int nextExpectedSeq = Integer.parseInt(parts[2]);
                        int lastAckedFrame = Integer.parseInt(parts[3]);

                        System.out.println("\n[ACK RECEIVED] " + response);
                        System.out.println("--> Cumulative ACK up to Frame " + lastAckedFrame + " (Next Expected Seq: " + nextExpectedSeq + ")");

                        if (lastAckedFrame >= base) {
                            int oldBase = base;
                            base = lastAckedFrame + 1; // Slide window past all acknowledged frames
                            System.out.println(">>> Window SLID from Base " + oldBase + " -> " + base + "\n");
                        }
                    }

                } catch (SocketTimeoutException e) {
                    // Timeout occurred for the base frame -> Go Back to base and retransmit
                    System.out.println("\n!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                    System.out.println("               TIMER TIMEOUT!");
                    System.out.println("ACK for Base Frame " + base + " not received within " + TIMEOUT + " ms.");
                    System.out.println("Retransmitting ALL frames in window starting from Frame " + base + " to " + (nextSeqNum - 1) + " (Go-Back-N)...");
                    System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!\n");

                    // Go Back to base
                    nextSeqNum = base;
                }
            }

            // All frames transmitted and acknowledged
            out.println("END");

            System.out.println("\n=================================================");
            System.out.println("All " + totalFrames + " frames transmitted and acknowledged successfully.");
            System.out.println("=================================================");

            socket.close();
            sc.close();

        } catch (ConnectException e) {
            System.out.println("\nCould not connect to server.");
            System.out.println("Make sure Server_GBN is running first on port " + PORT + ".");
        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
