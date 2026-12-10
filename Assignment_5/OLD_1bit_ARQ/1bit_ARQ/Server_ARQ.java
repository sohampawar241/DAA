import java.io.*;
import java.net.*;
import java.util.Random;

public class Server_ARQ {

    public static void main(String[] args) {

        final int PORT = 5000;

        try {

            ServerSocket serverSocket =
                    new ServerSocket(PORT);

            System.out.println("=================================");
            System.out.println("        1-BIT ARQ SERVER");
            System.out.println("=================================");
            System.out.println("Server started...");
            System.out.println("Listening on port: " + PORT);
            System.out.println("Waiting for client...\n");

            Socket socket = serverSocket.accept();

            System.out.println("Client connected: "
                    + socket.getInetAddress());
            System.out.println();

            BufferedReader in =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

            PrintWriter out =
                    new PrintWriter(
                            socket.getOutputStream(), true);

            Random random = new Random();

            // Expected sequence bit
            int expectedSeq = 0;

            while (true) {

                String message = in.readLine();

                if (message == null) {
                    break;
                }

                // Check for completion
                if (message.equals("END")) {

                    System.out.println(
                            "\n=================================");

                    System.out.println(
                            "Transmission completed.");

                    System.out.println(
                            "=================================");

                    break;
                }

                /*
                 * Message format:
                 *
                 * ARQ:FRAME:frameNumber:sequenceBit
                 *
                 * Example:
                 *
                 * ARQ:FRAME:1:0
                 */

                String[] parts = message.split(":");

                // Correct number of parts = 4
                if (parts.length != 4) {
                    System.out.println(
                            "Invalid message: " + message);
                    continue;
                }

                int frameNumber =
                        Integer.parseInt(parts[2]);

                int sequenceBit =
                        Integer.parseInt(parts[3]);

                System.out.println(
                        "---------------------------------");

                System.out.println(
                        "Received: " + message);

                System.out.println(
                        "Frame Number : " + frameNumber);

                System.out.println(
                        "Sequence Bit : " + sequenceBit);

                /*
                 * Simulate processing delay.
                 *
                 * 500 ms < 2000 ms timeout,
                 * so a successful ACK normally arrives
                 * before timeout.
                 */
                Thread.sleep(500);

                /*
                 * Check whether this is the expected
                 * sequence number.
                 */
                if (sequenceBit == expectedSeq) {

                    System.out.println(
                            "Frame accepted.");

                    /*
                     * Simulate ACK loss.
                     *
                     * 30% chance of losing ACK.
                     */
                    int chance =
                            random.nextInt(100);

                    if (chance < 30) {

                        System.out.println(
                                "!!! ACK " +
                                sequenceBit +
                                " LOST (simulated) !!!");

                        /*
                         * Do not send ACK.
                         *
                         * Client will timeout and
                         * retransmit the frame.
                         */

                    } else {

                        System.out.println(
                                "Sending ACK " +
                                sequenceBit);

                        /*
                         * Send ACK.
                         *
                         * Example:
                         * ARQ:ACK:0
                         */
                        out.println(
                                "ARQ:ACK:" +
                                sequenceBit);

                        /*
                         * Toggle expected sequence bit.
                         *
                         * 0 -> 1
                         * 1 -> 0
                         */
                        expectedSeq =
                                1 - expectedSeq;
                    }

                } else {

                    /*
                     * Duplicate frame.
                     *
                     * This happens when the previous
                     * ACK was lost and the sender
                     * retransmits the same frame.
                     */

                    System.out.println(
                            "Duplicate frame detected.");

                    System.out.println(
                            "Sending ACK again.");

                    out.println(
                            "ARQ:ACK:" +
                            sequenceBit);
                }
            }

            socket.close();
            serverSocket.close();

        } catch (Exception e) {

            System.out.println(
                    "Server Error: " +
                    e.getMessage());
        }
    }
}