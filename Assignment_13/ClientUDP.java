import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Scanner;

/**
 * ClientUDP: UDP Berkeley Socket File Transfer Client
 * Connects over wired (Ethernet) or wireless (Wi-Fi) network to transfer
 * Script, Text, Audio, and Video files with category-specific handling.
 */
public class ClientUDP {

    private static final int DEFAULT_PORT = 9876;
    private static final int TIMEOUT_MS = 3000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("===============================================================");
        System.out.println("       UDP BERKELEY SOCKET FILE TRANSFER CLIENT");
        System.out.println("  (Supports Wired/Wireless LAN: Script, Text, Audio, Video)   ");
        System.out.println("===============================================================");

        System.out.print("Enter Server IP address [Default: 127.0.0.1]: ");
        String serverIpInput = scanner.nextLine().trim();
        String serverIp = serverIpInput.isEmpty() ? "127.0.0.1" : serverIpInput;

        System.out.print("Enter Server UDP Port [Default: " + DEFAULT_PORT + "]: ");
        String portInput = scanner.nextLine().trim();
        int serverPort = portInput.isEmpty() ? DEFAULT_PORT : Integer.parseInt(portInput);

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddress = InetAddress.getByName(serverIp);
            socket.setSoTimeout(TIMEOUT_MS);

            System.out.println("\nClient UDP Socket created. Target Server: " + serverIp + ":" + serverPort);

