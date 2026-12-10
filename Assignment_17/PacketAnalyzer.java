import java.nio.ByteBuffer;

public class PacketAnalyzer {

    public static void main(String[] args) {
        String hexFrame;

        // Check if the user passed a packet string via the terminal
        if (args.length > 0) {
            hexFrame = args[0].replaceAll("[\\s+:]", "");
            System.out.println("Analyzing packet provided from terminal input...");
        } else {
            // Fallback default sample if run empty
            hexFrame = "000c296bf423000c293cf21108004500002b0001000040117cc47f0000017f000001138913890017aaaa48454c4c4f";
            System.out.println("No terminal argument detected. Analyzing default sample packet...");
        }

        try {
            byte[] packet = hexStringToByteArray(hexFrame);
            parsePacket(packet);
        } catch (Exception e) {
            System.out.println("Error parsing packet frame. Ensure your hex string is a valid sequence.");
            e.printStackTrace();
        }
    }

    private static void parsePacket(byte[] packet) {
        System.out.println("\n=============================================");
        System.out.println("        WIRESHARK PACKET ANALYSIS REPORT     ");
        System.out.println("=============================================");

        int offset = 0;

        // 1. DATA LINK LAYER: ETHERNET II
        System.out.println("\n ETHERNET II LAYER DETAILS");
        String destMac = getMacAddress(packet, offset);
        String srcMac = getMacAddress(packet, offset + 6);
        int etherType = ((packet[offset + 12] & 0xFF) << 8) | (packet[offset + 13] & 0xFF);
       
        System.out.println(" -> Destination MAC : " + destMac);
        System.out.println(" -> Source MAC      : " + srcMac);
        System.out.printf(" -> EtherType       : 0x%04X ", etherType);
       
        offset += 14; // Move past standard 14-byte Ethernet header

        // Dynamic VLAN check (0x8100)
        if (etherType == 0x8100) {
            System.out.println("(802.1Q VLAN Tagged)");
            // Read the inner actual EtherType located after the 4-byte VLAN tag
            etherType = ((packet[offset + 2] & 0xFF) << 8) | (packet[offset + 3] & 0xFF);
            System.out.printf(" -> Real EtherType  : 0x%04X ", etherType);
            offset += 4; // Advance pointer over the 4-byte VLAN tag safely
        }

        if (etherType == 0x0800) {
            System.out.println("(IPv4 Protocol)");
            parseIPv4(packet, offset);
        } else if (etherType == 0x86DD) {
            System.out.println("(IPv6 Protocol)");
            parseIPv6(packet, offset);
        } else {
            System.out.println("(Other / Unsupported Protocol Layer)");
        }
        System.out.println("=============================================\n");
    }

    private static void parseIPv4(byte[] packet, int offset) {
        System.out.println("\n INTERNET PROTOCOL (IP) LAYER DETAILS");
        int version = (packet[offset] >> 4) & 0x0F;
        int ipHeaderLength = (packet[offset] & 0x0F) * 4;
        int totalLength = ((packet[offset + 2] & 0xFF) << 8) | (packet[offset + 3] & 0xFF);
        int ttl = packet[offset + 8] & 0xFF;
        int protocol = packet[offset + 9] & 0xFF;
       
        String srcIp = getIpAddressv4(packet, offset + 12);
        String destIp = getIpAddressv4(packet, offset + 16);

        System.out.println(" -> IP Version      : IPv" + version);
        System.out.println(" -> Header Length   : " + ipHeaderLength + " bytes");
        System.out.println(" -> Total Length    : " + totalLength + " bytes");
        System.out.println(" -> Time To Live    : " + ttl);
        System.out.print(" -> Next Protocol   : " + protocol + " ");
       
        if (protocol == 6) System.out.println("(TCP)");
        else if (protocol == 17) System.out.println("(UDP)");
        else System.out.println("(Other)");
       
        System.out.println(" -> Source IP       : " + srcIp);
        System.out.println(" -> Destination IP  : " + destIp);
       
        parseTransportLayer(packet, offset + ipHeaderLength, protocol);
    }

