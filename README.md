# Multi-Client Group Chat Application

## Overview

The **Multi-Client Group Chat Application** is a Java-based chat system, built using **Java Socket Programming and multithreading**, to enable real-time messaging between multiple users. It is primarily a **group chat application** where messages are broadcast to all connected users in a shared room. Private messaging using `@username` is provided as an additional feature, along with commands to query active users from the command line. Designed for educational purposes, it demonstrates core networking concepts, multi-threading, and basic client-server architecture.

Users connect via a simple command-line client, interact with others in a group chat, and utilize a variety of built-in commands. The server manages all communication, broadcasting messages and handling commands seamlessly.

---

## Features

- **Group Chat (Primary):** Messages sent by any user are broadcast to all connected clients in a shared room.
- **Private Messaging (Additional):** Use `@username <message>` to send direct, private messages to a specific user.
- **Active Users List:** Use `@users` to see a list of all connected users.
- **Help Command:** Use `@help` to display available commands and usage.
- **Timestamps:** All group messages include a timestamp.
- **Join/Leave Notifications:** Users joining or leaving are broadcast to all participants.
- **Graceful Disconnection:** Type `bye` to leave the chat cleanly.
- **Threaded Server:** Each client connection is handled in its own thread, allowing simultaneous interactions.

---

## System Architecture

The application follows a classic client-server model using Java Sockets. The server listens for incoming connections and spawns a handler thread for each client. All messages and commands route through the server. The interaction flow is **ChatServer → ClientHandler threads → multiple ChatClient instances**.

```mermaid
flowchart TB
    subgraph ChatServer [Chat Server]
        ServerSocket[ServerSocket Listener]
        ClientHandler1[ClientHandler Thread 1]
        ClientHandler2[ClientHandler Thread 2]
        ClientHandlerN[ClientHandler Thread N]
    end
    subgraph ChatClients [Chat Clients]
        Client1[ChatClient 1]
        Client2[ChatClient 2]
        ClientN[ChatClient N]
    end
    ServerSocket --> ClientHandler1
    ServerSocket --> ClientHandler2
    ServerSocket --> ClientHandlerN
    ClientHandler1 <--> Client1
    ClientHandler2 <--> Client2
    ClientHandlerN <--> ClientN
```

---

## Workflow of the Chat System

1. **Server Initialization**
   - The server starts and listens on a fixed port (`6000`).
   - Waits for incoming client connections.

2. **Client Connection**
   - A user starts `ChatClient`, which connects to the server.
   - Server spawns a `ClientHandler` thread for this client.

3. **User Registration**
   - Client is prompted for a username.
   - Server announces the user's entry to all connected clients.

4. **Message Exchange**
   - User sends messages (broadcast or private).
   - Server processes input: interprets commands, relays/group-broadcasts messages, handles private messages.
   - Timestamps and sender names are prepended for clarity.

5. **Active Users/In-chat Commands**
   - Special commands (`@users`, `@help`, `@username`) are handled appropriately.

6. **User Exit**
   - Typing `bye` disconnects the user.
   - Server notifies others of the user’s departure, cleans up resources.

---

## Project Structure

```
groupchatapplication/
├── ChatServer.java      // Server application entry point
├── ClientHandler.java   // Handles each connected client (threaded)
└── ChatClient.java      // Client application entry point
```

### Key Classes Reference

| Class           | Location                               | Responsibility                                  |
|-----------------|----------------------------------------|--------------------------------------------------|
| ChatServer      | groupchatapplication/ChatServer.java    | Accepts client connections, manages broadcast    |
| ClientHandler   | groupchatapplication/ClientHandler.java | Handles messaging/command logic per client       |
| ChatClient      | groupchatapplication/ChatClient.java    | Connects to server, sends/receives user messages |

---

## Commands Supported

| Command                | Usage Example              | Description                                     |
|------------------------|---------------------------|-------------------------------------------------|
| `@users`               | `@users`                  | Lists all active users and their usernames       |
| `@help`                | `@help`                   | Shows available commands                        |
| `@username <message>`  | `@alice Hello!`           | Sends a private message to user `alice`         |
| `bye`                  | `bye`                     | Gracefully disconnects from the server          |

---

## Example Chat Interaction

