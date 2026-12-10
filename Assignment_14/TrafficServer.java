import java.io.*;
import java.net.*;

public class TrafficServer {
    private static final int TCP_PORT = 65432;
    private static final int UDP_PORT = 65433;

    public static void main(String[] args) {
        System.out.println("[Server] Initializing background listener sockets...");

        // 1. Thread for TCP Server Engine
        Thread tcpEngine = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
                System.out.println("[Server] TCP Socket bound to port " + TCP_PORT + ". Awaiting handshake...");
                Socket connectionSocket = serverSocket.accept(); // Blocks until client connects
               
                BufferedReader inputReader = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));
                inputReader.readLine(); // Process incoming stream payload
                connectionSocket.close();
                System.out.println("[Server] TCP transaction completed successfully.");
            } catch (IOException e) {
                System.err.println("TCP Server Exception: " + e.getMessage());
            }
        });
        tcpEngine.start();

        // 2. Thread for UDP Server Engine
        Thread udpEngine = new Thread(() -> {
            try (DatagramSocket udpSocket = new DatagramSocket(UDP_PORT)) {
                System.out.println("[Server] UDP Socket bound to port " + UDP_PORT + ". Awaiting datagram...");
                byte[] incomingBuffer = new byte[1024];
                DatagramPacket incomingPacket = new DatagramPacket(incomingBuffer, incomingBuffer.length);
                udpSocket.receive(incomingPacket); // Blocks until a packet arrives
                System.out.println("[Server] UDP packet received cleanly.");
            } catch (IOException e) {
                System.err.println("UDP Server Exception: " + e.getMessage());
            }
        });
        udpEngine.start();
    }
}

