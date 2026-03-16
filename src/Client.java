import java.io.*;
import java.net.*;
import java.util.*;


public class Client {
    public static void main(String[] args) throws IOException {

        // socket is our two-way pipe to the server
        Socket socket = new Socket("localhost", 5000);
        System.out.println("Connected to Tincan server!");

        // read incoming text from the server, bytes->readable lines
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // send text to the server, string->bytes down the pipe
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        // thread for listening to incoming messages
        Thread listener = new Thread(new Runnable() {
           public void run() {
               try {
                   String message;

                   while ((message = in.readLine()) != null) {
                       System.out.println(message);
                   }
               } catch (IOException e) {
                   System.out.println("Disconnected from server.");
               }
           }
        });
        listener.start();

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String message = scanner.nextLine();
            out.println(message);
        }

        socket.close();
    }
}
