import java.io.*;
import java.net.*;

public class Server_SR {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Selective Repeat Server waiting...");

        Socket s = ss.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        int m = 0, totalFrames = 0;
        int seqSpace, windowSize;
        int base = 1;

        boolean[] received = null;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            if (msg.startsWith("SR:CONFIG:")) {
                String[] p = msg.split(":");

                m = Integer.parseInt(p[2]);
                totalFrames = Integer.parseInt(p[3]);

                seqSpace = 1 << m;
                windowSize = 1 << (m - 1);

                received = new boolean[totalFrames + 1];

                System.out.println("Sequence Space = " + seqSpace);
                System.out.println("Window Size = " + windowSize);
                continue;
            }

            String[] p = msg.split(":");

            int frame = Integer.parseInt(p[2]);
            int seq = Integer.parseInt(p[3]);

            seqSpace = 1 << m;
            windowSize = 1 << (m - 1);

            int expectedSeq = (frame - 1) % seqSpace;
            int end = Math.min(base + windowSize - 1, totalFrames);

            System.out.println("Received Frame " + frame);

            if (seq != expectedSeq) {
                System.out.println("Invalid sequence number.");
                continue;
            }

            if (frame >= base && frame <= end) {
                received[frame] = true;
                System.out.println("Frame accepted and buffered.");

                // Send individual ACK
                out.println("SR:ACK:" + seq + ":" + frame);
                System.out.println("ACK sent for Frame " + frame);

                // Deliver frames in order
                while (base <= totalFrames && received[base]) {
                    System.out.println("Delivered Frame " + base);
                    base++;
                }

            } else if (frame < base && frame >= 1) {
                // Duplicate of an already delivered frame
                out.println("SR:ACK:" + seq + ":" + frame);
                System.out.println("Duplicate frame. ACK sent again.");

            } else {
                System.out.println("Frame outside receiver window. Discarded.");
            }
        }

        System.out.println("Transmission completed.");
        s.close();
        ss.close();
    }
}