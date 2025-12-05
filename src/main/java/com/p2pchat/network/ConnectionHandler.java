package com.p2pchat.network;

import com.p2pchat.message.Message;
import com.p2pchat.message.MessageType;
import com.p2pchat.node.Node;
import com.p2pchat.node.NodeInfo;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Handles communication with a single connected peer.
 * Manages both sending and receiving messages through the socket connection.
 */
public class ConnectionHandler implements Runnable {
    
    private final Socket socket;
    private final Node node;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread receiverThread;
    private volatile boolean running;
    private String peerId;
    private NodeInfo peerInfo;
    
    /**
     * Creates a new ConnectionHandler for a socket connection.
     *
     * @param socket The socket connection to the peer
     * @param node The local node
     */
    public ConnectionHandler(Socket socket, Node node) {
        this.socket = socket;
        this.node = node;
        this.running = false;
        this.peerId = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
    }
    
    /**
     * Starts the connection handler in a new thread.
     */
    public void start() {
        try {
            // Create streams - output first to avoid deadlock
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            
            running = true;
            
            receiverThread = new Thread(this, "Connection-" + peerId);
            receiverThread.setDaemon(true);
            receiverThread.start();
            
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to start connection handler: " + e.getMessage());
            close();
        }
    }
    
    @Override
    public void run() {
        while (running) {
            try {
                // Read incoming message
                Object obj = in.readObject();
                
                if (obj instanceof Message) {
                    Message message = (Message) obj;
                    
                    // Update peer info from any message
                    if (message.getType() == MessageType.HANDSHAKE || 
                        message.getType() == MessageType.HANDSHAKE_ACK) {
                        peerInfo = message.getSender();
                        peerId = peerInfo.getId();
                    }
                    
                    // Let the node handle the message
                    node.handleMessage(message, this);
                }
                
            } catch (IOException e) {
                if (running) {
                    // Connection lost
                    running = false;
                    node.onConnectionLost(this, peerId);
                }
            } catch (ClassNotFoundException e) {
                System.err.println("[ERROR] Unknown message type received: " + e.getMessage());
            }
        }
    }
    
    /**
     * Sends a message to the connected peer.
     *
     * @param message The message to send
     */
    public synchronized void send(Object message) {
        if (!running || out == null) {
            return;
        }
        
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            if (running) {
                System.err.println("[ERROR] Failed to send message: " + e.getMessage());
                close();
            }
        }
    }
    
    /**
     * Closes the connection.
     */
    public void close() {
        running = false;
        
        try {
            if (in != null) in.close();
        } catch (IOException e) {
            // Ignore
        }
        
        try {
            if (out != null) out.close();
        } catch (IOException e) {
            // Ignore
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Ignore
        }
        
        if (receiverThread != null) {
            receiverThread.interrupt();
        }
    }
    
    /**
     * Checks if the connection is still active.
     *
     * @return true if the connection is active
     */
    public boolean isConnected() {
        return running && socket != null && socket.isConnected() && !socket.isClosed();
    }
    
    /**
     * Gets the peer's identifier.
     *
     * @return The peer ID (ip:port)
     */
    public String getPeerId() {
        return peerId;
    }
    
    /**
     * Gets the peer's node information.
     *
     * @return The peer's NodeInfo, or null if not yet received
     */
    public NodeInfo getPeerInfo() {
        return peerInfo;
    }
    
    /**
     * Gets the socket for this connection.
     *
     * @return The socket
     */
    public Socket getSocket() {
        return socket;
    }
}
