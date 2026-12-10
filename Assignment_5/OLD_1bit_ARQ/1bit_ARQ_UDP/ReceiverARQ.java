import java.net.*;
import java.util.Random;

public class ReceiverARQ {
    public static void main(String args[]) throws Exception {
        DatagramSocket socket = new DatagramSocket(3333);
        int expectedFrame = 0; // 1-bit ARQ starts by expecting Frame 0
        Random rand = new Random();

        System.out.println("Receiver is listening on port 3333...");

        while (true) {
            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            String data = new String(receivePacket.getData(), 0, receivePacket.getLength());
            InetAddress ip = receivePacket.getAddress();
            int port = receivePacket.getPort();

            System.out.println("Received: " + data);

            // SIMULATION: 30% chance to intentionally ignore the frame to test the Sender's 2-second timeout
            if (rand.nextInt(10) < 3) {
                System.out.println("[!] Simulating network loss. Ignoring frame...");
                continue; 
            }

            // Parse the frame and send ACK
            String[] parts = data.split(":");
            if (parts.length == 2 && parts[0].equals("Frame")) {
                int receivedFrame = Integer.parseInt(parts[1].trim());

                // If it's the frame we expected, toggle the expectation to the next bit (0 -> 1 or 1 -> 0)
                if (receivedFrame == expectedFrame) {
                    expectedFrame = 1 - expectedFrame; 
                }

                String ackMessage = "ACK:" + receivedFrame;
                byte[] sendData = ackMessage.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, ip, port);
                
                System.out.println("Sending reply: " + ackMessage);
                socket.send(sendPacket);
                System.out.println("---------------------------------");
            }
        }
    }
}