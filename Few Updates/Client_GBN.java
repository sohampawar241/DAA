import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client_GBN {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of sequence bits: ");
        int m = sc.nextInt();

        if (m <= 0 || m > 10) {
            System.out.println("Invalid sequence bits.");
            return;
        }

        int seqSpace = 1 << m;
        int windowSize = seqSpace - 1;

        System.out.println("Sequence Space = " + seqSpace);
        System.out.println("Window Size = " + windowSize);

        System.out.print("Enter total frames: ");
        int totalFrames = sc.nextInt();

        Socket s = new Socket("127.0.0.1", 5000);
        s.setSoTimeout(2000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        out.println("GBN:CONFIG:" + m + ":" + totalFrames);

        int base = 1;
        int nextSeqNum = 1;

        while (base <= totalFrames) {

            // Send frames within the window
            while (nextSeqNum < base + windowSize &&
                   nextSeqNum <= totalFrames) {

                int seq = (nextSeqNum - 1) % seqSpace;

                out.println("GBN:FRAME:" + nextSeqNum + ":" + seq);

                System.out.println("Sent Frame " + nextSeqNum +
                                   " (Sequence: " + seq + ")");

                nextSeqNum++;
            }

            try {
                String ack = in.readLine();

                if (ack != null && ack.startsWith("GBN:ACK:")) {
                    int lastAck = Integer.parseInt(ack.split(":")[2]);

                    if (lastAck >= base && lastAck < nextSeqNum) {
                        base = lastAck + 1;
                        System.out.println("ACK received: " + lastAck);
                        System.out.println("Window moved. Base = " + base);
                    }
                }

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout!");
                System.out.println("Retransmitting frames from " + base);

                nextSeqNum = base;
            }
        }

        out.println("END");
        System.out.println("All frames transmitted successfully.");

        s.close();
        sc.close();
    }
}