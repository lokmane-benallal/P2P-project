package com.p2pchat.node;

import com.p2pchat.network.ConnectionHandler;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the list of connected peers in the P2P network.
 * Thread-safe implementation using ConcurrentHashMap.
 */
public class PeerManager {
    
    // Map of peer ID (ip:port) to connection handler
    private final Map<String, ConnectionHandler> peers;
    
    // Map of peer ID to node info
    private final Map<String, NodeInfo> peerInfo;
    
    public PeerManager() {
        this.peers = new ConcurrentHashMap<>();
        this.peerInfo = new ConcurrentHashMap<>();
    }
    
    /**
     * Adds a new peer connection.
     *
     * @param nodeInfo The peer's node information
     * @param handler The connection handler for this peer
     */
    public void addPeer(NodeInfo nodeInfo, ConnectionHandler handler) {
        String peerId = nodeInfo.getId();
        boolean isNew = !peers.containsKey(peerId);
        
        // Update handler (always use the latest handler for this peer)
        peers.put(peerId, handler);
        peerInfo.put(peerId, nodeInfo);
        
        // Only print message for new peers
        if (isNew) {
            System.out.println("[INFO] Peer added: " + nodeInfo);
        }
    }
    
    /**
     * Updates the handler for an existing peer.
     *
     * @param peerId The peer's identifier
     * @param handler The new connection handler
     */
    public void updateHandler(String peerId, ConnectionHandler handler) {
        if (peers.containsKey(peerId)) {
            peers.put(peerId, handler);
        }
    }
    
    /**
     * Removes a peer connection.
     *
     * @param peerId The peer's identifier (ip:port)
     */
    public void removePeer(String peerId) {
        ConnectionHandler handler = peers.remove(peerId);
        NodeInfo info = peerInfo.remove(peerId);
        
        if (handler != null) {
            handler.close();
        }
        
        if (info != null) {
            System.out.println("[INFO] Peer removed: " + info);
        }
    }
    
    /**
     * Gets a peer's connection handler.
     *
     * @param peerId The peer's identifier (ip:port)
     * @return The connection handler, or null if not found
     */
    public ConnectionHandler getPeer(String peerId) {
        return peers.get(peerId);
    }
    
    /**
     * Gets a peer's node information.
     *
     * @param peerId The peer's identifier (ip:port)
     * @return The node info, or null if not found
     */
    public NodeInfo getPeerInfo(String peerId) {
        return peerInfo.get(peerId);
    }
    
    /**
     * Checks if a peer is connected.
     *
     * @param peerId The peer's identifier (ip:port)
     * @return true if the peer is connected
     */
    public boolean isPeerConnected(String peerId) {
        return peers.containsKey(peerId);
    }
    
    /**
     * Gets all connected peer handlers.
     *
     * @return Collection of all connection handlers
     */
    public Collection<ConnectionHandler> getAllPeers() {
        return peers.values();
    }
    
    /**
     * Gets all connected peer information.
     *
     * @return Collection of all node info objects
     */
    public Collection<NodeInfo> getAllPeerInfo() {
        return peerInfo.values();
    }
    
    /**
     * Gets the number of connected peers.
     *
     * @return The peer count
     */
    public int getPeerCount() {
        return peers.size();
    }
    
    /**
     * Disconnects all peers.
     */
    public void disconnectAll() {
        for (ConnectionHandler handler : peers.values()) {
            handler.close();
        }
        peers.clear();
        peerInfo.clear();
        System.out.println("[INFO] All peers disconnected");
    }
    
    /**
     * Broadcasts a message to all connected peers.
     *
     * @param message The message to broadcast
     */
    public void broadcast(Object message) {
        for (ConnectionHandler handler : peers.values()) {
            handler.send(message);
        }
    }
}