```text
Welcome to Group Chat....
Enter your Name: 
alice
Server: alice has joined the chat. 
[12:00:05] bob : Hello everyone!
alice: Hi Bob!
@users
Active users: 2
alice
bob
@bob How are you?
[Private to bob] How are you?
bye
GoodBye! Connection closing.
Exiting chat...
```

---

## Example Server Output

This snippet shows the server console log when clients connect, join, and disconnect from the chat.

```text
Server started.. waiting for Clients...
[SERVER] alice joined the chat.
Server: alice has joined the chat. 
Active clients: 1
[SERVER] bob joined the chat.
Server: bob has joined the chat. 
Active clients: 2
alice disconnected.
Active clients: 1
bob disconnected.
Active clients: 0
```

---

## Screenshots

This project includes example screenshots that illustrate how the application looks when running.

- **Server Screenshot (`screenshots/server.png`):** Shows the server console with client connections and disconnections.
- **Chat Screenshot (`screenshots/chat.png`):** Shows the group chat, private messages, and usage of commands.

---

## Technologies Used

- **Java SE**: Core language and runtime
- **Java Sockets**: Networking between server and clients
- **Multithreading**: Each client is handled in its own thread
- **Standard IO**: BufferedReader, PrintWriter for communication

---

## Learning Outcomes

By studying and experimenting with this project, you will learn:

- How to create and manage TCP socket connections in Java
- Building a multi-threaded server that can handle many clients
- Implementing custom protocol/commands over a socket connection
- Synchronizing access to shared resources (client lists)
- Graceful connection handling and resource cleanup
- Command-line I/O for real-time, interactive applications

---

## Project Purpose

This project serves as a beginner-friendly Java Socket Programming example suitable for GitHub and resume portfolios. It showcases a complete multi-client group chat system with broadcasting, private messaging, and command handling. It helps demonstrate understanding of network programming, multi-threading, and client-server design in Java.

---

# Source Code Documentation

---

## ChatServer.java

**Location:** `groupchatapplication/ChatServer.java`

The main server class that accepts incoming client connections, maintains a synchronized list of clients, and provides message broadcasting capabilities.

### Responsibilities

- Listens for client connections on a fixed port (`6000`).
- Spawns a new `ClientHandler` thread for each client.
- Maintains a thread-safe list of active `ClientHandler` instances.
- Broadcasts messages to all connected clients, except the sender.

### Key Methods

| Method      | Description                                            | Returns       |
|-------------|--------------------------------------------------------|--------------|
| `main`      | Entry point; starts the server and connection loop     | `void`       |
| `broadcast` | Broadcasts a message to all clients except the sender  | `void`       |

### Excerpt

```java
public static void main(String[] args) {
    System.out.println("Server started.. waiting for Clients...");
    try(ServerSocket serverSocket = new ServerSocket(PORT)) {
        while (true) {
            Socket socket = serverSocket.accept();
            ClientHandler clientHandler = new ClientHandler(socket,clients);
            clients.add(clientHandler);
            Thread thread = new Thread(clientHandler);
            thread.start();
        }
    }catch (IOException e) {
        System.out.println("There is some problem in connection establishment.");
    }
}
```

---

## ClientHandler.java

**Location:** `groupchatapplication/ClientHandler.java`

Handles the communication between the server and an individual client. Implements `Runnable` to support multi-threaded operation.

### Responsibilities

- Reads messages and commands from a single client.
- Handles command parsing (`@users`, `@help`, `@username`).
- Broadcasts group messages with timestamps.
- Sends private messages to specified users.
- Notifies all clients when a user joins or leaves.
- Cleans up resources when the client disconnects.

### Key Methods

| Method          | Description                                  | Returns    |
|-----------------|----------------------------------------------|------------|
| `run`           | Main loop for reading and processing input   | `void`     |
| `sendMessage`   | Sends a message to this client               | `void`     |

### Command Logic

- **@users**: Lists all active users.
- **@help**: Shows available commands.
- **@username <message>**: Private messaging.
- **bye**: Initiates user disconnect.

### Excerpt

```java
@Override
public void run() {
    try{
        writer.println("Welcome to Group Chat....");
        writer.println("Enter your Name: ");
        clientUserName = bufferedReader.readLine();
        System.out.println("[SERVER] " + clientUserName + " joined the chat.");
        ChatServer.broadcast("Server: " + clientUserName + " has joined the chat. ", this);
    } catch (IOException e) {
        System.out.println(e);
    }
}
```

