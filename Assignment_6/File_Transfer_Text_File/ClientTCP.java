import java.io.*;
import java.net.*;

public class ClientTCP {

    public static void main(String[] args) {
        final String SERVER_IP = "localhost";
        final int PORT = 3333;

        try {
            System.out.println("=================================================");
            System.out.println("         FILE TRANSFER CLIENT (TCP)");
            System.out.println("=================================================");
            System.out.println("Connecting to server at " + SERVER_IP + ":" + PORT + "...");

            Socket s = new Socket(SERVER_IP, PORT);
            System.out.println("Connected to server successfully!\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Type filename to download from server (e.g., 'sample.txt').");
            System.out.println("Type 'stop' to exit.\n");

            String fileName = "";
            while (true) {
                System.out.print("Enter file name: ");
                fileName = br.readLine();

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

                if (status.equals("NOT_A_TEXT_FILE")) {
                    System.out.println("Server Response: [ERROR] Only text files (.txt) can be transferred!");
                    System.out.println("Audio, video, image, and binary files are not supported.\n");
                } else if (status.equals("FILE_NOT_FOUND")) {
                    System.out.println("Server Response: File '" + fileName + "' does not exist on the server!\n");
                } else if (status.equals("FILE_FOUND")) {
                    System.out.println("\n--- [START OF FILE: " + fileName + "] ---");

                    String saveFileName = "received_" + fileName;
                    PrintWriter fileWriter = new PrintWriter(new FileWriter(saveFileName));

                    int lines = 0;
                    while (true) {
                        String msg = din.readUTF();
                        if (msg.equals("EOF")) {
                            break;
                        }
                        if (msg.startsWith("LINE:")) {
                            String content = msg.substring(5);
                            System.out.println(content);
                            fileWriter.println(content);
                            lines++;
                        }
                    }
                    fileWriter.close();

                    System.out.println("--- [END OF FILE: " + fileName + "] ---");
                    System.out.println("File saved locally as: " + saveFileName + " (" + lines + " lines received)\n");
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
}
