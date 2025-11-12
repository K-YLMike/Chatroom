package server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import utils.MessageType;

/**
 * Manages client connections and message routing.
 */
public class ChatServer {

  private final int port;
  private ServerSocket serverSocket;
  private final Map<String, ClientHandler> clients;
  private volatile boolean running;
  private static final int MAX_CLIENTS = 10;

  /**
   * Constructs a new ChatServer instance.
   *
   * @param port the port number to listen on
   */
  public ChatServer(int port) {
    this.port = port;
    this.clients = new ConcurrentHashMap<>();
  }

  /**
   * Starts the chat server and begins accepting client connections. Continuously listens for new
   * connections until shutdown or error occurs.
   */
  public void start() {
    try {
      serverSocket = new ServerSocket(port);
      running = true;
      System.out.println("Server started on port: " + port);

      while (running) {
        Socket clientSocket = serverSocket.accept();
        if (clients.size() >= MAX_CLIENTS) {
          sendFailed(clientSocket, "Server is full. Maximum clients (" + MAX_CLIENTS + ") reached");
          clientSocket.close();
          continue;
        }
        System.out.println("New client is registering.");
        ClientHandler handler = new ClientHandler(clientSocket, this);
        new Thread(handler).start();
      }
    } catch (IOException e) {
      System.err.println("Server error: " + e.getMessage());
    } finally {
      shutdown();
    }
  }

  /**
   * Sends a failure message to a client socket.
   *
   * @param socket  the client socket to send the message to
   * @param message the failure message to send
   */
  private void sendFailed(Socket socket, String message) {
    try (DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {
      out.writeInt(MessageType.FAILED_MESSAGE);
      byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
      out.writeInt(messageBytes.length);
      out.write(messageBytes);
      out.flush();
    } catch (IOException e) {
      System.err.println("Error sending failure message: " + e.getMessage());
    }
  }

  /**
   * Adds a new client to the server.
   *
   * @param username the username of the client to add
   * @param handler  the client handler associated with the username
   * @return true if the client was successfully added, false otherwise
   */
  public boolean addClient(String username, ClientHandler handler) {
    if (username == null || handler == null || username.isEmpty()) {
      return false;
    }
    if (clients.containsKey(username)) {
      return false;
    }
    clients.put(username, handler);
    return true;
  }

  /**
   * Removes a client from the server.
   *
   * @param username the username of the client to remove
   */
  public void removeClient(String username) {
    if (username != null) {
      clients.remove(username);
      System.out.println("Client " + username + " disconnected");
    }
  }

  /**
   * Returns a list of all connected users except the specified username.
   *
   * @param excludeUsername the username to exclude from the list
   * @return list of connected usernames, excluding the specified username
   */
  public List<String> getConnectedUsers(String excludeUsername) {
    List<String> users = new ArrayList<>();
    for (String username : clients.keySet()) {
      if (!username.equals(excludeUsername)) {
        users.add(username);
      }
    }
    return users;
  }

  /**
   * Broadcasts a message to all connected clients.
   *
   * @param sender  the username of the message sender
   * @param message the message to broadcast
   * @return true if the message was successfully broadcast, false otherwise
   * @throws IOException if an I/O error occurs during broadcast
   */
  public boolean broadcastMessage(String sender, String message) throws IOException {
    if (sender == null || message == null || !clients.containsKey(sender)) {
      return false;
    }

    for (Map.Entry<String, ClientHandler> entry : clients.entrySet()) {
      try {
        entry.getValue().sendBroadcastMessage(sender, message);
      } catch (IOException e) {
        System.err.println(
            "Failed to send broadcast message to " + entry.getKey());
      }
    }
    return true;
  }

  /**
   * Sends a direct message to a specific client.
   *
   * @param sender    the username of the message sender
   * @param recipient the username of the message recipient
   * @param message   the message to send
   * @return true if the message was successfully sent, false otherwise
   * @throws IOException if an I/O error occurs during message sending
   */
  public boolean sendDirectMessage(String sender, String recipient, String message)
      throws IOException {
    if (sender == null || recipient == null || message == null) {
      return false;
    }

    if (!clients.containsKey(sender)) {
      return false;
    }

    if (!clients.containsKey(recipient)) {
      return false;
    }

    ClientHandler recipientHandler = clients.get(recipient);
    recipientHandler.sendDirectMessage(sender, message);
    return true;
  }


  /**
   * Sends a direct message to a specific client.
   *
   * @param sender        the username of the message sender
   * @param recipient     the username of the message recipient
   * @param insultMessage the message to send
   * @return true if the message was successfully sent, false otherwise
   */
  public boolean sendInsultMessage(String sender, String recipient, String insultMessage) {

    if (!clients.containsKey(recipient)) {
      return false;
    }

    for (Map.Entry<String, ClientHandler> entry : clients.entrySet()) {
      try {
        entry.getValue().sendBroadcastMessage(sender, insultMessage);
      } catch (IOException e) {
        System.err.println("Failed to send broadcast message to " + entry.getKey());
      }
    }
    return true;
  }

  /**
   * Shuts down the server and closes all client connections.
   */
  public void shutdown() {
    clients.values().forEach(client -> {
      try {
        client.close();
      } catch (Exception e) {
        System.err.println("Error closing client: " + e.getMessage());
      }
    });
    clients.clear();

    if (serverSocket != null && !serverSocket.isClosed()) {
      try {
        serverSocket.close();
      } catch (IOException e) {
        System.err.println("Error closing server socket: " + e.getMessage());
      }
    }
  }

  /**
   * The main entry point for the chat server application.
   *
   * @param args command line arguments where the first argument can be the port number
   */
  public static void main(String[] args) {
    int port = 8888;
    if (args.length > 0) {
      try {
        port = Integer.parseInt(args[0]);
      } catch (NumberFormatException e) {
        System.err.println("Invalid port number. Using default port: " + port);
      }
    }
    new ChatServer(port).start();
  }

  /**
   * Compares this object to another for equality.
   *
   * @param o the reference object with which to compare
   * @return true if this object is equal to the argument; otherwise false
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ChatServer that = (ChatServer) o;
    return port == that.port && running == that.running && Objects.equals(serverSocket,
        that.serverSocket) && Objects.equals(clients, that.clients);
  }

  /**
   * Returns the hash code value for this object.
   *
   * @return the hash code value
   */
  @Override
  public int hashCode() {
    return Objects.hash(port, serverSocket, clients, running);
  }

  /**
   * Returns a string representation of this ChatServer.
   *
   * @return a string representation of the object
   */
  @Override
  public String toString() {
    return "ChatServer{" +
        "port=" + port +
        ", running=" + running +
        ", serverSocket=" + (serverSocket != null ? serverSocket.getLocalPort() : "null") +
        ", clientCount=" + clients.size() +
        '}';
  }
}