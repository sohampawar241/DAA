import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * ServerUDP: UDP Berkeley Socket File Transfer Server
 * Handles file requests for Script, Text, Audio, and Video files.
 * Implements Stop-and-Wait reliability over UDP datagrams.
 */
public class ServerUDP {

    private static final int PORT = 9876;
    private static final int CHUNK_SIZE = 1024; // 1 KB payload per UDP packet
    private static final int TIMEOUT_MS = 1500;  // 1.5s timeout for ACK retransmission
    private static final int MAX_RETRIES = 5;

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("       UDP BERKELEY SOCKET FILE TRANSFER SERVER");
        System.out.println("         (Supports: Script, Text, Audio, Video)               ");
        System.out.println("===============================================================");
        System.out.println("Server listening on UDP Port: " + PORT);
        System.out.println("Supported Categories:");
        System.out.println("  1. SCRIPT : .py, .sh, .js, .bat, .rb, .pl");
        System.out.println("  2. TEXT   : .txt, .csv, .md, .log, .json, .xml, .html");
        System.out.println("  3. AUDIO  : .wav, .mp3, .aac, .flac, .ogg, .m4a");
        System.out.println("  4. VIDEO  : .mp4, .mkv, .avi, .mov, .wmv, .flv, .webm");
        System.out.println("===============================================================\n");

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] receiveBuffer = new byte[4096];

            while (true) {
                System.out.println(">> Waiting for file request from client...");
                DatagramPacket requestPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(requestPacket);

                InetAddress clientAddress = requestPacket.getAddress();
                int clientPort = requestPacket.getPort();
                String requestMsg = new String(requestPacket.getData(), 0, requestPacket.getLength()).trim();

                System.out.println("\n[REQUEST RECEIVED] from " + clientAddress.getHostAddress() + ":" + clientPort);
                System.out.println("Message: \"" + requestMsg + "\"");

                if (requestMsg.equalsIgnoreCase("EXIT") || requestMsg.equalsIgnoreCase("STOP")) {
                    System.out.println("Client notified termination.");
                    continue;
                }

                if (requestMsg.startsWith("REQ:FILE:")) {
                    String requestedFile = requestMsg.substring(9).trim();
                    handleFileTransfer(socket, clientAddress, clientPort, requestedFile);
                } else {
                    sendString(socket, clientAddress, clientPort, "RESP:INVALID_REQUEST");
                }
            }
        } catch (Exception e) {
            System.err.println("Server Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles file lookup, categorization, and reliable UDP transmission.
     */
    private static void handleFileTransfer(DatagramSocket socket, InetAddress clientAddr, int clientPort, String fileName) {
        File file = new File(fileName);

        if (!file.exists() || file.isDirectory()) {
            System.out.println("[ERROR] File '" + fileName + "' not found on server.");
            sendString(socket, clientAddr, clientPort, "RESP:NOT_FOUND");
            return;
        }

        String category = getFileCategory(fileName);
        long fileSize = file.length();
        int totalChunks = (int) Math.ceil((double) fileSize / CHUNK_SIZE);
        if (totalChunks == 0) totalChunks = 1;

        System.out.println("---------------------------------------------------------------");
        System.out.println("File Identified      : " + fileName);
        System.out.println("File Category        : [" + category + "]");
        System.out.println("File Size            : " + fileSize + " bytes (" + formatBytes(fileSize) + ")");
        System.out.println("Total UDP Chunks     : " + totalChunks + " chunks (" + CHUNK_SIZE + " bytes/chunk)");
        System.out.println("---------------------------------------------------------------");

        // Send metadata response: RESP:FOUND:<CATEGORY>:<FILE_SIZE>:<TOTAL_CHUNKS>:<FILE_NAME>
        String metaResponse = "RESP:FOUND:" + category + ":" + fileSize + ":" + totalChunks + ":" + file.getName();
        sendString(socket, clientAddr, clientPort, metaResponse);

        // Wait for client readiness ACK:READY
        if (!waitForAck(socket, "ACK:READY", 3000)) {
            System.out.println("[ABORTED] Client did not respond with ACK:READY. Cancelling transfer.\n");
            return;
        }

        System.out.println("Client ready. Starting reliable datagram stream...");

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] fileBuffer = new byte[CHUNK_SIZE];
            int bytesRead;
            int chunkIndex = 0;
            long totalBytesSent = 0;

            while ((bytesRead = fis.read(fileBuffer)) != -1) {
                // Packet structure: [4 bytes chunkIndex] + [2 bytes dataLength] + [N bytes data]
                ByteBuffer packetBuffer = ByteBuffer.allocate(6 + bytesRead);
                packetBuffer.putInt(chunkIndex);
                packetBuffer.putShort((short) bytesRead);
                packetBuffer.put(fileBuffer, 0, bytesRead);

                byte[] packetData = packetBuffer.array();
                DatagramPacket dataPacket = new DatagramPacket(packetData, packetData.length, clientAddr, clientPort);

                // Stop-and-Wait ARQ: Send and wait for ACK:<chunkIndex>
                boolean ackReceived = false;
                int retries = 0;

                while (!ackReceived && retries < MAX_RETRIES) {
                    socket.send(dataPacket);
                    String expectedAck = "ACK:" + chunkIndex;
                    ackReceived = waitForAck(socket, expectedAck, TIMEOUT_MS);

                    if (!ackReceived) {
                        retries++;
                        System.out.println("  [TIMEOUT] Retrying chunk " + chunkIndex + " (Attempt " + (retries + 1) + "/" + MAX_RETRIES + ")...");
                    }
                }

                if (!ackReceived) {
                    System.err.println("[FAILED] Maximum retries exceeded for chunk " + chunkIndex + ". Aborting transfer.");
                    return;
                }

                totalBytesSent += bytesRead;
                chunkIndex++;

                // Progress indicator
                int percent = (int) ((totalBytesSent * 100) / fileSize);
                System.out.printf("\r  -> Progress: %3d%% | Chunk [%d/%d] | %d/%d bytes sent",
                        percent, chunkIndex, totalChunks, totalBytesSent, fileSize);
            }

            System.out.println("\nAll " + totalChunks + " chunks sent successfully. Sending END marker...");

            // Send END marker
            String endMsg = "END:" + category + ":" + file.getName() + ":" + totalChunks;
            boolean endAck = false;
            int endRetries = 0;
            while (!endAck && endRetries < MAX_RETRIES) {
                sendString(socket, clientAddr, clientPort, endMsg);
                endAck = waitForAck(socket, "ACK:END", TIMEOUT_MS);
                if (!endAck) endRetries++;
            }

            System.out.println("[COMPLETED] " + category + " file '" + fileName + "' transferred successfully!\n");

        } catch (Exception e) {
            System.err.println("File Transfer Error: " + e.getMessage());
        }
    }

    /**
     * Categorizes files into SCRIPT, TEXT, AUDIO, VIDEO based on extension.
     */
    public static String getFileCategory(String fileName) {
        String lower = fileName.toLowerCase().trim();

        // 1. Script files
        if (lower.endsWith(".py") || lower.endsWith(".sh") || lower.endsWith(".js") ||
            lower.endsWith(".bat") || lower.endsWith(".rb") || lower.endsWith(".pl") ||
            lower.endsWith(".php") || lower.endsWith(".ps1") || lower.endsWith(".cmd")) {
            return "SCRIPT";
        }

        // 2. Text / Document files
        if (lower.endsWith(".txt") || lower.endsWith(".csv") || lower.endsWith(".md") ||
            lower.endsWith(".log") || lower.endsWith(".json") || lower.endsWith(".xml") ||
            lower.endsWith(".html") || lower.endsWith(".htm") || lower.endsWith(".rtf") ||
            lower.endsWith(".tsv") || lower.endsWith(".pdf") || lower.endsWith(".docx")) {
            return "TEXT";
        }

        // 3. Audio files
        if (lower.endsWith(".wav") || lower.endsWith(".mp3") || lower.endsWith(".aac") ||
            lower.endsWith(".flac") || lower.endsWith(".ogg") || lower.endsWith(".m4a") ||
            lower.endsWith(".wma")) {
            return "AUDIO";
        }

        // 4. Video files
        if (lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".avi") ||
            lower.endsWith(".mov") || lower.endsWith(".wmv") || lower.endsWith(".flv") ||
            lower.endsWith(".webm") || lower.endsWith(".3gp") || lower.endsWith(".m4v")) {
            return "VIDEO";
        }

        return "OTHER";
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

    private static boolean waitForAck(DatagramSocket socket, String expectedAck, int timeoutMs) {
        byte[] buffer = new byte[256];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        try {
            socket.setSoTimeout(timeoutMs);
            while (true) {
                socket.receive(packet);
                String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                if (msg.equals(expectedAck)) {
                    socket.setSoTimeout(0); // reset to infinite
                    return true;
                }
            }
        } catch (SocketTimeoutException e) {
            try { socket.setSoTimeout(0); } catch (Exception ignored) {}
            return false;
        } catch (Exception e) {
            try { socket.setSoTimeout(0); } catch (Exception ignored) {}
            return false;
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char unit = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), unit);
    }
}
