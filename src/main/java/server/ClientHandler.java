package server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import utils.MessageType;

/**
 * Handles individual client connections and message processing.
 */
public class ClientHandler implements Runnable, MessageHandler {

  private final Socket socket;
  private final ChatServer server;
  private DataInputStream input;
  private DataOutputStream output;
  private String username;
  private volatile boolean running;
  private final InsultGenerator insultGenerator = new RandomInsultGenerator();

  /**
   * Constructs a new ClientHandler.
   *
   * @param socket the client's socket connection
   * @param server the chat server instance
   */
  public ClientHandler(Socket socket, ChatServer server) {
    this.socket = socket;
    this.server = server;
    try {
      this.input = new DataInputStream(socket.getInputStream());
      this.output = new DataOutputStream(socket.getOutputStream());
    } catch (IOException e) {
      System.err.println("Error creating streams: " + e.getMessage());
      close();
    }
  }

  /**
   * Executes the client handling loop. Processes incoming messages until the client disconnects or
   * an error occurs.
   */
  @Override
  public void run() {
    try {
      while (!running) {
        handleConnect();
      }

      while (running) {
        try {
          processMessage();
        } catch (EOFException e) {
          System.out.println("Client " + username + " disconnected");
          break;
        } catch (IOException e) {
          System.err.println("Error processing message: " + e.getMessage());
          break;
        }
      }
    } catch (IOException e) {
      System.err.println("Error handling client: " + e.getMessage());
    }
  }

  /**
   * Handles the initial connection request from a client.
   *
   * @throws IOException if an I/O error occurs during connection handling
   */
  @Override
  public void handleConnect() throws IOException {
    int messageType = input.readInt();
    if (messageType != MessageType.CONNECT_MESSAGE) {
      sendFailed("Expected connect message");
      return;
    }

    int usernameLength = input.readInt();
    if (usernameLength <= 0) {
      sendFailed("Invalid username length");
      return;
    }

    byte[] usernameBytes = new byte[usernameLength];
    input.readFully(usernameBytes);
    username = new String(usernameBytes, StandardCharsets.UTF_8);

    if (!server.addClient(username, this)) {
      sendFailed("Username already exists or is invalid.");
      return;
    }

    List<String> otherUsers = server.getConnectedUsers(username);
    sendConnectResponse(true,
        "Connected successfully. There are " + otherUsers.size() + " other connected clients.");
    running = true;
    System.out.println("Client " + username + " connected!");
  }

  /**
   * Processes incoming messages from the client based on the message type.
   *
   * @throws IOException if an I/O error occurs while reading the message
   */
  private void processMessage() throws IOException {
    int messageType = input.readInt();
    switch (messageType) {
      case MessageType.DISCONNECT_MESSAGE:
        handleDisconnect();
        break;
      case MessageType.QUERY_CONNECTED_USERS:
        handleQueryUsers();
        break;
      case MessageType.BROADCAST_MESSAGE:
        handleBroadcast();
        break;
      case MessageType.DIRECT_MESSAGE:
        handleDirectMessage();
        break;
      case MessageType.SEND_INSULT:
        handleInsult();
        break;
      default:
        sendFailed("Unknown message type: " + messageType);
    }
  }

  /**
   * Handles a request to disconnect from the server.
   *
   * @throws IOException if an I/O error occurs during disconnection
   */
  @Override
  public void handleDisconnect() throws IOException {
    int usernameLength = input.readInt();
    byte[] usernameBytes = new byte[usernameLength];
    input.readFully(usernameBytes);
    String disconnectUsername = new String(usernameBytes, StandardCharsets.UTF_8);

    if (!username.equals(disconnectUsername)) {
      sendFailed("Invalid disconnect request.");
      return;
    }

    sendConnectResponse(true, "Successfully disconnected");
    close();
  }

  /**
   * Handles a request to query connected users.
   *
   * @throws IOException if an I/O error occurs during query processing
   */
  @Override
  public void handleQueryUsers() throws IOException {
    int usernameLength = input.readInt();
    byte[] usernameBytes = new byte[usernameLength];
    input.readFully(usernameBytes);
    String requestUsername = new String(usernameBytes, StandardCharsets.UTF_8);

    if (!username.equals(requestUsername)) {
      sendFailed("Invalid query request.");
      return;
    }

    List<String> users = server.getConnectedUsers(username);
    sendQueryResponse(users);
  }

  /**
   * Handles a broadcast message request.
   *
   * @throws IOException if an I/O error occurs during broadcast handling
   */
  @Override
  public void handleBroadcast() throws IOException {
    int senderLength = input.readInt();
    byte[] senderBytes = new byte[senderLength];
    input.readFully(senderBytes);
    String sender = new String(senderBytes, StandardCharsets.UTF_8);

    int messageLength = input.readInt();
    byte[] messageBytes = new byte[messageLength];
    input.readFully(messageBytes);
    String message = new String(messageBytes, StandardCharsets.UTF_8);

    if (!username.equals(sender)) {
      sendFailed("Invalid broadcast request: Sender username mismatch.");
    }

    if (!server.broadcastMessage(sender, message)) {
      sendFailed("Failed to broadcast message: The sender does noe exist.");
    }
  }

