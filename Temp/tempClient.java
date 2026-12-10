import java.net.*;
import java.io.*;

public class tempClient {
    public static void main(String args[]) throws Exception{
        Socket s = new Socket("127.0.0.1",3333);

        DataInputStream din = new DataInputStream(s.getInputStream());
        DataOutputStream dout = new DataOutputStream(s.getOutputStream());
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        while (true){
            String str = br.readLine();
            dout.writeUTF(str);
            dout.flush();

            String reply = din.readUTF();
            System.out.println("Server says" + reply);
        }

        s.close();     

    }
}
