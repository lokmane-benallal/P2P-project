# Distributed P2P Chat System

A lightweight distributed chat system where each user acts as an autonomous node in a peer-to-peer (P2P) network. Nodes communicate directly with each other without any central server.

## Features

- **Peer-to-Peer Architecture**: No central server required
- **Direct Communication**: Nodes connect and communicate directly
- **Real-time Messaging**: Send and receive messages instantly
- **Peer Management**: Maintain a list of connected peers
- **Message History**: Local storage of sent and received messages

## Project Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── p2pchat/
│               ├── Main.java              # Application entry point
│               ├── node/
│               │   ├── Node.java          # Main node implementation
│               │   ├── NodeInfo.java      # Node information (IP, port, username)
│               │   └── PeerManager.java   # Manages connected peers
│               ├── network/
│               │   ├── Server.java        # Listens for incoming connections
│               │   ├── Client.java        # Handles outgoing connections
│               │   └── ConnectionHandler.java  # Handles individual connections
│               ├── message/
│               │   ├── Message.java       # Message data structure
│               │   ├── MessageType.java   # Enum for message types
│               │   └── MessageHistory.java # Stores chat history
│               └── ui/
│                   └── ChatUI.java        # Command-line user interface
```

## How to Compile

```bash
# Navigate to project directory
cd "project SID"

# Compile all Java files
javac -d bin src/main/java/com/p2pchat/**/*.java src/main/java/com/p2pchat/*.java

# Or compile with specific classpath
javac -d bin -sourcepath src/main/java src/main/java/com/p2pchat/Main.java
```

## How to Run

```bash
# Run the application
java -cp bin com.p2pchat.Main
```

## Usage

1. **Start a node**: Run the application and enter your username and port number
2. **Connect to a peer**: Use the `/connect <ip> <port>` command
3. **Send messages**: Type your message and press Enter
4. **View peers**: Use `/peers` to see connected peers
5. **View history**: Use `/history` to see message history
6. **Disconnect**: Use `/disconnect <ip:port>` to disconnect from a peer
7. **Exit**: Use `/exit` to close the application

## Commands

| Command | Description |
|---------|-------------|
| `/connect <ip> <port>` | Connect to a peer |
| `/disconnect <ip:port>` | Disconnect from a peer |
| `/peers` | List all connected peers |
| `/history` | Show message history |
| `/clear` | Clear the screen |
| `/help` | Show available commands |
| `/exit` | Exit the application |

## Example

### Terminal 1 (User Alice on port 5000):
```
Enter your username: Alice
Enter port to listen on: 5000
[INFO] Node started on port 5000
> /connect 127.0.0.1 5001
[INFO] Connected to Bob at 127.0.0.1:5001
> Hello Bob!
[Alice]: Hello Bob!
```

### Terminal 2 (User Bob on port 5001):
```
Enter your username: Bob
Enter port to listen on: 5001
[INFO] Node started on port 5001
[INFO] Alice connected from 127.0.0.1:5000
[Alice]: Hello Bob!
> Hi Alice!
[Bob]: Hi Alice!
```

## Group Members

- [Add team member names here]

## License

This project is for educational purposes.
