import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {
    public static void main(String[] args) {
        String serverAddress = "localhost";
        int port = 5000;

        try (Scanner scanner = new Scanner(System.in)) {
            // 1. Prompt user for the file
            System.out.print("Enter the Audio/Video file name or path to transfer: ");
            String filePath = scanner.nextLine();
            File file = new File(filePath);

            // Verify file exists
            if (!file.exists() || !file.isFile()) {
                System.out.println("Error: File does not exist or is not a valid file.");
                return;
            }

            // Display details in terminal
            System.out.println("\n--- File Details ---");
            System.out.println("Name: " + file.getName());
            System.out.println("Path: " + file.getAbsolutePath());
            System.out.println("Size: " + file.length() + " bytes");
            System.out.println("--------------------\n");

            // 2. Connect to receiver and send data
            try (Socket socket = new Socket(serverAddress, port);
                 DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream());
                 FileInputStream fileIn = new FileInputStream(file)) {

                System.out.println("Connected to receiver. Initiating transfer...");

                // Send the file metadata (name and size) first
                dataOut.writeUTF(file.getName());
                dataOut.writeLong(file.length());

                // Send the actual media file bytes
                byte[] buffer = new byte[4096];
                int bytesRead;
                long totalSent = 0;

                while ((bytesRead = fileIn.read(buffer)) != -1) {
                    dataOut.write(buffer, 0, bytesRead);
                    totalSent += bytesRead;
                }

                System.out.println("Transfer complete! Total bytes sent: " + totalSent);

            } catch (IOException e) {
                System.out.println("Network Error: " + e.getMessage());
            }
        }
    }
}

