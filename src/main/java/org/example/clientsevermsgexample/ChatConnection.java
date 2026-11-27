package org.example.clientsevermsgexample;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Handles the socket side of the chat for both users.
 *
 * - User 2 (server) calls {@link #startServer}: opens a ServerSocket on localhost
 *   and waits for User 1 to connect.
 * - User 1 (client) calls {@link #connectToServer}: connects to localhost.
 *
 * After the connection is made, a background thread keeps reading incoming
 * messages and hands each one to {@code onMessage}, so both sides can send
 * and receive at any time (real-time, full duplex).
 */
public class ChatConnection {

    public static final int PORT = 1234;

    private ServerSocket serverSocket;
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private volatile boolean running = true;

    private final Consumer<String> onMessage; // called when a chat message arrives
    private final Consumer<String> onStatus;  // called for status updates (connected, errors...)

    public ChatConnection(Consumer<String> onMessage, Consumer<String> onStatus) {
        this.onMessage = onMessage;
        this.onStatus = onStatus;
    }

    /** User 2: start listening on localhost and wait for a client (runs in background). */
    public void startServer() {
        Thread t = new Thread(() -> {
            try {
                // Bind to the loopback address only -> localhost only
                serverSocket = new ServerSocket(PORT, 1, InetAddress.getLoopbackAddress());
                onStatus.accept("Waiting for User 1 on localhost:" + PORT + " ...");
                Socket s = serverSocket.accept();
                setUp(s);
                onStatus.accept("User 1 connected!");
                listen();
            } catch (IOException e) {
                if (running) onStatus.accept("Server error: " + e.getMessage());
            }
        }, "chat-server");
        t.setDaemon(true);
        t.start();
    }

    /** User 1: connect to the server on localhost, retrying until User 2 is up. */
    public void connectToServer() {
        Thread t = new Thread(() -> {
            boolean waitingShown = false;
            while (running) {
                try {
                    Socket s = new Socket(InetAddress.getLoopbackAddress(), PORT);
                    setUp(s);
                    onStatus.accept("Connected to User 2!");
                    listen();
                    return;
                } catch (IOException e) {
                    if (!waitingShown) {
                        onStatus.accept("User 2 not online yet, retrying...");
                        waitingShown = true;
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        return;
                    }
                }
            }
        }, "chat-client");
        t.setDaemon(true);
        t.start();
    }

    private void setUp(Socket s) throws IOException {
        socket = s;
        in = new DataInputStream(s.getInputStream());
        out = new DataOutputStream(s.getOutputStream());
    }

    /** Keep reading messages until the connection closes. */
    private void listen() {
        try {
            while (running) {
                String msg = in.readUTF();
                onMessage.accept(msg);
            }
        } catch (IOException e) {
            if (running) onStatus.accept("The other user disconnected.");
        } finally {
            close();
        }
    }

    public boolean isConnected() {
        return out != null && socket != null && !socket.isClosed();
    }

    /** Send a message to the other user. Returns false if not connected. */
    public synchronized boolean send(String msg) {
        if (!isConnected()) return false;
        try {
            out.writeUTF(msg);
            out.flush();
            return true;
        } catch (IOException e) {
            onStatus.accept("Send failed: " + e.getMessage());
            return false;
        }
    }

    /** Close everything (called when a chat window is closed). */
    public void close() {
        running = false;
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) { }
    }
}
