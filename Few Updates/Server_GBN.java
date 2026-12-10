import java.io.*;
import java.net.*;

public class Server_GBN {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("GBN Server waiting...");

        Socket s = ss.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        int m = 0, seqSpace;
        int expectedFrame = 1;
        int lastAck = 0;

        while (true) {
            String msg = in.readLine();

            if (msg == null || msg.equals("END"))
                break;

            if (msg.startsWith("GBN:CONFIG:")) {
                String[] p = msg.split(":");
                m = Integer.parseInt(p[2]);
                seqSpace = 1 << m;

                System.out.println("Window Size = " + (seqSpace - 1));
                continue;
            }

            String[] p = msg.split(":");

            int frame = Integer.parseInt(p[2]);
            int seq = Integer.parseInt(p[3]);

            int expectedSeq = (expectedFrame - 1) % (1 << m);

            System.out.println("Received Frame " + frame);

            if (frame == expectedFrame && seq == expectedSeq) {
                System.out.println("Frame accepted.");

                lastAck = frame;
                expectedFrame++;
            } else {
                System.out.println("Out of order / duplicate. Discarded.");
            }

            if (lastAck > 0) {
                out.println("GBN:ACK:" + lastAck);
                System.out.println("Sent ACK: " + lastAck);
            }
        }

        s.close();
        ss.close();
    }
}