    private static void parseIPv6(byte[] packet, int offset) {
        System.out.println("\n INTERNET PROTOCOL (IP) LAYER DETAILS");
        int version = (packet[offset] >> 4) & 0x0F;
        int payloadLength = ((packet[offset + 4] & 0xFF) << 8) | (packet[offset + 5] & 0xFF);
        int nextHeader = packet[offset + 6] & 0xFF;
        int hopLimit = packet[offset + 7] & 0xFF;

        String srcIp = getIpAddressv6(packet, offset + 8);
        String destIp = getIpAddressv6(packet, offset + 24);

        System.out.println(" -> IP Version      : IPv" + version);
        System.out.println(" -> Payload Length  : " + payloadLength + " bytes");
        System.out.print(" -> Next Header     : " + nextHeader + " ");
        if (nextHeader == 6) System.out.println("(TCP)");
        else if (nextHeader == 17) System.out.println("(UDP)");
        else System.out.println("(Other)");
       
        System.out.println(" -> Hop Limit       : " + hopLimit);
        System.out.println(" -> Source IP       : " + srcIp);
        System.out.println(" -> Destination IP  : " + destIp);

        parseTransportLayer(packet, offset + 40, nextHeader);
    }

    private static void parseTransportLayer(byte[] packet, int offset, int protocol) {
        if (protocol == 17) {
            System.out.println("\n[3 & 4] USER DATAGRAM PROTOCOL (UDP) LAYER DETAILS");
            int srcPort = ((packet[offset] & 0xFF) << 8) | (packet[offset + 1] & 0xFF);
            int destPort = ((packet[offset + 2] & 0xFF) << 8) | (packet[offset + 3] & 0xFF);
            int udpLength = ((packet[offset + 4] & 0xFF) << 8) | (packet[offset + 5] & 0xFF);
           
            System.out.println(" -> Source Port     : " + srcPort);
            System.out.println(" -> Destination Port: " + destPort);
            System.out.println(" -> UDP Length      : " + udpLength + " bytes");
           
        } else if (protocol == 6) {
            System.out.println("\n[3 & 4] TRANSMISSION CONTROL PROTOCOL (TCP) LAYER DETAILS");
            int srcPort = ((packet[offset] & 0xFF) << 8) | (packet[offset + 1] & 0xFF);
            int destPort = ((packet[offset + 2] & 0xFF) << 8) | (packet[offset + 3] & 0xFF);
            long seqNumber = ByteBuffer.wrap(packet, offset + 4, 4).getInt() & 0xFFFFFFFFL;
            long ackNumber = ByteBuffer.wrap(packet, offset + 8, 4).getInt() & 0xFFFFFFFFL;
            int tcpHeaderLength = ((packet[offset + 12] >> 4) & 0x0F) * 4;
           
            System.out.println(" -> Source Port     : " + srcPort);
            System.out.println(" -> Destination Port: " + destPort);
            System.out.println(" -> Sequence Number : " + seqNumber);
            System.out.println(" -> Ack Number      : " + ackNumber);
            System.out.println(" -> Header Length   : " + tcpHeaderLength + " bytes");
        }
    }

    private static String getIpAddressv4(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFF) + "." + (bytes[offset + 1] & 0xFF) + "." +
               (bytes[offset + 2] & 0xFF) + "." + (bytes[offset + 3] & 0xFF);
    }

    private static String getIpAddressv6(byte[] bytes, int offset) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i += 2) {
            int b1 = bytes[offset + i] & 0xFF;
            int b2 = bytes[offset + i + 1] & 0xFF;
            sb.append(String.format("%02x%02x", b1, b2));
            if (i < 14) sb.append(":");
        }
        return sb.toString();
    }

    private static String getMacAddress(byte[] bytes, int offset) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(String.format("%02x", bytes[offset + i]));
            if (i < 5) sb.append(":");
        }
        return sb.toString();
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}
