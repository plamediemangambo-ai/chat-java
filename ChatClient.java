import java.io.*;
import java.net.*;

public class ChatClient {
    private final String host;
    private final int port;

    public ChatClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOut = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
             BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connected to " + host + ":" + port);

            Thread printer = new Thread(() -> {
                try {
                    String line;
                    while ((line = serverIn.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException ignored) {
                }
            }, "server-printer");
            printer.setDaemon(true);
            printer.start();

            String line;
            while (true) {
                line = userIn.readLine();
                if (line == null) break;
                if (line.equalsIgnoreCase("/quit")) {
                    serverOut.println("/quit");
                    break;
                }
                serverOut.println(line);
            }
        }
    }

    public static void main(String[] args) {
        String host = "localhost";
        int port = 12345;

        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try { port = Integer.parseInt(args[1]); }
            catch (NumberFormatException e) {
                System.out.println("Invalid port, using default 12345");
            }
        }

        try {
            new ChatClient(host, port).start();
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}

