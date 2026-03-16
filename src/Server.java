import java.io.*;
import java.net.*;
import java.util.*;


public class Server {

    // static allows every thread to see this list
    static HashMap<PrintWriter, ClientInfo> clients = new HashMap<>();
    static String[] usernameColors = {
            "\u001B[36m", //cyan
            "\u001B[35m", //magenta
            "\u001B[33m", //yellow
            "\u001B[34m", //blue
    };
    static final String GREEN = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String RED = "\u001B[31m";
    static final String CYAN = "\u001B[36m";
    static final String RESET = "\u001B[0m";

    public static void main(String[] args) throws IOException {

        // front door
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Tincan server started on port 5000");

        while (true) {
            // blocks here until someone connects, then hands us their socket
            Socket clientSocket = serverSocket.accept();
            System.out.println("A client connected!");

            // grab client output stream and add to broadcast list
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            // hand client off to a new thread so main can loop back to accept()
            Thread thread = new Thread(new ClientHandler(clientSocket));
            thread.start();
        }

    }

    static class ClientInfo {
        String username;
        String room;
        PrintWriter out;
        String color;

        ClientInfo(String username, String room, PrintWriter out, String color) {
            this.username = username;
            this.room = room;
            this.out = out;
            this.color = color;
        }
    }

    static class ClientHandler implements Runnable {

        private Socket socket;
        private String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                // read text from client
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                String color = usernameColors[clients.size() % usernameColors.length];
                out.println("Enter a username:");
                username = in.readLine();
                ClientInfo info = new ClientInfo(username, "general", out, color);
                clients.put(out, info);
                out.print(YELLOW + "Welcome to Tincan! You are currently in #general\n" + RESET);

                for (PrintWriter client : clients.keySet()) client.println(GREEN + username + " has joined!" + RESET);

                String message;

                // blocks waiting for next line, returns null when client disconnects
                while ((message = in.readLine()) != null) {

                    if (message.charAt(0) == '/') {
                        if (message.equals("/who")) {
                            for (ClientInfo client : clients.values()) {
                                out.println(client.color + client.username + RESET + " [" + CYAN + "#" + client.room + RESET + "]");
                            }
                        } else if(message.startsWith("/join ")) {
                            String newRoom = message.substring(6).trim();
                            String oldRoom = info.room;

                            if (newRoom.isEmpty()) {
                                out.println(RED + "Usage: /join roomname" + RESET);
                            } else {
                                // notify old room
                                for (ClientInfo client : clients.values()) {
                                    if (client.room.equals(oldRoom)) {
                                        client.out.println(GREEN + "* " + username + " has left the room." + RESET);
                                    }
                                }

                                info.room = newRoom;
                                out.println(GREEN + "You joined #" + newRoom + RESET);

                                // notify new room
                                for (ClientInfo client : clients.values()) {
                                    if (client.room.equals(newRoom)) {
                                        client.out.println(GREEN + "* A user has joined the room" + RESET);
                                    }
                                }
                            }
                        } else if (message.equals("/rooms")) {
                            HashSet<String> rooms = new HashSet<>();
                            for (ClientInfo client : clients.values()) {
                                rooms.add(client.room);
                            }
                            for (String room : rooms) {
                                out.println(CYAN + "#" + room + RESET);
                            }
                        } else if (message.equals("/quit")) {
                            clients.remove(out);
                            for (PrintWriter client : clients.keySet()) {
                                client.println(GREEN + username + " has disconnected!" + RESET);
                            }
                            System.out.println(username + " disconnected.");
                            socket.close();
                            return;
                        } else {
                            out.println(RED + "Unknown command: " + message + RESET);
                        }
                    } else {
                        System.out.println("[#" + info.room + "] " + username + ": " + message);
                        for (ClientInfo client : clients.values()) {
                            if (client.room.equals(info.room)) {
                                client.out.println(info.color + username + RESET + ": " + message);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("A client disconnected.");
            }
        }
    }
}
