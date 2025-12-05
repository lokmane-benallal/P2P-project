package com.p2pchat.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Client component for establishing outgoing connections to peers.
 * Provides static methods for connecting to remote nodes.
 */
public class Client {
    
    // Connection timeout in milliseconds
    private static final int CONNECTION_TIMEOUT = 5000;
    
    /**
     * Connects to a peer at the specified address.
     *
     * @param ip The IP address of the peer
     * @param port The port of the peer
     * @return The connected socket
     * @throws IOException If the connection fails
     */
    public static Socket connect(String ip, int port) throws IOException {
        Socket socket = new Socket();
        
        try {
            // Set connection timeout
            socket.connect(new InetSocketAddress(ip, port), CONNECTION_TIMEOUT);
            
            // Configure socket
            socket.setTcpNoDelay(true);
            socket.setKeepAlive(true);
            
            return socket;
            
        } catch (IOException e) {
            // Close socket on failure
            try {
                socket.close();
            } catch (IOException closeEx) {
                // Ignore close exception
            }
            throw e;
        }
    }
    
    /**
     * Validates an IP address format.
     *
     * @param ip The IP address to validate
     * @return true if the IP address is valid
     */
    public static boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        
        // Check for localhost
        if (ip.equals("localhost")) {
            return true;
        }
        
        // Check IPv4 format
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Validates a port number.
     *
     * @param port The port number to validate
     * @return true if the port is valid
     */
    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }
    
    /**
     * Resolves "localhost" to the actual loopback IP address.
     *
     * @param ip The IP address (may be "localhost")
     * @return The resolved IP address
     */
    public static String resolveLocalhost(String ip) {
        if ("localhost".equalsIgnoreCase(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }
}
