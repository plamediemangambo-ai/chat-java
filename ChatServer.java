import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private final int port;
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("ChatServer listening on port " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler, "client-" + socket.getRemoteSocketAddress()).start();
            }
        }
    }

    private void broadcast(String message, ClientHandler from) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                if (c != from) {
                    c.send(message);
                }
            }
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final BufferedReader in;
        private final PrintWriter out;
        private final String clientId;

        ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            this.clientId = String.valueOf(socket.getRemoteSocketAddress());
        }

        @Override
        public void run() {
            try {
                out.println("Connected to ChatServer. Type messages and press Enter. /quit to leave.");
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equalsIgnoreCase("/quit")) {
                        break;
                    }
                    String msg = "[" + clientId + "] " + line;
                    System.out.println(msg);
                    broadcast(msg, this);
                }
            } catch (IOException ignored) {
                // client disconnected
            } finally {
                clients.remove(this);
                try { socket.close(); } catch (IOException ignored) {}
            }
        }

        void send(String message) {
            out.println(message);
        }
    }

    public static void main(String[] args) {
        int port = 12345;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port, using default 12345");
            }
        }
        try {
            new ChatServer(port).start();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}

