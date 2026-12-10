import java.net.*;
import java.io.*;

public class tempServer{
    public static void main(String[] args) throws Exception{
        System.out.println("Hello There...!");

        ServerSocket ss = new ServerSocket(8000);
        System.out.println("Server is listening on port 8000...");
        Socket s = ss.accept();
        System.out.println("Client connected...");

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        String str = "";
        while (!str.equals("stop")){
            str = din.readUTF();
            System.out.println("Client says: " + str);
            str = br.readLine();
            dout.writeUTF(str);
            dout.flush();
        }

        s.close();
        ss.close();
    }
}