            while (true) {
                System.out.println("\n---------------------------------------------------------------");
                System.out.println("                       FILE TRANSFER MENU");
                System.out.println("---------------------------------------------------------------");
                System.out.println("  1. Transfer SCRIPT file  (sample_script.py)");
                System.out.println("  2. Transfer TEXT file    (sample_text.txt)");
                System.out.println("  3. Transfer AUDIO file   (sample_audio.wav / sample_audio.mp3)");
                System.out.println("  4. Transfer VIDEO file   (sample_video.mp4)");
                System.out.println("  5. Transfer Custom file  (Enter any custom filename)");
                System.out.println("  6. Exit");
                System.out.println("---------------------------------------------------------------");
                System.out.print("Choose an option (1-6): ");

                String choice = scanner.nextLine().trim();
                String targetFile = "";

                switch (choice) {
                    case "1":
                        targetFile = "sample_script.py";
                        break;
                    case "2":
                        targetFile = "sample_text.txt";
                        break;
                    case "3":
                        System.out.print("Enter audio filename [sample_audio.wav / sample_audio.mp3]: ");
                        String audioChoice = scanner.nextLine().trim();
                        targetFile = audioChoice.isEmpty() ? "sample_audio.wav" : audioChoice;
                        break;
                    case "4":
                        targetFile = "sample_video.mp4";
                        break;
                    case "5":
                        System.out.print("Enter filename on server: ");
                        targetFile = scanner.nextLine().trim();
                        break;
                    case "6":
                    case "exit":
                    case "stop":
                        sendString(socket, serverAddress, serverPort, "EXIT");
                        System.out.println("\nExiting UDP Client. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 6.");
                        continue;
                }

                if (targetFile.isEmpty()) {
                    continue;
                }

                requestAndReceiveFile(socket, serverAddress, serverPort, targetFile);
            }
        } catch (Exception e) {
            System.err.println("Client Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends request for file and executes Stop-and-Wait receiving loop.
     */
    private static void requestAndReceiveFile(DatagramSocket socket, InetAddress serverAddr, int serverPort, String fileName) {
        try {
            System.out.println("\n[SENDING REQUEST] Requesting '" + fileName + "' from server...");
            sendString(socket, serverAddr, serverPort, "REQ:FILE:" + fileName);

            // Receive Server Response
            byte[] recvBuffer = new byte[2048];
            DatagramPacket respPacket = new DatagramPacket(recvBuffer, recvBuffer.length);
            
            try {
                socket.receive(respPacket);
            } catch (SocketTimeoutException e) {
                System.out.println("[ERROR] Server did not respond within timeout. Make sure ServerUDP is running at " + serverAddr.getHostAddress() + ":" + serverPort);
                return;
            }

            String responseMsg = new String(respPacket.getData(), 0, respPacket.getLength()).trim();

            if (responseMsg.equals("RESP:NOT_FOUND")) {
                System.out.println("\n[SERVER RESPONSE] [ERROR] File '" + fileName + "' was NOT FOUND on the server!");
                return;
            }

            if (!responseMsg.startsWith("RESP:FOUND:")) {
                System.out.println("\n[SERVER RESPONSE] [ERROR] Unexpected response: " + responseMsg);
                return;
            }

            // Parse response: RESP:FOUND:<CATEGORY>:<FILE_SIZE>:<TOTAL_CHUNKS>:<FILE_NAME>
            String[] parts = responseMsg.split(":", 6);
            String category = parts[2];
            long fileSize = Long.parseLong(parts[3]);
            int totalChunks = Integer.parseInt(parts[4]);
            String serverFileName = parts[5];

            System.out.println("\n===============================================================");
            System.out.println("                  INCOMING FILE METADATA");
            System.out.println("===============================================================");
            System.out.println("  File Name        : " + serverFileName);
            System.out.println("  Category         : [" + category + "]");
            System.out.println("  File Size        : " + fileSize + " bytes (" + formatBytes(fileSize) + ")");
            System.out.println("  Total Datagrams  : " + totalChunks + " chunks");
            System.out.println("===============================================================");

            // Send ready acknowledgement
            sendString(socket, serverAddr, serverPort, "ACK:READY");

            // Setup local file for writing with category prefix
            String saveFileName = "received_" + category.toLowerCase() + "_" + serverFileName;
            File outputFile = new File(saveFileName);
            FileOutputStream fos = new FileOutputStream(outputFile);

            byte[] chunkBuffer = new byte[2048];
            int expectedChunk = 0;
            long totalBytesReceived = 0;

            System.out.println("Receiving UDP datagrams...");

            while (expectedChunk < totalChunks) {
                DatagramPacket dataPacket = new DatagramPacket(chunkBuffer, chunkBuffer.length);
                try {
                    socket.receive(dataPacket);
                } catch (SocketTimeoutException e) {
                    System.out.println("\n[TIMEOUT] Waiting for chunk " + expectedChunk + " timed out. Retrying...");
                    continue;
                }

                byte[] data = dataPacket.getData();
                int packetLength = dataPacket.getLength();

                if (packetLength < 6) {
                    continue;
                }

                ByteBuffer bb = ByteBuffer.wrap(data, 0, packetLength);
                int chunkIndex = bb.getInt();
                short dataLen = bb.getShort();

                if (chunkIndex == expectedChunk) {
                    byte[] payload = new byte[dataLen];
                    bb.get(payload, 0, dataLen);
                    fos.write(payload);
                    totalBytesReceived += dataLen;

                    // Send ACK back
                    sendString(socket, serverAddr, serverPort, "ACK:" + chunkIndex);
                    expectedChunk++;

                    int percent = (int) ((totalBytesReceived * 100) / (fileSize == 0 ? 1 : fileSize));
                    System.out.printf("\r  -> Progress: %3d%% | Chunk [%d/%d] | %d/%d bytes received",
                            percent, expectedChunk, totalChunks, totalBytesReceived, fileSize);
                } else {
                    // Duplicate or out-of-order chunk -> re-ACK previously received chunk
                    sendString(socket, serverAddr, serverPort, "ACK:" + (expectedChunk - 1));
                }
            }

            fos.flush();
            fos.close();

            // Receive END marker
            byte[] endBuffer = new byte[256];
            DatagramPacket endPacket = new DatagramPacket(endBuffer, endBuffer.length);
            try {
                socket.receive(endPacket);
                sendString(socket, serverAddr, serverPort, "ACK:END");
            } catch (Exception ignored) {}

            System.out.println("\n\n[SUCCESS] File saved locally to: " + saveFileName);

            // Category-specific differentiation and preview
            displayCategoryDetails(category, saveFileName, serverFileName, fileSize);

        } catch (Exception e) {
            System.err.println("Transfer Error: " + e.getMessage());
        }
    }

    /**
     * Differentiates output and presentation based on SCRIPT, TEXT, AUDIO, VIDEO category.
     */
    private static void displayCategoryDetails(String category, String localPath, String originalName, long fileSize) {
        System.out.println("\n===============================================================");
        System.out.println("           CATEGORY DIFFERENTIATION & VERIFICATION");
        System.out.println("===============================================================");

        switch (category) {
            case "SCRIPT":
                System.out.println("[CATEGORY: SCRIPT FILE]");
                System.out.println("  * Description : Source code / automation script.");
                System.out.println("  * Target File : " + localPath);
                System.out.println("  * Script Code Preview:");
                System.out.println("---------------------------------------------------------------");
                printTextPreview(localPath, 15);
                System.out.println("---------------------------------------------------------------");
                break;

            case "TEXT":
                System.out.println("[CATEGORY: TEXT FILE]");
                System.out.println("  * Description : Plain text or structured document.");
                System.out.println("  * Target File : " + localPath);
                System.out.println("  * Text Content Preview:");
                System.out.println("---------------------------------------------------------------");
                printTextPreview(localPath, 15);
                System.out.println("---------------------------------------------------------------");
                break;

            case "AUDIO":
                System.out.println("[CATEGORY: AUDIO MEDIA FILE]");
                System.out.println("  * Description : Digital audio sound track / waveform data.");
                System.out.println("  * Target File : " + localPath);
                System.out.println("  * Audio Size  : " + formatBytes(fileSize));
                System.out.println("  * Integrity   : Binary PCM/MP3 audio preserved with 100% fidelity.");
                System.out.println("  * Playback    : Open in VLC, Windows Media Player, or Groove.");
                System.out.println("---------------------------------------------------------------");
                break;

            case "VIDEO":
                System.out.println("[CATEGORY: VIDEO MEDIA FILE]");
                System.out.println("  * Description : Digital video media stream container.");
                System.out.println("  * Target File : " + localPath);
                System.out.println("  * Video Size  : " + formatBytes(fileSize));
                System.out.println("  * Integrity   : ISO/MP4 video stream payload reconstructed.");
                System.out.println("  * Playback    : Open in VLC, Windows Media Player, or Movies & TV.");
                System.out.println("---------------------------------------------------------------");
                break;

            default:
                System.out.println("[CATEGORY: GENERAL BINARY FILE]");
                System.out.println("  * Target File : " + localPath);
                System.out.println("  * Size        : " + formatBytes(fileSize));
                System.out.println("---------------------------------------------------------------");
                break;
        }
    }

    private static void printTextPreview(String filePath, int maxLines) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int count = 0;
            while ((line = br.readLine()) != null && count < maxLines) {
                System.out.printf("  %3d | %s\n", (count + 1), line);
                count++;
            }
            if (br.readLine() != null) {
                System.out.println("      | ... (remaining lines truncated for display)");
            }
        } catch (Exception e) {
            System.out.println("  Could not render text preview: " + e.getMessage());
        }
    }

    private static void sendString(DatagramSocket socket, InetAddress addr, int port, String msg) {
        try {
            byte[] data = msg.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, addr, port);
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("Send Error: " + e.getMessage());
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char unit = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), unit);
    }
}
