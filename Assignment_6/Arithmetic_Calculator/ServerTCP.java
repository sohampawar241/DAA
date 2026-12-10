import java.io.*;
import java.net.*;

public class ServerTCP {

    public static void main(String[] args) {
        final int PORT = 3333;

        try {
            ServerSocket ss = new ServerSocket(PORT);
            System.out.println("=================================================");
            System.out.println("       ARITHMETIC CALCULATOR SERVER (TCP)");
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

                System.out.println("Received expression from client: " + input);

                String response = calculate(input.trim());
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

    private static String calculate(String expr) {
        try {
            // Support formats like: "10 + 5", "10+5", "20 / 4", "2 ^ 8"
            // Find operator
            char op = ' ';
            int opIdx = -1;

            // Check for operators: +, -, *, /, %, ^
            for (int i = 0; i < expr.length(); i++) {
                char c = expr.charAt(i);
                if (i > 0 && (c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '^')) {
                    op = c;
                    opIdx = i;
                    break;
                }
            }

            if (opIdx == -1) {
                return "Error: Invalid format. Use format: <num1> <operator> <num2> (Operators: +, -, *, /, %, ^)";
            }

            double num1 = Double.parseDouble(expr.substring(0, opIdx).trim());
            double num2 = Double.parseDouble(expr.substring(opIdx + 1).trim());
            double result = 0;

            switch (op) {
                case '+':
                    result = num1 + num2;
                    break;
                case '-':
                    result = num1 - num2;
                    break;
                case '*':
                    result = num1 * num2;
                    break;
                case '/':
                    if (num2 == 0) {
                        return "Error: Division by zero is undefined!";
                    }
                    result = num1 / num2;
                    break;
                case '%':
                    if (num2 == 0) {
                        return "Error: Modulo by zero is undefined!";
                    }
                    result = num1 % num2;
                    break;
                case '^':
                    result = Math.pow(num1, num2);
                    break;
                default:
                    return "Error: Unsupported operator '" + op + "'";
            }

            // Format clean output: integer if whole number, else float
            if (result == (long) result) {
                return String.valueOf((long) result);
            } else {
                return String.valueOf(result);
            }

        } catch (NumberFormatException e) {
            return "Error: Invalid numbers in expression '" + expr + "'";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
