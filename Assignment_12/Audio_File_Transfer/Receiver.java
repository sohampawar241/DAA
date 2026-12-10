import java.io.*;
import java.net.*;

public class Receiver {
    public static void main(String[] args) throws Exception {
        int port = 5000;

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Receiver is listening on port " + port + "...");

        // Wait for sender to connect
        Socket socket = serverSocket.accept();
        DataInputStream dataIn = new DataInputStream(socket.getInputStream());

        System.out.println("Sender connected.");

        // 1. Read the file metadata (name and size)
        String fileName = dataIn.readUTF();
        long fileSize = dataIn.readLong();
       
        // Convert to lowercase for reliable extension checking
        String lowerCaseName = fileName.toLowerCase();
       
        // Validate if the file is an allowed Audio or Video format
        boolean isAudio = lowerCaseName.endsWith(".mp3") || lowerCaseName.endsWith(".wav") || lowerCaseName.endsWith(".aac");
        boolean isVideo = lowerCaseName.endsWith(".mp4") || lowerCaseName.endsWith(".mkv") || lowerCaseName.endsWith(".avi") || lowerCaseName.endsWith(".mov");
       
        if (!isAudio && !isVideo) {
            System.out.println("Transfer rejected. Only Audio (.mp3, .wav, .aac) or Video (.mp4, .mkv, .avi, .mov) files are allowed.");
            System.out.println("Attempted file: " + fileName);
           
            dataIn.close();
            socket.close();
            serverSocket.close();
            return; // Stop execution
        }
       
        System.out.println("\n--- Incoming Transfer ---");
        System.out.println("File Name: " + fileName);
        System.out.println("File Type: " + (isAudio ? "Audio File" : "Video File"));
        System.out.println("File Size: " + fileSize + " bytes");
        System.out.println("-------------------------\n");

        // Prepend a prefix to avoid overwriting the local file if testing in the same folder
        String saveAs = "received_" + fileName;
       
        // 2. Read the file bytes and save to disk
        FileOutputStream fileOut = new FileOutputStream(saveAs);
        byte[] buffer = new byte[4096];
        int bytesRead;
        long totalReceived = 0;

        System.out.println("Receiving media data...");

        // Read only up to the expected file size
        while (totalReceived < fileSize &&
              (bytesRead = dataIn.read(buffer, 0, (int)Math.min(buffer.length, fileSize - totalReceived))) != -1) {
            fileOut.write(buffer, 0, bytesRead);
            totalReceived += bytesRead;
        }

        System.out.println("Transfer complete! File saved as: " + saveAs);
       
        // Close resources
        fileOut.close();
        dataIn.close();
        socket.close();
        serverSocket.close();
    }
}
