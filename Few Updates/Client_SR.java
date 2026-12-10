import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client_SR {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter sequence bits: ");
        int m = sc.nextInt();

        if (m <= 0 || m > 10) {
            System.out.println("Invalid sequence bits.");
            return;
        }

        int seqSpace = 1 << m;
        int windowSize = 1 << (m - 1);

        System.out.println("Sequence Space = " + seqSpace);
        System.out.println("Window Size = " + windowSize);

        System.out.print("Enter total frames: ");
        int total = sc.nextInt();

        Socket s = new Socket("127.0.0.1", 5000);
        s.setSoTimeout(100);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        out.println("SR:CONFIG:" + m + ":" + total);

        boolean[] sent = new boolean[total + 1];
        boolean[] acked = new boolean[total + 1];
        long[] timer = new long[total + 1];

        int base = 1;

        while (base <= total) {

            // Send new frames within the window
            for (int i = base;
                 i < base + windowSize && i <= total; i++) {

                if (!sent[i] && !acked[i]) {
                    int seq = (i - 1) % seqSpace;

                    out.println("SR:FRAME:" + i + ":" + seq);

                    sent[i] = true;
                    timer[i] = System.currentTimeMillis();

                    System.out.println("Sent Frame " + i);
                }
            }

            // Receive individual ACK
            try {
                String ack = in.readLine();

                if (ack != null && ack.startsWith("SR:ACK:")) {
                    String[] p = ack.split(":");

                    int seq = Integer.parseInt(p[2]);
                    int frame = Integer.parseInt(p[3]);

                    if (frame >= base && frame <= total &&
                        sent[frame] &&
                        seq == (frame - 1) % seqSpace) {

                        acked[frame] = true;
                        System.out.println("ACK received for Frame " + frame);
                    }
                }

            } catch (SocketTimeoutException e) {
                // Continue checking frame timers
            }

            // Retransmit only timed-out frames
            long now = System.currentTimeMillis();

            for (int i = base;
                 i < base + windowSize && i <= total; i++) {

                if (sent[i] && !acked[i] &&
                    now - timer[i] >= 2000) {

                    int seq = (i - 1) % seqSpace;

                    System.out.println("Timeout! Resending Frame " + i);

                    out.println("SR:FRAME:" + i + ":" + seq);
                    timer[i] = System.currentTimeMillis();
                }
            }

            // Slide window over consecutively acknowledged frames
            while (base <= total && acked[base]) {
                base++;
            }
        }

        out.println("END");
        System.out.println("All frames acknowledged successfully.");

        s.close();
        sc.close();
    }
}