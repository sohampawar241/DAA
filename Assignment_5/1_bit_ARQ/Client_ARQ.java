import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client_ARQ {

    public static void main(String[] args) {

        final String SERVER_IP = "127.0.0.1";
        final int PORT = 5000;

        // ARQ timeout = 2 seconds
        final int TIMEOUT = 2000;

        Scanner sc = new Scanner(System.in);

        try {

            System.out.println("=================================");
            System.out.println("        1-BIT ARQ CLIENT");
            System.out.println("=================================");

            System.out.println("Connecting to server...");

            /*
             * Connect to server on the same PC.
             */
            Socket socket =
                    new Socket(SERVER_IP, PORT);

            /*
             * IMPORTANT:
             *
             * Client will wait only 2 seconds
             * for an ACK.
             */
            socket.setSoTimeout(TIMEOUT);

            System.out.println(
                    "Connected to server: " +
                    SERVER_IP + ":" + PORT);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            System.out.println(
                    "\nEnter any text to send, or type '/stop' to exit.");

            /*
             * 1-bit sequence number.
             *
             * Starts with 0.
             */
            int sequenceBit = 0;

            /*
             * Send frames one by one.
             */
                        while (true) {

                                System.out.print("\nEnter data: ");
                                String data = sc.nextLine();

                                if (data.equalsIgnoreCase("/stop")) {
                                        break;
                                }

                                if (data.isEmpty()) {
                                        System.out.println("Data cannot be empty.");
                                        continue;
                                }

                boolean acknowledged = false;

                /*
                 * Keep retransmitting until ACK
                 * for this frame is received.
                 */
                while (!acknowledged) {

                    System.out.println(
                            "\n---------------------------------");

                    System.out.println(
                            "Sending data: " + data);

                    System.out.println(
                            "Sequence Bit = " + sequenceBit);

                    System.out.println(
                            "Starting timer...");

                    /*
                     * Message format:
                     *
                     * ARQ:FRAME:sequenceBit:data
                     *
                     * Example:
                        * ARQ:FRAME:0:hello
                     */
                    String frameMessage =
                            "ARQ:FRAME:" +
                                sequenceBit + ":" + data;

                    long startTime =
                            System.currentTimeMillis();

                    /*
                     * Send frame.
                     */
                    out.println(frameMessage);

                    System.out.println(
                            "Sent: " + frameMessage);

                    System.out.println(
                            "Waiting for ACK " +
                            sequenceBit + "...");

                    try {

                        /*
                         * Wait for ACK.
                         *
                         * Because of setSoTimeout(),
                         * this read will wait for maximum
                         * 2 seconds.
                         */
                        String response =
                                in.readLine();

                        long endTime =
                                System.currentTimeMillis();

                        long elapsed =
                                endTime - startTime;

                        System.out.println(
                                "Response received after "
                                + elapsed + " ms");

                        /*
                         * Expected ACK:
                         *
                         * ARQ:ACK:0
                         * OR
                         * ARQ:ACK:1
                         */
                        String expectedACK =
                                "ARQ:ACK:" +
                                sequenceBit;

                        if (response != null &&
                            response.equals(expectedACK)) {

                            System.out.println(
                                    "Received: " + response);

                            System.out.println(
                                    "ACK " +
                                    sequenceBit +
                                    " received.");

                            System.out.println(
                                    "Data successfully delivered.");

                            acknowledged = true;
                        }

                    } catch (SocketTimeoutException e) {

                        /*
                         * ACK did not arrive within
                         * 2 seconds.
                         */
                        System.out.println(
                                "\n!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

                        System.out.println(
                                "          TIMEOUT!");

                        System.out.println(
                                "ACK " + sequenceBit +
                                " not received within " +
                                TIMEOUT + " ms.");

                        System.out.println(
                                "Retransmitting data...");

                        System.out.println(
                                "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");

                    }
                }

                /*
                 * Frame was successfully acknowledged.
                 *
                 * Now toggle the sequence bit.
                 *
                 * 0 -> 1
                 * 1 -> 0
                 */
                sequenceBit = 1 - sequenceBit;

                /*
                 * Small delay before sending
                 * the next frame.
                 */
                Thread.sleep(500);
            }

            /*
             * Tell server that all frames are finished.
             */
            out.println("END");

            System.out.println(
                    "\n=================================");
            System.out.println(
                    "All data transmitted successfully.");
            System.out.println(
                    "=================================");

            socket.close();
            sc.close();

        } catch (ConnectException e) {

            System.out.println(
                    "\nCould not connect to server.");

            System.out.println(
                    "Make sure Server.java is running first.");

        } catch (Exception e) {

            System.out.println(
                    "Client Error: " + e.getMessage());
        }
    }
}
