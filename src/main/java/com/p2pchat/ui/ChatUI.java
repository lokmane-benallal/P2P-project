package com.p2pchat.ui;

import com.p2pchat.network.Client;
import com.p2pchat.node.Node;
import com.p2pchat.node.NodeInfo;

import java.util.Collection;
import java.util.Scanner;

/**
 * Command-line user interface for the P2P chat system.
 * Handles user input and displays system messages.
 */
public class ChatUI {
    
    private final Node node;
    private final Scanner scanner;
    private boolean running;
    
    /**
     * Creates a new ChatUI instance.
     *
     * @param node The local node
     * @param scanner The scanner for user input
     */
    public ChatUI(Node node, Scanner scanner) {
        this.node = node;
        this.scanner = scanner;
        this.running = false;
    }
    
    /**
     * Starts the UI loop.
     */
    public void start() {
        running = true;
        printHelp();
        
        System.out.println("\nReady to chat! Type a message or use /help for commands.\n");
        
        while (running && node.isRunning()) {
            System.out.print("> ");
            String input = scanner.nextLine();
            
            if (input == null || input.isEmpty()) {
                continue;
            }
            
            processInput(input);
        }
        
        System.out.println("Goodbye!");
    }
    
    /**
     * Processes user input.
     *
     * @param input The user's input
     */
    private void processInput(String input) {
        input = input.trim();
        
        if (input.startsWith("/")) {
            processCommand(input);
        } else {
            // Send as chat message
            node.sendMessage(input);
        }
    }
    
    /**
     * Processes a command input.
     *
     * @param command The command string
     */
    private void processCommand(String command) {
        String[] parts = command.split("\\s+");
        String cmd = parts[0].toLowerCase();
        
        switch (cmd) {
            case "/connect":
                handleConnect(parts);
                break;
                
            case "/disconnect":
                handleDisconnect(parts);
                break;
                
            case "/peers":
                handlePeers();
                break;
                
            case "/history":
                handleHistory();
                break;
                
            case "/clear":
                handleClear();
                break;
                
            case "/help":
                printHelp();
                break;
                
            case "/exit":
            case "/quit":
                handleExit();
                break;
                
            case "/info":
                handleInfo();
                break;
                
            default:
                System.out.println("[ERROR] Unknown command: " + cmd);
                System.out.println("Type /help for available commands.");
        }
    }
    
    /**
     * Handles the /connect command.
     */
    private void handleConnect(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: /connect <ip> <port>");
            System.out.println("Example: /connect 127.0.0.1 5001");
            return;
        }
        
        String ip = Client.resolveLocalhost(parts[1]);
        
        if (!Client.isValidIpAddress(ip)) {
            System.out.println("[ERROR] Invalid IP address: " + parts[1]);
            return;
        }
        
        int port;
        try {
            port = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid port number: " + parts[2]);
            return;
        }
        
        if (!Client.isValidPort(port)) {
            System.out.println("[ERROR] Port must be between 1 and 65535");
            return;
        }
        
        System.out.println("[INFO] Connecting to " + ip + ":" + port + "...");
        node.connectToPeer(ip, port);
    }
    
    /**
     * Handles the /disconnect command.
     */
    private void handleDisconnect(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: /disconnect <ip:port>");
            System.out.println("Example: /disconnect 127.0.0.1:5001");
            return;
        }
        
        String peerId = parts[1];
        
        // Validate format
        if (!peerId.contains(":")) {
            System.out.println("[ERROR] Invalid peer ID format. Use ip:port");
            return;
        }
        
        node.disconnectPeer(peerId);
    }
    
    /**
     * Handles the /peers command.
     */
    private void handlePeers() {
        Collection<NodeInfo> peers = node.getPeerManager().getAllPeerInfo();
        
        if (peers.isEmpty()) {
            System.out.println("[INFO] No connected peers");
            return;
        }
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║           Connected Peers              ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        int i = 1;
        for (NodeInfo peer : peers) {
            System.out.printf("%d. %s%n", i++, peer.toString());
        }
        System.out.println("\nTotal: " + peers.size() + " peer(s)");
        System.out.println();
    }
    
    /**
     * Handles the /history command.
     */
    private void handleHistory() {
        node.getMessageHistory().printHistory();
    }
    
    /**
     * Handles the /clear command.
     */
    private void handleClear() {
        // Clear console (works on most terminals)
        System.out.print("\033[H\033[2J");
        System.out.flush();
        
        // Alternative for Windows
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (Exception e) {
            // If cls doesn't work, print empty lines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    /**
     * Handles the /exit command.
     */
    private void handleExit() {
        System.out.println("[INFO] Shutting down...");
        running = false;
        node.stop();
    }
    
    /**
     * Handles the /info command.
     */
    private void handleInfo() {
        NodeInfo info = node.getNodeInfo();
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║             Node Information           ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Username:  " + info.getUsername());
        System.out.println("IP:        " + info.getIpAddress());
        System.out.println("Port:      " + info.getPort());
        System.out.println("Node ID:   " + info.getId());
        System.out.println("Status:    " + (node.isRunning() ? "Running" : "Stopped"));
        System.out.println("Peers:     " + node.getPeerManager().getPeerCount());
        System.out.println("Messages:  " + node.getMessageHistory().getMessageCount());
        System.out.println();
    }
    
    /**
     * Prints the help message.
     */
    private void printHelp() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║           Available Commands           ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("  /connect <ip> <port>    - Connect to a peer");
        System.out.println("  /disconnect <ip:port>   - Disconnect from a peer");
        System.out.println("  /peers                  - List connected peers");
        System.out.println("  /history                - Show message history");
        System.out.println("  /info                   - Show node information");
        System.out.println("  /clear                  - Clear the screen");
        System.out.println("  /help                   - Show this help message");
        System.out.println("  /exit                   - Exit the application");
        System.out.println();
        System.out.println("To send a message, simply type and press Enter.");
        System.out.println();
    }
}
