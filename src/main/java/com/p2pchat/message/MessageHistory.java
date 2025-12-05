package com.p2pchat.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Maintains a history of chat messages.
 * Thread-safe implementation for concurrent access.
 */
public class MessageHistory {
    
    private final List<Message> messages;
    private final int maxSize;
    
    /**
     * Creates a MessageHistory with default maximum size of 1000 messages.
     */
    public MessageHistory() {
        this(1000);
    }
    
    /**
     * Creates a MessageHistory with specified maximum size.
     *
     * @param maxSize Maximum number of messages to store
     */
    public MessageHistory(int maxSize) {
        this.messages = Collections.synchronizedList(new ArrayList<>());
        this.maxSize = maxSize;
    }
    
    /**
     * Adds a message to the history.
     *
     * @param message The message to add
     */
    public void addMessage(Message message) {
        synchronized (messages) {
            if (messages.size() >= maxSize) {
                // Remove oldest message if at capacity
                messages.remove(0);
            }
            messages.add(message);
        }
    }
    
    /**
     * Gets all messages in the history.
     *
     * @return List of all messages
     */
    public List<Message> getAllMessages() {
        synchronized (messages) {
            return new ArrayList<>(messages);
        }
    }
    
    /**
     * Gets the last N messages from the history.
     *
     * @param count Number of messages to retrieve
     * @return List of the last N messages
     */
    public List<Message> getLastMessages(int count) {
        synchronized (messages) {
            int size = messages.size();
            if (count >= size) {
                return new ArrayList<>(messages);
            }
            return new ArrayList<>(messages.subList(size - count, size));
        }
    }
    
    /**
     * Gets messages from a specific sender.
     *
     * @param username The sender's username
     * @return List of messages from the specified sender
     */
    public List<Message> getMessagesBySender(String username) {
        synchronized (messages) {
            List<Message> result = new ArrayList<>();
            for (Message msg : messages) {
                if (msg.getSender().getUsername().equals(username)) {
                    result.add(msg);
                }
            }
            return result;
        }
    }
    
    /**
     * Gets the total number of messages in history.
     *
     * @return The message count
     */
    public int getMessageCount() {
        return messages.size();
    }
    
    /**
     * Clears all messages from history.
     */
    public void clear() {
        messages.clear();
    }
    
    /**
     * Prints all messages to the console.
     */
    public void printHistory() {
        synchronized (messages) {
            if (messages.isEmpty()) {
                System.out.println("[INFO] No messages in history");
                return;
            }
            
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║           Message History              ║");
            System.out.println("╚════════════════════════════════════════╝");
            
            for (Message msg : messages) {
                if (msg.getType() == MessageType.CHAT) {
                    System.out.println(msg.toString());
                }
            }
            System.out.println();
        }
    }
}
