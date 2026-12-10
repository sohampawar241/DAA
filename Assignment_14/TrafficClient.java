import java.io.*;
import java.net.*;

public class TrafficClient {
    private static final String TARGET_HOST = "127.0.0.1"; // Loopback Target IP
    private static final int TCP_TARGET_PORT = 65432;
    private static final int UDP_TARGET_PORT = 65433;

    public static void main(String[] args) {
        System.out.println("[Client] Initializing packet generation sequence...");
        try {
            // STEP A: Fire TCP Connection Packets
            System.out.println("[Client] Establishing connection stream to port " + TCP_TARGET_PORT);
            try (Socket tcpSocket = new Socket(TARGET_HOST, TCP_TARGET_PORT);
                 PrintWriter nativeWriter = new PrintWriter(tcpSocket.getOutputStream(), true)) {
                nativeWriter.println("ANALYSIS_OF_TCP_PACKET_FORMAT");
            }

            // Standardize timing separation between protocols
            Thread.sleep(800);

            // STEP B: Fire UDP Connectionless Datagram Packets
            System.out.println("[Client] Dispatching datagram envelope to port " + UDP_TARGET_PORT);
            try (DatagramSocket udpSocket = new DatagramSocket()) {
                String dynamicPayload = "ANALYSIS_OF_UDP_PACKET_FORMAT";
                byte[] rawPayloadBytes = dynamicPayload.getBytes();
                InetAddress destinationIP = InetAddress.getByName(TARGET_HOST);
               
                DatagramPacket outboundPacket = new DatagramPacket(
                    rawPayloadBytes, rawPayloadBytes.length, destinationIP, UDP_TARGET_PORT
                );
                udpSocket.send(outboundPacket);
            }

            System.out.println("[Client] Traffic generation pipeline completed execution.");
        } catch (Exception exception) {
            System.err.println("Client Execution Failure: " + exception.getMessage());
        }
    }
}
