package com.p2pchat.message;

/**
 * Enum representing different types of messages in the P2P chat system.
 */
public enum MessageType {
    /**
     * Initial message sent when connecting to a peer
     */
    HANDSHAKE,
    
    /**
     * Response to handshake
     */
    HANDSHAKE_ACK,
    
    /**
     * Regular chat message
     */
    CHAT,
    
    /**
     * Message sent when a user disconnects
     */
    DISCONNECT,
    
    /**
     * Message containing a list of peers (for network discovery)
     */
    PEER_LIST,
    
    /**
     * Ping message to check if peer is still alive
     */
    PING,
    
    /**
     * Response to ping
     */
    PONG
}
