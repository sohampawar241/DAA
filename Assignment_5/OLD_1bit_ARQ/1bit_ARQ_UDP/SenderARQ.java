import java.net.*;
import java.io.*;
import java.util.Scanner;

public class SenderARQ {
    public static void main(String args[]) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        // 2000 milliseconds = 2 seconds time-bound operation
        socket.setSoTimeout(2000); 

        InetAddress ip = InetAddress.getByName("localhost");
        Scanner sc = new Scanner(System.in);

        int frame = 0; // 1-bit sequence number (starts at 0)

        System.out.println("Sender ready.");
        System.out.println("Type 'send' to transmit the next frame, or 'stop' to exit.");

        while (true) {
            System.out.print("\n> ");
            String input = sc.nextLine();
            
            if (input.equalsIgnoreCase("stop")) break;
            if (!input.equalsIgnoreCase("send")) continue; // Only react to 'send'

            boolean ackReceived = false;

            // Keep trying until we successfully receive an ACK
            while (!ackReceived) {
                String message = "Frame:" + frame;
                byte[] sendData = message.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, ip, 3333);
                
                System.out.println("Sent " + message + "...");
                socket.send(sendPacket);

                try {
                    // Wait for reply
                    byte[] receiveData = new byte[1024];
                    DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                    
                    // This will block for exactly 2 seconds. If nothing comes, it throws SocketTimeoutException
                    socket.receive(receivePacket);

                    String ack = new String(receivePacket.getData(), 0, receivePacket.getLength());
                    
                    if (ack.trim().equals("ACK:" + frame)) {
                        System.out.println("Reply from receiver: Yes (" + ack.trim() + ")");
                        System.out.println("Successfully received.");
                        frame = 1 - frame; // Toggle sequence number (0 becomes 1, 1 becomes 0)
                        ackReceived = true; // Break the retry loop
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("Timeout: 2 seconds passed with no response.");
                    System.out.println("Frame lost. Resending " + message + "...");
                }
            }
        }
        
        socket.close();
        sc.close();
    }
}