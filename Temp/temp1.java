import java.net.*;
import java.io.*;

public class temp1{
    public static void main(String args[]){
        System.out.println("Hello World");
        
        try(Socket s= new  Socket("Localhost",8000)){
            System.out.println("Connected");

    }catch(IOException e){
        System.out.println(e.getMessage());
    }
}

// Class	        Purpose
// InputStream	    Read raw bytes
// OutputStream	    Write raw bytes
// FileInputStream	Read bytes from a file
// FileOutputStream	Write bytes into a file
// InputStreamReader	Decode bytes into characters
// BufferedReader	Efficiently read characters and lines
// PrintWriter	    Write formatted text
// DataInputStream	Read structured Java primitive values
// DataOutputStream	Write structured Java primitive values