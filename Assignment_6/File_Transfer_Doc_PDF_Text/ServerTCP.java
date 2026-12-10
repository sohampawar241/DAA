import java.io.*;
import java.net.*;

public class ServerTCP {

    public static void main(String[] args) {
        final int PORT = 3333;

        try {
            ServerSocket ss = new ServerSocket(PORT);
            System.out.println("=================================================");
            System.out.println("    DOCUMENT & TEXT FILE TRANSFER SERVER (TCP)");
            System.out.println("=================================================");
            System.out.println("Server listening on port " + PORT + "...");
            System.out.println("Allowed formats: .txt, .pdf, .docx, .doc, .csv, .md, .log, .rtf");
            System.out.println("Blocked formats: Images, Videos, Audio, Executables");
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

                // Check if file type is allowed (Documents & Text files only)
                if (!isDocumentOrTextFile(fileName)) {
                    System.out.println("[REJECTED] '" + fileName + "' is not a supported document/text format.");
                    System.out.println("           (Images, audio, video, and executable binaries are blocked)");
                    dout.writeUTF("UNSUPPORTED_TYPE");
                    dout.flush();
                    continue;
                }

                File file = new File(fileName);

                if (!file.exists() || file.isDirectory()) {
                    System.out.println("File '" + fileName + "' not found on server.");
                    dout.writeUTF("FILE_NOT_FOUND");
                    dout.flush();
                } else {
                    long fileSize = file.length();
                    System.out.println("File found (" + fileSize + " bytes). Sending metadata to client...");
                    dout.writeUTF("FILE_FOUND");
                    dout.writeLong(fileSize);
                    dout.flush();

                    // Transfer file in binary chunks (works for txt, pdf, docx, etc. without corruption)
                    FileInputStream fis = new FileInputStream(file);
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long totalSent = 0;

                    while ((bytesRead = fis.read(buffer)) != -1) {
                        dout.write(buffer, 0, bytesRead);
                        totalSent += bytesRead;
                    }
                    dout.flush();
                    fis.close();

                    System.out.println("File '" + fileName + "' transferred successfully (" + totalSent + " bytes sent).\n");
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

    /**
     * Filters files to allow text & document formats only (PDF, DOCX, TXT, etc.)
     * Explicitly rejects media files (images, audio, video) and arbitrary executable binaries.
     */
    private static boolean isDocumentOrTextFile(String fileName) {
        String lower = fileName.toLowerCase().trim();

        // 1. Explicitly reject media and non-document binaries
        String[] rejectedExts = {
            // Audio
            ".mp3", ".wav", ".aac", ".flac", ".ogg", ".wma", ".m4a",
            // Video
            ".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv", ".webm", ".3gp",
            // Images
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg", ".tiff", ".ico",
            // Executables & Archives
            ".exe", ".bin", ".iso", ".dll", ".zip", ".rar", ".7z", ".tar", ".gz", ".apk"
        };

        for (String ext : rejectedExts) {
            if (lower.endsWith(ext)) {
                return false;
            }
        }

        // 2. Explicitly allow text & document extensions
        String[] allowedExts = {
            ".txt", ".pdf", ".docx", ".doc", ".rtf", ".odt",
            ".csv", ".tsv", ".md", ".log", ".json", ".xml", ".html"
        };

        for (String ext : allowedExts) {
            if (lower.endsWith(ext)) {
                return true;
            }
        }

        return false;
    }
}
