package com.p2pchat.node;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents information about a node in the P2P network.
 * Contains the node's IP address, port, and username.
 */
public class NodeInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String ipAddress;
    private final int port;
    private final String username;
    private final long timestamp;
    
    /**
     * Creates a new NodeInfo instance.
     *
     * @param ipAddress The IP address of the node
     * @param port The port number the node is listening on
     * @param username The username of the node's user
     */
    public NodeInfo(String ipAddress, int port, String username) {
        this.ipAddress = ipAddress;
        this.port = port;
        this.username = username;
        this.timestamp = System.currentTimeMillis();
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public int getPort() {
        return port;
    }
    
    public String getUsername() {
        return username;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns a unique identifier for this node.
     *
     * @return String in format "ip:port"
     */
    public String getId() {
        return ipAddress + ":" + port;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NodeInfo nodeInfo = (NodeInfo) o;
        return port == nodeInfo.port && 
               Objects.equals(ipAddress, nodeInfo.ipAddress);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(ipAddress, port);
    }
    
    @Override
    public String toString() {
        return username + " (" + ipAddress + ":" + port + ")";
    }
}
