import java.io.*;
import java.net.*;

public class ServerTCP {

    public static void main(String[] args) {
        final int PORT = 3333;

        try {
            ServerSocket ss = new ServerSocket(PORT);
            System.out.println("=================================================");
            System.out.println("         FILE TRANSFER SERVER (TCP)");
            System.out.println("=================================================");
            System.out.println("Server listening on port " + PORT + "...");
            System.out.println("Waiting for client connection...\n");

            Socket s = ss.accept();
            System.out.println("Client connected from: " + s.getInetAddress() + "\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());

            while (true) {
                String fileName = din.readUTF();

                if (fileName == null || fileName.trim().equalsIgnoreCase("stop")) {
                    System.out.println("\nClient requested termination ('stop'). Closing connection...");
                    break;
                }

                System.out.println("Client requested file: " + fileName);

                // Reject non-text files (audio, video, binary, images, etc.)
                if (!isTextFile(fileName)) {
                    System.out.println("[REJECTED] '" + fileName + "' is not a text file! Only text files are supported.");
                    dout.writeUTF("NOT_A_TEXT_FILE");
                    dout.flush();
                    continue;
                }

                File file = new File(fileName);

                if (!file.exists() || file.isDirectory()) {
                    System.out.println("File '" + fileName + "' not found on server.");
                    dout.writeUTF("FILE_NOT_FOUND");
                    dout.flush();
                } else {
                    System.out.println("Text file found. Transferring contents to client...");
                    dout.writeUTF("FILE_FOUND");
                    dout.flush();

                    BufferedReader fileReader = new BufferedReader(new FileReader(file));
                    String line;
                    int lineCount = 0;

                    while ((line = fileReader.readLine()) != null) {
                        dout.writeUTF("LINE:" + line);
                        dout.flush();
                        lineCount++;
                    }
                    fileReader.close();

                    // Send end of file marker
                    dout.writeUTF("EOF");
                    dout.flush();
                    System.out.println("File '" + fileName + "' transferred successfully (" + lineCount + " lines).\n");
                }
            }

            din.close();
            dout.close();
            s.close();
            ss.close();
            System.out.println("Server shut down successfully.");

        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
        }
    }

    private static boolean isTextFile(String fileName) {
        String lower = fileName.toLowerCase().trim();
        // Disallow audio, video, image, and binary extensions explicitly
        String[] nonTextExts = {
            ".mp3", ".wav", ".aac", ".flac", ".ogg", ".wma", ".m4a", // audio
            ".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv", ".webm", // video
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp",        // images
            ".exe", ".bin", ".iso", ".dll", ".zip", ".rar", ".7z",   // binaries/archives
            ".pdf", ".docx", ".xlsx", ".pptx"                        // documents
        };

        for (String ext : nonTextExts) {
            if (lower.endsWith(ext)) {
                return false;
            }
        }

        // Must end with a valid text file extension (e.g., .txt, .csv, .log, .md)
        return lower.endsWith(".txt") || lower.endsWith(".csv") || lower.endsWith(".log") || lower.endsWith(".md");
    }
}
