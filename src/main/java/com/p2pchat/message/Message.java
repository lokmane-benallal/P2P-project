package com.p2pchat.message;

import com.p2pchat.node.NodeInfo;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Represents a message in the P2P chat system.
 * Messages are serializable for network transmission.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final MessageType type;
    private final NodeInfo sender;
    private final String content;
    private final long timestamp;
    
    /**
     * Creates a new Message.
     *
     * @param type The type of message
     * @param sender The sender's node information
     * @param content The message content
     */
    public Message(MessageType type, NodeInfo sender, String content) {
        this.type = type;
        this.sender = sender;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
    }
    
    public MessageType getType() {
        return type;
    }
    
    public NodeInfo getSender() {
        return sender;
    }
    
    public String getContent() {
        return content;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    /**
     * Gets the timestamp as a formatted string.
     *
     * @return Formatted timestamp (HH:mm:ss)
     */
    public String getFormattedTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(new Date(timestamp));
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %s", 
            getFormattedTimestamp(), 
            sender.getUsername(), 
            content);
    }
}