  /**
   * Handles a direct message request.
   *
   * @throws IOException if an I/O error occurs during message handling
   */
  @Override
  public void handleDirectMessage() throws IOException {
    int senderLength = input.readInt();
    byte[] senderBytes = new byte[senderLength];
    input.readFully(senderBytes);
    String sender = new String(senderBytes, StandardCharsets.UTF_8);

    int recipientLength = input.readInt();
    byte[] recipientBytes = new byte[recipientLength];
    input.readFully(recipientBytes);
    String recipient = new String(recipientBytes, StandardCharsets.UTF_8);

    int messageLength = input.readInt();
    byte[] messageBytes = new byte[messageLength];
    input.readFully(messageBytes);
    String message = new String(messageBytes, StandardCharsets.UTF_8);

    if (!username.equals(sender)) {
      sendFailed("Invalid direct message request: Sender username mismatch.");
      return;
    }

    if (!server.sendDirectMessage(sender, recipient, message)) {
      sendFailed("Failed to send direct message: Sender or recipient does not exist.");
    }
  }

  /**
   * Sends a query response containing a list of connected users to the client.
   *
   * @param users the list of connected users to send
   * @throws IOException if an I/O error occurs while sending the response
   */
  private void sendQueryResponse(List<String> users) throws IOException {
    synchronized (output) {
      output.writeInt(MessageType.QUERY_USER_RESPONSE);
      output.writeInt(users.size());
      for (String user : users) {
        byte[] usernameBytes = user.getBytes(StandardCharsets.UTF_8);
        output.writeInt(usernameBytes.length);
        output.write(usernameBytes);
      }
      output.flush();
    }
  }

  /**
   * Sends a broadcast message to this client.
   *
   * @param sender  the username of the message sender
   * @param message the message to send
   * @throws IOException if an I/O error occurs during message sending
   */
  public void sendBroadcastMessage(String sender, String message) throws IOException {
    synchronized (output) {
      output.writeInt(MessageType.BROADCAST_MESSAGE);
      byte[] senderBytes = sender.getBytes(StandardCharsets.UTF_8);
      output.writeInt(senderBytes.length);
      output.write(senderBytes);
      byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
      output.writeInt(messageBytes.length);
      output.write(messageBytes);
      output.flush();
    }
  }

  /**
   * Sends a direct message to this client.
   *
   * @param sender  the username of the message sender
   * @param message the message to send
   * @throws IOException if an I/O error occurs during message sending
   */
  public void sendDirectMessage(String sender, String message) throws IOException {
    synchronized (output) {
      output.writeInt(MessageType.DIRECT_MESSAGE);
      byte[] senderBytes = sender.getBytes(StandardCharsets.UTF_8);
      output.writeInt(senderBytes.length);
      output.write(senderBytes);
      byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
      output.writeInt(messageBytes.length);
      output.write(messageBytes);
      output.flush();
    }
  }

  /**
   * Sends a connection response to the client.
   *
   * @param success whether the connection was successful
   * @param message the response message to send
   * @throws IOException if an I/O error occurs while sending the response
   */
  private void sendConnectResponse(boolean success, String message) throws IOException {
    synchronized (output) {
      output.writeInt(MessageType.CONNECT_RESPONSE);
      output.writeBoolean(success);
      byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
      output.writeInt(messageBytes.length);
      output.write(messageBytes);
      output.flush();
    }
  }

  /**
   * Sends a failure message to the client.
   *
   * @param message the failure message to send
   * @throws IOException if an I/O error occurs while sending the message
   */
  private void sendFailed(String message) throws IOException {
    synchronized (output) {
      output.writeInt(MessageType.FAILED_MESSAGE);
      byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
      output.writeInt(messageBytes.length);
      output.write(messageBytes);
      output.flush();
    }
  }

  /**
   * Handles an insult message request.
   *
   * @throws IOException if an I/O error occurs during insult handling
   */
  @Override
  public void handleInsult() throws IOException {
    int senderLength = input.readInt();
    byte[] senderBytes = new byte[senderLength];
    input.readFully(senderBytes);
    String sender = new String(senderBytes, StandardCharsets.UTF_8);

    int recipientLength = input.readInt();
    byte[] recipientBytes = new byte[recipientLength];
    input.readFully(recipientBytes);
    String recipient = new String(recipientBytes, StandardCharsets.UTF_8);

    String insult = insultGenerator.generateInsult();
    String message = String.format("%s -> %s: %s", sender, recipient, insult);

    if (!server.sendInsultMessage(sender, recipient, message)) {
      sendFailed("Failed to broadcast message: The recipient does not exist.");
    }
  }

  /**
   * Closes all resources associated with this client handler.
   */
  public void close() {
    running = false;
    if (username != null) {
      server.removeClient(username);
    }
    try {
      if (input != null) {
        input.close();
      }
      if (output != null) {
        output.close();
      }
      if (socket != null && !socket.isClosed()) {
        socket.close();
      }
    } catch (IOException e) {
      System.err.println("Error closing resources: " + e.getMessage());
    }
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
    ClientHandler that = (ClientHandler) o;
    return running == that.running &&
        Objects.equals(socket, that.socket) &&
        Objects.equals(server, that.server) &&
        Objects.equals(username, that.username) &&
        Objects.equals(input, that.input) &&
        Objects.equals(output, that.output) &&
        Objects.equals(insultGenerator, that.insultGenerator);
  }

  /**
   * Returns the hash code value for this object.
   *
   * @return the hash code value
   */
  @Override
  public int hashCode() {
    return Objects.hash(socket, server, input, output, username, running, insultGenerator);
  }

  /**
   * Returns a string representation of this ClientHandler.
   *
   * @return a string representation of the object
   */
  @Override
  public String toString() {
    return "ClientHandler{" +
        "socket=" + socket +
        ", server=" + server +
        ", username='" + username + '\'' +
        ", running=" + running +
        ", insultGenerator=" + insultGenerator +
        '}';
  }
}