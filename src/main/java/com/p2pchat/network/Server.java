package com.p2pchat.network;

import com.p2pchat.node.Node;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Server component that listens for incoming peer connections.
 * Runs in a separate thread to accept connections while the main thread handles user input.
 */
public class Server implements Runnable {
    
    private final int port;
    private final Node node;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private volatile boolean running;
    
    /**
     * Creates a new Server instance.
     *
     * @param port The port to listen on
     * @param node The node that owns this server
     */
    public Server(int port, Node node) {
        this.port = port;
        this.node = node;
        this.running = false;
    }
    
    /**
     * Starts the server in a new thread.
     *
     * @throws IOException If the server socket cannot be created
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        
        serverThread = new Thread(this, "Server-Thread");
        serverThread.setDaemon(true);
        serverThread.start();
    }
    
    /**
     * Stops the server and closes the server socket.
     */
    public void stop() {
        running = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Error closing server socket: " + e.getMessage());
        }
        
        if (serverThread != null) {
            serverThread.interrupt();
        }
    }
    
    @Override
    public void run() {
        while (running) {
            try {
                // Accept incoming connection
                Socket clientSocket = serverSocket.accept();
                
                // Handle the connection in the node
                node.handleIncomingConnection(clientSocket);
                
            } catch (IOException e) {
                if (running) {
                    System.err.println("[ERROR] Error accepting connection: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Checks if the server is running.
     *
     * @return true if the server is running
     */
    public boolean isRunning() {
        return running;
    }
    
    /**
     * Gets the port the server is listening on.
     *
     * @return The port number
     */
    public int getPort() {
        return port;
    }
}
