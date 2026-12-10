import java.io.*;
import java.net.*;
import java.util.*;

public class Client_SR {

    public static void main(String[] args) {

        final String SERVER_IP = "127.0.0.1";
        final int PORT = 5000;
        final int TIMEOUT = 2000; // Timeout per frame in ms

        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("=================================================");
            System.out.println("      SELECTIVE REPEAT (SR) ARQ CLIENT");
            System.out.println("=================================================");

            System.out.print("Enter number of sequence bits (m): ");
            int m = sc.nextInt();

            if (m <= 0) {
                System.out.println("\n-------------------------------------------------");
                System.out.println("Sequence Bits (m)       : " + m);
                System.out.println("Sender Window Size (W)  : 0 [Formula: 2^(m-1)]");
                System.out.println("Receiver Window Size (W): 0 [Formula: 2^(m-1)]");
                System.out.println("-------------------------------------------------");
                System.out.println("\n[ERROR] Window size is 0 (or non-positive).");
                System.out.println("In Selective Repeat ARQ, Window Size W = 2^(m-1).");
                System.out.println("When m = 0 (or m < 1), Window Size is 0. No frames can be transmitted with a window size of 0.");
                System.out.println("Selective Repeat requires m >= 1 (Window Size >= 1). Transmission aborted.");
                sc.close();
                return;
            }

            // Dynamic calculation of sequence space and window size for Selective Repeat
            int seqSpace = 1 << m;          // 2^m
            int windowSize = 1 << (m - 1);  // 2^(m-1)

            System.out.println("\n-------------------------------------------------");
            System.out.println("Sequence Bits (m)      : " + m);
            System.out.println("Sequence Number Space  : 0 to " + (seqSpace - 1) + " (Total " + seqSpace + ")");
            System.out.println("Sender Window Size (W) : " + windowSize + " [Formula: 2^(m-1)]");
            System.out.println("Receiver Window Size   : " + windowSize + " [Formula: 2^(m-1)]");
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
            // Short socket timeout so we can poll both incoming ACKs and check per-frame timeouts
            socket.setSoTimeout(100);

            System.out.println("Connected to server successfully!\n");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Handshake configuration
            out.println("SR:CONFIG:" + m + ":" + totalFrames);

            // Frame tracking state
            boolean[] acked = new boolean[totalFrames + 1];
            boolean[] sent = new boolean[totalFrames + 1];
            long[] sentTime = new long[totalFrames + 1];

            int base = 1;

            while (base <= totalFrames) {

                long now = System.currentTimeMillis();

                // 1. Send all new unsent frames within sender window
                for (int frame = base; frame < base + windowSize && frame <= totalFrames; frame++) {
                    if (!sent[frame] && !acked[frame]) {
                        int seqNo = (frame - 1) % seqSpace;
                        String msg = "SR:FRAME:" + frame + ":" + seqNo;

                        System.out.println("[SENDER] Sending Frame " + frame + " (Seq No: " + seqNo + ")");
                        out.println(msg);

                        sent[frame] = true;
                        sentTime[frame] = System.currentTimeMillis();
                        Thread.sleep(150);
                    }
                }

                // 2. Check for individual timeouts in the window
                for (int frame = base; frame < base + windowSize && frame <= totalFrames; frame++) {
                    if (sent[frame] && !acked[frame]) {
                        if (now - sentTime[frame] >= TIMEOUT) {
                            int seqNo = (frame - 1) % seqSpace;
                            System.out.println("\n!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                            System.out.println("       TIMEOUT for Frame " + frame + " (Seq No: " + seqNo + ")!");
                            System.out.println("Selective Retransmission: Retransmitting ONLY Frame " + frame + "...");
                            System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

                            String msg = "SR:FRAME:" + frame + ":" + seqNo;
                            out.println(msg);
                            sentTime[frame] = System.currentTimeMillis();
                            Thread.sleep(150);
                        }
                    }
                }

                // 3. Receive incoming individual ACKs
                try {
                    String response = in.readLine();
                    if (response != null && response.startsWith("SR:ACK:")) {
                        // Format: SR:ACK:<seqNo>:<frameNumber>
                        String[] parts = response.split(":");
                        int ackSeq = Integer.parseInt(parts[2]);
                        int ackFrame = Integer.parseInt(parts[3]);

                        if (ackFrame >= 1 && ackFrame <= totalFrames && !acked[ackFrame]) {
                            acked[ackFrame] = true;
                            System.out.println("\n[ACK RECEIVED] Frame " + ackFrame + " (Seq No: " + ackSeq + ") ACKNOWLEDGED individually.");

                            // Slide sender base if the base frame itself is acknowledged
                            if (ackFrame == base) {
                                int oldBase = base;
                                while (base <= totalFrames && acked[base]) {
                                    base++;
                                }
                                int winEnd = Math.min(base + windowSize - 1, totalFrames);
                                System.out.println(">>> Window SLID: Base " + oldBase + " -> " + base + " | Window: [" + base + " to " + winEnd + "]\n");
                            }
                        }
                    }
                } catch (SocketTimeoutException e) {
                    // Non-blocking loop iteration to continuously check timeouts & handle new frames
                }
            }

            // Finished transmission
            out.println("END");

            System.out.println("\n=================================================");
            System.out.println("All " + totalFrames + " frames transmitted and individually acknowledged successfully.");
            System.out.println("=================================================");

            socket.close();
            sc.close();

        } catch (ConnectException e) {
            System.out.println("\nCould not connect to server.");
            System.out.println("Make sure Server_SR is running first on port " + PORT + ".");
        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
