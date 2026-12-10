import java.io.*;
import java.net.*;

public class ServerTCP {

    public static void main(String[] args) {
        final int PORT = 3333;

        try {
            ServerSocket ss = new ServerSocket(PORT);
            System.out.println("=================================================");
            System.out.println("      TRIGONOMETRIC CALCULATOR SERVER (TCP)");
            System.out.println("=================================================");
            System.out.println("Server listening on port " + PORT + "...");
            System.out.println("Waiting for client connection...\n");

            Socket s = ss.accept();
            System.out.println("Client connected from: " + s.getInetAddress() + "\n");

            DataInputStream din = new DataInputStream(s.getInputStream());
            DataOutputStream dout = new DataOutputStream(s.getOutputStream());

            while (true) {
                String input = din.readUTF();

                if (input == null || input.trim().equalsIgnoreCase("stop")) {
                    System.out.println("\nClient requested termination ('stop'). Closing connection...");
                    break;
                }

                System.out.println("Received request from client: " + input);

                String response = calculateTrig(input.trim());
                System.out.println("Sending result to client: " + response + "\n");

                dout.writeUTF(response);
                dout.flush();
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

    private static String calculateTrig(String input) {
        try {
            // Expected formats: "sin 30", "cos 45", "tan 60 deg", "sin 1.57 rad", "sin(30)"
            String cleaned = input.replace("(", " ").replace(")", "").trim();
            String[] parts = cleaned.split("\\s+");

            if (parts.length < 2) {
                return "Error: Invalid format. Use: <function> <angle> [deg/rad] (e.g., 'sin 30', 'cos 45', 'tan 60 deg')";
            }

            String func = parts[0].toLowerCase();
            double angle = Double.parseDouble(parts[1]);
            boolean isRadians = false;

            if (parts.length >= 3 && parts[2].equalsIgnoreCase("rad")) {
                isRadians = true;
            }

            double rad = isRadians ? angle : Math.toRadians(angle);
            double result = 0;

            // Normalize angle for degree checks
            double deg = isRadians ? Math.toDegrees(angle) : angle;
            double normalizedDeg = ((deg % 360) + 360) % 360;

            switch (func) {
                case "sin":
                    result = Math.sin(rad);
                    break;

                case "cos":
                    result = Math.cos(rad);
                    break;

                case "tan":
                    if (Math.abs(normalizedDeg - 90) < 1e-6 || Math.abs(normalizedDeg - 270) < 1e-6) {
                        return "Undefined (tan " + angle + "° tends to infinity)";
                    }
                    result = Math.tan(rad);
                    break;

                case "cot":
                    if (Math.abs(normalizedDeg - 0) < 1e-6 || Math.abs(normalizedDeg - 180) < 1e-6 || Math.abs(normalizedDeg - 360) < 1e-6) {
                        return "Undefined (cot " + angle + "° is undefined)";
                    }
                    result = 1.0 / Math.tan(rad);
                    break;

                case "sec":
                    if (Math.abs(normalizedDeg - 90) < 1e-6 || Math.abs(normalizedDeg - 270) < 1e-6) {
                        return "Undefined (sec " + angle + "° is undefined)";
                    }
                    result = 1.0 / Math.cos(rad);
                    break;

                case "cosec":
                case "csc":
                    if (Math.abs(normalizedDeg - 0) < 1e-6 || Math.abs(normalizedDeg - 180) < 1e-6 || Math.abs(normalizedDeg - 360) < 1e-6) {
                        return "Undefined (cosec " + angle + "° is undefined)";
                    }
                    result = 1.0 / Math.sin(rad);
                    break;

                default:
                    return "Error: Unknown trigonometric function '" + func + "'. Supported: sin, cos, tan, cot, sec, cosec";
            }

            // Clean up floating point approximations near 0 or 1
            if (Math.abs(result) < 1e-12) {
                result = 0.0;
            } else if (Math.abs(result - 1.0) < 1e-12) {
                result = 1.0;
            } else if (Math.abs(result + 1.0) < 1e-12) {
                result = -1.0;
            }

            // Format to 6 decimal places or integer if whole
            if (result == (long) result) {
                return String.valueOf((long) result);
            } else {
                return String.format("%.6f", result);
            }

        } catch (NumberFormatException e) {
            return "Error: Invalid angle value in '" + input + "'";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
