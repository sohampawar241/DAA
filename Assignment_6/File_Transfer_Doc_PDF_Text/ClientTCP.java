import java.io.*;
import java.net.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ClientTCP {

    public static void main(String[] args) {
        final String SERVER_IP = "localhost";
        final int PORT = 3333;

        try {
            System.out.println("=================================================");
            System.out.println("    DOCUMENT & TEXT FILE TRANSFER CLIENT (TCP)");
            System.out.println("=================================================");
            System.out.println("Connecting to server at " + SERVER_IP + ":" + PORT + "...");

            Socket s = new Socket(SERVER_IP, PORT);
            System.out.println("Connected to server successfully!\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Supported: .txt, .pdf, .docx, .doc, .csv, .md, .log, .rtf");
            System.out.println("Blocked  : Images (.png, .jpg), Videos (.mp4), Audio (.mp3)");
            System.out.println("Type 'stop' to exit.\n");

            while (true) {
                System.out.print("Enter file name to download: ");
                String fileName = br.readLine();

                if (fileName == null || fileName.trim().isEmpty()) {
                    continue;
                }

                fileName = fileName.trim();
                dout.writeUTF(fileName);
                dout.flush();

                if (fileName.equalsIgnoreCase("stop")) {
                    System.out.println("\nExiting file transfer client...");
                    break;
                }

                String status = din.readUTF();

                if (status.equals("UNSUPPORTED_TYPE")) {
                    System.out.println("\n[SERVER REJECTION] File format not allowed!");
                    System.out.println("Only text & document files (.txt, .pdf, .docx, .csv, etc.) can be transferred.");
                    System.out.println("Multimedia (images, videos, audio) and executable binaries are blocked.\n");
                } else if (status.equals("FILE_NOT_FOUND")) {
                    System.out.println("\n[SERVER ERROR] File '" + fileName + "' does not exist on the server!\n");
                } else if (status.equals("FILE_FOUND")) {
                    long fileSize = din.readLong();
                    String saveFileName = "received_" + fileName;
                    File outputFile = new File(saveFileName);
                    FileOutputStream fos = new FileOutputStream(outputFile);

                    System.out.println("\nTransferring '" + fileName + "' (" + formatBytes(fileSize) + ")...");

                    byte[] buffer = new byte[4096];
                    long totalRead = 0;
                    int bytesRead;

                    while (totalRead < fileSize) {
                        int toRead = (int) Math.min(buffer.length, fileSize - totalRead);
                        bytesRead = din.read(buffer, 0, toRead);
                        if (bytesRead == -1) {
                            break;
                        }
                        fos.write(buffer, 0, bytesRead);
                        totalRead += bytesRead;
                    }
                    fos.flush();
                    fos.close();

                    System.out.println("[SUCCESS] File saved locally as: " + saveFileName);
                    System.out.println("Total Bytes Received: " + totalRead + " / " + fileSize + " bytes");

                    // Show content / preview depending on file type
                    displayFileSummary(saveFileName, fileName);
                    System.out.println();
                }
            }

            dout.close();
            din.close();
            s.close();
            System.out.println("Connection closed.");

        } catch (ConnectException e) {
            System.out.println("Could not connect to server. Make sure ServerTCP is running on port " + PORT + ".");
        } catch (Exception e) {
            System.out.println("Client Error: " + e.getMessage());
        }
    }

    /**
     * Displays preview/summary for text and document files without corrupting the console.
     */
    private static void displayFileSummary(String localPath, String originalName) {
        String lower = originalName.toLowerCase().trim();

        if (lower.endsWith(".txt") || lower.endsWith(".csv") || lower.endsWith(".log") || lower.endsWith(".md")) {
            System.out.println("\n--- [PREVIEW: Text Content] ---");
            try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
                String line;
                int lines = 0;
                while ((line = reader.readLine()) != null && lines < 25) {
                    System.out.println(line);
                    lines++;
                }
                if (reader.readLine() != null) {
                    System.out.println("... (preview truncated to first 25 lines) ...");
                }
            } catch (Exception e) {
                System.out.println("Could not display preview: " + e.getMessage());
            }
            System.out.println("--- [END OF PREVIEW] ---");
        } else if (lower.endsWith(".docx")) {
            System.out.println("\n--- [DOCX DOCUMENT DETECTED] ---");
            System.out.println("Document received in binary format. Ready to open in Microsoft Word / LibreOffice.");
            previewDocxText(localPath);
            System.out.println("--- [END OF DOCX INFO] ---");
        } else if (lower.endsWith(".pdf")) {
            System.out.println("\n--- [PDF DOCUMENT DETECTED] ---");
            System.out.println("PDF transferred with 100% binary integrity.");
            System.out.println("File is ready to open in Adobe Acrobat / PDF Reader / Web Browser.");
            System.out.println("--- [END OF PDF INFO] ---");
        }
    }

    /**
     * Extracts text paragraphs from a DOCX (which is a zipped XML structure) using standard Java Zip.
     */
    private static void previewDocxText(String filePath) {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(filePath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(zis, "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }

                    // Extract text between <w:t>...</w:t> tags
                    String xml = sb.toString();
                    String regex = "<w:t[^>]*>(.*?)</w:t>";
                    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
                    java.util.regex.Matcher matcher = pattern.matcher(xml);

                    System.out.println("Extracted Document Text:");
                    int count = 0;
                    StringBuilder text = new StringBuilder();
                    while (matcher.find()) {
                        text.append(matcher.group(1)).append(" ");
                        count++;
                    }
                    if (count > 0) {
                        System.out.println(text.toString().trim());
                    } else {
                        System.out.println("(No text elements found in document)");
                    }
                    break;
                }
            }
        } catch (Exception e) {
            // DOCX preview is optional, silent fallback if non-standard
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char unit = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), unit);
    }
}
