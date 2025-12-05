package com.p2pchat;

import com.p2pchat.node.Node;
import com.p2pchat.ui.ChatUI;
import java.util.Scanner;

/**
 * Main entry point for the P2P Chat Application.
 * Initializes a node and starts the user interface.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║     Distributed P2P Chat System        ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
        
        // Get username
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();
        
        if (username.isEmpty()) {
            username = "User" + System.currentTimeMillis() % 1000;
            System.out.println("[INFO] Using default username: " + username);
        }
        
        // Get port number
        int port = 0;
        while (port <= 0 || port > 65535) {
            System.out.print("Enter port to listen on (1024-65535): ");
            try {
                port = Integer.parseInt(scanner.nextLine().trim());
                if (port < 1024 || port > 65535) {
                    System.out.println("[ERROR] Please enter a port between 1024 and 65535");
                    port = 0;
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Invalid port number. Please enter a valid integer.");
            }
        }
        
        try {
            // Create and start the node
            Node node = new Node(username, port);
            node.start();
            
            // Start the chat UI
            ChatUI chatUI = new ChatUI(node, scanner);
            chatUI.start();
            
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to start node: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
