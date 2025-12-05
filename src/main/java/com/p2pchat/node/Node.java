package com.p2pchat.node;

import com.p2pchat.message.Message;
import com.p2pchat.message.MessageHistory;
import com.p2pchat.message.MessageType;
import com.p2pchat.network.Client;
import com.p2pchat.network.ConnectionHandler;
import com.p2pchat.network.Server;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Main node class representing a user in the P2P chat network.
 * Handles both incoming and outgoing connections.
 */
public class Node {
    
    private final String username;
    private final int port;
    private final NodeInfo nodeInfo;
    private final PeerManager peerManager;
    private final MessageHistory messageHistory;
    private Server server;
    private boolean running;
    
    /**
     * Creates a new Node instance.
     *
     * @param username The username for this node
     * @param port The port to listen on
     */
    public Node(String username, int port) throws IOException {
        this.username = username;
        this.port = port;
        this.peerManager = new PeerManager();
        this.messageHistory = new MessageHistory();
        this.running = false;
        
        // Get local IP address
        String localIp = InetAddress.getLocalHost().getHostAddress();
        this.nodeInfo = new NodeInfo(localIp, port, username);
    }
    
    /**
     * Starts the node's server to listen for incoming connections.
     */
    public void start() throws IOException {
        if (running) {
            System.out.println("[WARN] Node is already running");
            return;
        }
        
        server = new Server(port, this);
        server.start();
        running = true;
        
        System.out.println("[INFO] Node started: " + nodeInfo);
        System.out.println("[INFO] Listening for connections on port " + port);
    }
    
    /**
     * Stops the node and disconnects all peers.
     */
    public void stop() {
        if (!running) {
            return;
        }
        
        running = false;
        
        // Send disconnect message to all peers
        Message disconnectMsg = new Message(
            MessageType.DISCONNECT,
            nodeInfo,
            "User " + username + " has left the chat"
        );
        peerManager.broadcast(disconnectMsg);
        
        // Disconnect all peers
        peerManager.disconnectAll();
        
        // Stop the server
        if (server != null) {
            server.stop();
        }
        
        System.out.println("[INFO] Node stopped");
    }
    
    /**
     * Connects to a peer node.
     *
     * @param ip The IP address of the peer
     * @param peerPort The port of the peer
     * @return true if connection was successful
     */
    public boolean connectToPeer(String ip, int peerPort) {
        String peerId = ip + ":" + peerPort;
        
        // Check if already connected
        if (peerManager.isPeerConnected(peerId)) {
            System.out.println("[WARN] Already connected to " + peerId);
            return false;
        }
        
        // Check if trying to connect to self
        if (ip.equals(nodeInfo.getIpAddress()) && peerPort == port) {
            System.out.println("[WARN] Cannot connect to yourself");
            return false;
        }
        
        try {
            Socket socket = Client.connect(ip, peerPort);
            ConnectionHandler handler = new ConnectionHandler(socket, this);
            handler.start();
            
            // Send handshake
            Message handshake = new Message(MessageType.HANDSHAKE, nodeInfo, "");
            handler.send(handshake);
            
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] Failed to connect to " + peerId + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Handles an incoming connection from another peer.
     *
     * @param socket The socket for the incoming connection
     */
    public void handleIncomingConnection(Socket socket) {
        ConnectionHandler handler = new ConnectionHandler(socket, this);
        handler.start();
    }
    
    /**
     * Handles a received message from a peer.
     *
     * @param message The received message
     * @param handler The connection handler that received the message
     */
    public void handleMessage(Message message, ConnectionHandler handler) {
        switch (message.getType()) {
            case HANDSHAKE:
                handleHandshake(message, handler);
                break;
            case HANDSHAKE_ACK:
                handleHandshakeAck(message, handler);
                break;
            case CHAT:
                handleChatMessage(message);
                break;
            case DISCONNECT:
                handleDisconnect(message, handler);
                break;
            case PEER_LIST:
                // Future enhancement: share peer list
                break;
            default:
                System.out.println("[WARN] Unknown message type: " + message.getType());
        }
    }
    
    /**
     * Handles a handshake message from a new peer.
     */
    private void handleHandshake(Message message, ConnectionHandler handler) {
        NodeInfo peerInfo = message.getSender();
        
        // Add peer to our list
        peerManager.addPeer(peerInfo, handler);
        
        System.out.println("[INFO] " + peerInfo.getUsername() + " connected from " + peerInfo.getId());
        
        // Send handshake response so the other side knows we received it
        Message response = new Message(MessageType.HANDSHAKE_ACK, nodeInfo, "");
        handler.send(response);
    }
    
    /**
     * Handles a handshake acknowledgment - adds the peer who accepted our connection.
     */
    private void handleHandshakeAck(Message message, ConnectionHandler handler) {
        NodeInfo peerInfo = message.getSender();
        
        // Add peer to our list (this is the response to our connection request)
        peerManager.addPeer(peerInfo, handler);
        
        System.out.println("[INFO] Connected to " + peerInfo.getUsername() + " at " + peerInfo.getId());
    }
    
    /**
     * Handles a chat message.
     */
    private void handleChatMessage(Message message) {
        // Add to history
        messageHistory.addMessage(message);
        
        // Display message
        System.out.println("[" + message.getSender().getUsername() + "]: " + message.getContent());
    }
    
    /**
     * Handles a disconnect message.
     */
    private void handleDisconnect(Message message, ConnectionHandler handler) {
        NodeInfo peerInfo = message.getSender();
        String peerId = peerInfo.getId();
        
        System.out.println("[INFO] " + peerInfo.getUsername() + " disconnected");
        peerManager.removePeer(peerId);
    }
    
    /**
     * Called when a connection is lost.
     */
    public void onConnectionLost(ConnectionHandler handler, String peerId) {
        NodeInfo info = peerManager.getPeerInfo(peerId);
        if (info != null) {
            System.out.println("[INFO] Lost connection to " + info.getUsername());
        }
        peerManager.removePeer(peerId);
    }
    
    /**
     * Sends a chat message to all connected peers.
     *
     * @param content The message content
     */
    public void sendMessage(String content) {
        Message message = new Message(MessageType.CHAT, nodeInfo, content);
        
        // Add to our own history
        messageHistory.addMessage(message);
        
        // Broadcast to all peers
        peerManager.broadcast(message);
        
        // Display our own message
        System.out.println("[" + username + "]: " + content);
    }
    
    /**
     * Disconnects from a specific peer.
     *
     * @param peerId The peer's identifier (ip:port)
     */
    public void disconnectPeer(String peerId) {
        if (!peerManager.isPeerConnected(peerId)) {
            System.out.println("[WARN] Not connected to " + peerId);
            return;
        }
        
        // Send disconnect message
        ConnectionHandler handler = peerManager.getPeer(peerId);
        if (handler != null) {
            Message disconnectMsg = new Message(
                MessageType.DISCONNECT,
                nodeInfo,
                "Disconnecting"
            );
            handler.send(disconnectMsg);
        }
        
        peerManager.removePeer(peerId);
    }
    
    // Getters
    
    public String getUsername() {
        return username;
    }
    
    public int getPort() {
        return port;
    }
    
    public NodeInfo getNodeInfo() {
        return nodeInfo;
    }
    
    public PeerManager getPeerManager() {
        return peerManager;
    }
    
    public MessageHistory getMessageHistory() {
        return messageHistory;
    }
    
    public boolean isRunning() {
        return running;
    }
}