---

## ChatClient.java

**Location:** `groupchatapplication/ChatClient.java`

A simple command-line client that connects to the `ChatServer`, allows the user to send messages, and displays all incoming server messages.

### Responsibilities

- Connects to server at `localhost:6000`.
- Spawns a read thread to handle incoming server messages.
- Reads user input from the terminal and sends it to the server.
- Handles connection closure and graceful exit.

### Excerpt

```java
public static void main(String[] args) {
    int PORT = 6000;
    try{
        Socket socket = new Socket("localhost",PORT);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        // create thread to read messages from server
        Thread thread = new Thread(() -> {
            try{
                String response;
                while((response = bufferedReader.readLine()) != null) {
                    System.out.println(response);
                    if(response.equalsIgnoreCase("GoodBye! Connection closing.")) {
                        System.out.println("Exiting chat...");
                        socket.close();
                        System.exit(0);
                    }
                }
            } catch (IOException e) {
                System.out.println(e);
            }
        });
        thread.start();

        // send message to server
        while(true){
            String msg = scanner.nextLine();
            writer.println(msg);
            if(msg.equalsIgnoreCase("bye")) break;
        }
    } catch (UnknownHostException e) {
        throw new RuntimeException(e);
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
```

---

## Simple Client-Server Architecture Diagram

```mermaid
flowchart TD
    ChatServer[ChatServer]
    subgraph Handlers [ClientHandler Threads]
        Handler1[ClientHandler]
        Handler2[ClientHandler]
        HandlerN[ClientHandler]
    end
    Client1[ChatClient 1]
    Client2[ChatClient 2]
    ClientN[ChatClient N]
    ChatServer --> Handler1
    ChatServer --> Handler2
    ChatServer --> HandlerN
    Handler1 <--> Client1
    Handler2 <--> Client2
    HandlerN <--> ClientN
```

---

## Example Feature Flow: Sending a Message

```mermaid
sequenceDiagram
    participant User as User
    participant Client as ChatClient
    participant Server as ChatServer
    participant Handler as ClientHandler
    User->>Client: Type message and press Enter
    Client->>Server: Send message via socket
    Server->>Handler: Dispatch message to ClientHandler
    Handler->>Server: Broadcast message
    Server->>Handler: Relay message to other clients
    Handler->>Client: Display message to all users
```

---

## Technologies Used

- Java SE (JDK 8+)
- Socket Programming (TCP)
- Multi-threading (java.lang.Thread)
- Standard IO classes

---

## Learning Outcomes

- **Socket Programming:** Understand TCP networking basics in Java.
- **Multi-threaded Servers:** Learn to handle multiple simultaneous client connections.
- **Synchronization:** Use synchronized collections for thread-safe shared resources.
- **Command Parsing:** Implement chat commands and message routing logic.
- **User Experience:** Design real-time, text-based interfaces.

---

```card
{
    "title": "Graceful Shutdown",
    "content": "Typing 'bye' in the client ensures a clean disconnection and informs all other users."
}
```

---

## Project Setup Instructions

1. **Compile all Java files:**
   ```bash
   javac groupchatapplication/*.java
   ```

2. **Start the server:**
   ```bash
   java groupchatapplication.ChatServer
   ```

3. **Start multiple clients (in separate terminals):**
   ```bash
   java groupchatapplication.ChatClient
   ```

---

## Supported Commands Overview

| Command                  | Description                           |
|--------------------------|---------------------------------------|
| `@users`                 | List all currently active users       |
| `@help`                  | Show supported commands               |
| `@username <message>`    | Send a private message                |
| `bye`                    | Exit the chat                         |

---

## Error Handling

- **Connection Issues:** The server prints an error if a client cannot connect or communication fails.
- **User Not Found:** Sending a private message to a non-existent user prompts a clear message.
- **Invalid Commands:** The client receives descriptive feedback for unsupported commands or formats.

---

## Dependencies

- No external libraries required.
- Runs on any system with a Java 8+ runtime.

---

## Testing Considerations

- Connect multiple clients and verify group and private messages.
- Test command handling: `@users`, `@help`, invalid private message formats.
- Test user join/leave notifications.
- Confirm graceful exit on `bye`.

---

This project is ideal for learning core networking, concurrency, and command-driven application development in Java.