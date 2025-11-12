package server;

import org.junit.jupiter.api.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import utils.MessageType;

import static org.junit.jupiter.api.Assertions.*;

class ClientHandlerTest {

  private ServerSocket serverSocket;
  private Socket clientSocket;
  private Socket serverSideSocket;
  private ChatServer chatServer;
  private ClientHandler clientHandler;
  private DataOutputStream clientOutput;
  private DataInputStream clientInput;

  @BeforeEach
  void setUp() throws IOException {
    serverSocket = new ServerSocket(0);
    clientSocket = new Socket("localhost", serverSocket.getLocalPort());
    serverSideSocket = serverSocket.accept();
    chatServer = new ChatServer(serverSocket.getLocalPort());
    clientHandler = new ClientHandler(serverSideSocket, chatServer);
    clientOutput = new DataOutputStream(clientSocket.getOutputStream());
    clientInput = new DataInputStream(clientSocket.getInputStream());
    new Thread(clientHandler).start();
  }

  @AfterEach
  void tearDown() throws IOException {
    clientInput.close();
    clientOutput.close();
    clientSocket.close();
    serverSideSocket.close();
    serverSocket.close();
  }

  @Test
  void handleConnectSuccess() throws IOException {
    String username = "testUser";
    byte[] usernameBytes = username.getBytes(StandardCharsets.UTF_8);

    clientOutput.writeInt(MessageType.CONNECT_MESSAGE);
    clientOutput.writeInt(usernameBytes.length);
    clientOutput.write(usernameBytes);
    clientOutput.flush();

    int responseType = clientInput.readInt();
    boolean success = clientInput.readBoolean();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);
    String message = new String(messageBytes, StandardCharsets.UTF_8);

    assertEquals(MessageType.CONNECT_RESPONSE, responseType);
    assertTrue(success);
    assertTrue(message.contains("Connected successfully"));
  }

  @Test
  void handleConnectFailInvalidMessageType() throws IOException {
    String username = "testUser";
    byte[] usernameBytes = username.getBytes(StandardCharsets.UTF_8);

    clientOutput.writeInt(MessageType.BROADCAST_MESSAGE);
    clientOutput.writeInt(usernameBytes.length);
    clientOutput.write(usernameBytes);
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);

    assertEquals(MessageType.FAILED_MESSAGE, responseType);
  }

  @Test
  void handleDisconnectSuccess() throws IOException {
    connectClient("testUser");

    clientOutput.writeInt(MessageType.DISCONNECT_MESSAGE);
    clientOutput.writeInt("testUser".length());
    clientOutput.write("testUser".getBytes());
    clientOutput.flush();

    int responseType = clientInput.readInt();
    boolean success = clientInput.readBoolean();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);

    assertEquals(MessageType.CONNECT_RESPONSE, responseType);
    assertTrue(success);
  }

  @Test
  void handleQueryUsersSuccess() throws IOException {
    connectClient("testUser");

    clientOutput.writeInt(MessageType.QUERY_CONNECTED_USERS);
    clientOutput.writeInt("testUser".length());
    clientOutput.write("testUser".getBytes());
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int userCount = clientInput.readInt();

    assertEquals(MessageType.QUERY_USER_RESPONSE, responseType);
    assertEquals(0, userCount);
  }

  @Test
  void handleDirectMessageSuccess() throws IOException {
    String sender = "sender";
    String recipient = "recipient";
    String message = "Hello!";

    connectClient(sender);

    clientOutput.writeInt(MessageType.DIRECT_MESSAGE);
    clientOutput.writeInt(sender.length());
    clientOutput.write(sender.getBytes());
    clientOutput.writeInt(recipient.length());
    clientOutput.write(recipient.getBytes());
    clientOutput.writeInt(message.length());
    clientOutput.write(message.getBytes());
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);

    assertEquals(MessageType.FAILED_MESSAGE, responseType);
  }

  @Test
  void handleBroadcastMessageSuccess() throws IOException {
    String username = "testUser";
    connectClient(username);

    String message = "Hello everyone!";
    clientOutput.writeInt(MessageType.BROADCAST_MESSAGE);
    clientOutput.writeInt(username.length());
    clientOutput.write(username.getBytes());
    clientOutput.writeInt(message.length());
    clientOutput.write(message.getBytes());
    clientOutput.flush();

    int messageType = clientInput.readInt();
    int senderLength = clientInput.readInt();
    byte[] senderBytes = new byte[senderLength];
    clientInput.readFully(senderBytes);
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);

    assertEquals(MessageType.BROADCAST_MESSAGE, messageType);
    assertEquals(username, new String(senderBytes));
    assertEquals(message, new String(messageBytes));
  }

  @Test
  void processMessageUnknownMessageType() throws IOException {
    connectClient("testUser");

    clientOutput.writeInt(1024);
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);

    assertEquals(MessageType.FAILED_MESSAGE, responseType);
  }

  private void connectClient(String username) throws IOException {
    byte[] usernameBytes = username.getBytes(StandardCharsets.UTF_8);
    clientOutput.writeInt(MessageType.CONNECT_MESSAGE);
    clientOutput.writeInt(usernameBytes.length);
    clientOutput.write(usernameBytes);
    clientOutput.flush();

    clientInput.readInt();
    clientInput.readBoolean();
    int messageLength = clientInput.readInt();
    clientInput.readFully(new byte[messageLength]);
  }

  @Test
  void testEqualsAndHashCode() throws IOException {
    ClientHandler handler1 = new ClientHandler(serverSideSocket, chatServer);
    ClientHandler handler2 = new ClientHandler(serverSideSocket, chatServer);
    ClientHandler handler3 = new ClientHandler(new Socket(), chatServer);

    assertEquals(handler1, handler1);
    assertNotEquals(handler1, handler2);
    assertNotEquals(handler1, handler3);
    assertNotEquals(handler1, null);
    assertNotEquals(handler1, new Object());

    assertEquals(handler1.hashCode(), handler1.hashCode());
    assertNotEquals(handler1.hashCode(), handler2.hashCode());
  }

  @Test
  void testToString() {
    String str = clientHandler.toString();
    assertTrue(str.contains("socket"));
    assertTrue(str.contains("server"));
    assertTrue(str.contains("running"));
    assertTrue(str.contains("insultGenerator"));
  }


  @Test
  void broadcastMessageMultipleRecipients() throws IOException {
    String sender = "sender";
    connectClient(sender);

    Socket clientSocket2 = new Socket("localhost", serverSocket.getLocalPort());
    Socket serverSideSocket2 = serverSocket.accept();
    DataOutputStream clientOutput2 = new DataOutputStream(clientSocket2.getOutputStream());
    DataInputStream clientInput2 = new DataInputStream(clientSocket2.getInputStream());
    new Thread(new ClientHandler(serverSideSocket2, chatServer)).start();

    connectClientWithStreams(clientOutput2, clientInput2, "receiver");

    String message = "Hello everyone!";
    clientOutput.writeInt(MessageType.BROADCAST_MESSAGE);
    clientOutput.writeInt(sender.length());
    clientOutput.write(sender.getBytes());
    clientOutput.writeInt(message.length());
    clientOutput.write(message.getBytes());
    clientOutput.flush();

    verifyBroadcastReceived(clientInput, sender, message);
    verifyBroadcastReceived(clientInput2, sender, message);
  }

  @Test
  void testDirectMessageChain() throws IOException {
    Socket clientSocket2 = new Socket("localhost", serverSocket.getLocalPort());
    Socket serverSideSocket2 = serverSocket.accept();
    DataOutputStream clientOutput2 = new DataOutputStream(clientSocket2.getOutputStream());
    DataInputStream clientInput2 = new DataInputStream(clientSocket2.getInputStream());
    new Thread(new ClientHandler(serverSideSocket2, chatServer)).start();

    connectClient("sender");
    connectClientWithStreams(clientOutput2, clientInput2, "receiver");

    String message = "Hello receiver!";
    sendDirectMessage("sender", "receiver", message);
    verifyDirectMessageReceived(clientInput2, "sender", message);

    String response = "Hi sender!";
    sendDirectMessageWithStreams(clientOutput2, "receiver", "sender", response);
    verifyDirectMessageReceived(clientInput, "receiver", response);
  }

  @Test
  void testMultipleFailedMessages() throws IOException {
    connectClient("user1");

    for (int i = 0; i < 5; i++) {
      clientOutput.writeInt(999 + i);
      clientOutput.flush();

      int responseType = clientInput.readInt();
      int messageLength = clientInput.readInt();
      byte[] messageBytes = new byte[messageLength];
      clientInput.readFully(messageBytes);

      assertEquals(MessageType.FAILED_MESSAGE, responseType);
      assertTrue(new String(messageBytes).contains("Unknown message type"));
    }
  }

  private void connectClientWithStreams(DataOutputStream output, DataInputStream input,
      String username)
      throws IOException {
    byte[] usernameBytes = username.getBytes(StandardCharsets.UTF_8);
    output.writeInt(MessageType.CONNECT_MESSAGE);
    output.writeInt(usernameBytes.length);
    output.write(usernameBytes);
    output.flush();

    input.readInt();
    input.readBoolean();
    int messageLength = input.readInt();
    input.readFully(new byte[messageLength]);
  }

  private void sendDirectMessage(String sender, String recipient, String message)
      throws IOException {
    clientOutput.writeInt(MessageType.DIRECT_MESSAGE);
    clientOutput.writeInt(sender.length());
    clientOutput.write(sender.getBytes());
    clientOutput.writeInt(recipient.length());
    clientOutput.write(recipient.getBytes());
    clientOutput.writeInt(message.length());
    clientOutput.write(message.getBytes());
    clientOutput.flush();
  }

  private void sendDirectMessageWithStreams(DataOutputStream output, String sender,
      String recipient,
      String message) throws IOException {
    output.writeInt(MessageType.DIRECT_MESSAGE);
    output.writeInt(sender.length());
    output.write(sender.getBytes());
    output.writeInt(recipient.length());
    output.write(recipient.getBytes());
    output.writeInt(message.length());
    output.write(message.getBytes());
    output.flush();
  }

  private void verifyDirectMessageReceived(DataInputStream input, String expectedSender,
      String expectedMessage) throws IOException {
    int messageType = input.readInt();
    int senderLength = input.readInt();
    byte[] senderBytes = new byte[senderLength];
    input.readFully(senderBytes);
    int messageLength = input.readInt();
    byte[] messageBytes = new byte[messageLength];
    input.readFully(messageBytes);

    assertEquals(MessageType.DIRECT_MESSAGE, messageType);
    assertEquals(expectedSender, new String(senderBytes));
    assertEquals(expectedMessage, new String(messageBytes));
  }

  private void verifyBroadcastReceived(DataInputStream input, String expectedSender,
      String expectedMessage) throws IOException {
    int messageType = input.readInt();
    int senderLength = input.readInt();
    byte[] senderBytes = new byte[senderLength];
    input.readFully(senderBytes);
    int messageLength = input.readInt();
    byte[] messageBytes = new byte[messageLength];
    input.readFully(messageBytes);

    assertEquals(MessageType.BROADCAST_MESSAGE, messageType);
    assertEquals(expectedSender, new String(senderBytes));
    assertEquals(expectedMessage, new String(messageBytes));
  }

  @Test
  void testEqualsWithAllCombinations() throws IOException {
    ClientHandler handler1 = new ClientHandler(serverSideSocket, chatServer);
    ClientHandler handler2 = new ClientHandler(serverSideSocket, chatServer);

    // Test reflexivity
    assertEquals(handler1, handler1);

    // Test symmetry
    assertNotEquals(handler1, handler2);
    assertNotEquals(handler2, handler1);

    // Test with null
    assertNotEquals(null, handler1);

    // Test with different type
    assertNotEquals(handler1, "not a handler");

    // Test with different socket
    ClientHandler handler3 = new ClientHandler(new Socket(), chatServer);
    assertNotEquals(handler1, handler3);

    // Test with different server
    ClientHandler handler4 = new ClientHandler(serverSideSocket, new ChatServer(9999));
    assertNotEquals(handler1, handler4);
  }

  @Test
  void testInsultMessageSuccess() throws IOException {
    String sender = "sender";
    String recipient = "recipient";
    connectClient(sender);

    Socket clientSocket2 = new Socket("localhost", serverSocket.getLocalPort());
    Socket serverSideSocket2 = serverSocket.accept();
    DataOutputStream clientOutput2 = new DataOutputStream(clientSocket2.getOutputStream());
    DataInputStream clientInput2 = new DataInputStream(clientSocket2.getInputStream());
    new Thread(new ClientHandler(serverSideSocket2, chatServer)).start();

    connectClientWithStreams(clientOutput2, clientInput2, recipient);

    clientOutput.writeInt(MessageType.SEND_INSULT);
    clientOutput.writeInt(sender.length());
    clientOutput.write(sender.getBytes());
    clientOutput.writeInt(recipient.length());
    clientOutput.write(recipient.getBytes());
    clientOutput.flush();
    clientSocket2.close();
  }

  @Test
  void testAddClientFailure() throws IOException {
    String invalidUsername = "testUser";
    chatServer.addClient(invalidUsername, clientHandler);
    clientOutput.writeInt(MessageType.CONNECT_MESSAGE);
    byte[] usernameBytes = invalidUsername.getBytes(StandardCharsets.UTF_8);
    clientOutput.writeInt(usernameBytes.length);
    clientOutput.write(usernameBytes);
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int messageLength = clientInput.readInt();
    byte[] messageBytes = new byte[messageLength];
    clientInput.readFully(messageBytes);
    String errorMessage = new String(messageBytes, StandardCharsets.UTF_8);

    assertEquals(MessageType.FAILED_MESSAGE, responseType);
    assertTrue(errorMessage.contains("Username already exists or is invalid."));
  }

  @Test
  void testSendQueryResponseAllCases() throws IOException {
    // Test empty list
    connectClient("testUser");
    clientOutput.writeInt(MessageType.QUERY_CONNECTED_USERS);
    clientOutput.writeInt("testUser".length());
    clientOutput.write("testUser".getBytes());
    clientOutput.flush();

    int responseType = clientInput.readInt();
    int userCount = clientInput.readInt();
    assertEquals(MessageType.QUERY_USER_RESPONSE, responseType);
    assertEquals(0, userCount);

    Socket clientSocket2 = new Socket("localhost", serverSocket.getLocalPort());
    Socket serverSideSocket2 = serverSocket.accept();
    DataOutputStream clientOutput2 = new DataOutputStream(clientSocket2.getOutputStream());
    DataInputStream clientInput2 = new DataInputStream(clientSocket2.getInputStream());
    new Thread(new ClientHandler(serverSideSocket2, chatServer)).start();

    connectClientWithStreams(clientOutput2, clientInput2, "user2");

    clientOutput.writeInt(MessageType.QUERY_CONNECTED_USERS);
    clientOutput.writeInt("testUser".length());
    clientOutput.write("testUser".getBytes());
    clientOutput.flush();

    responseType = clientInput.readInt();
    userCount = clientInput.readInt();
    assertEquals(MessageType.QUERY_USER_RESPONSE, responseType);
    assertEquals(1, userCount);

    int usernameLength = clientInput.readInt();
    byte[] usernameBytes = new byte[usernameLength];
    clientInput.readFully(usernameBytes);
    assertEquals("user2", new String(usernameBytes));

    // Test list with multiple users
    Socket clientSocket3 = new Socket("localhost", serverSocket.getLocalPort());
    Socket serverSideSocket3 = serverSocket.accept();
    DataOutputStream clientOutput3 = new DataOutputStream(clientSocket3.getOutputStream());
    DataInputStream clientInput3 = new DataInputStream(clientSocket3.getInputStream());
    new Thread(new ClientHandler(serverSideSocket3, chatServer)).start();

    connectClientWithStreams(clientOutput3, clientInput3, "user3");

    clientOutput.writeInt(MessageType.QUERY_CONNECTED_USERS);
    clientOutput.writeInt("testUser".length());
    clientOutput.write("testUser".getBytes());
    clientOutput.flush();

    responseType = clientInput.readInt();
    userCount = clientInput.readInt();
    assertEquals(MessageType.QUERY_USER_RESPONSE, responseType);
    assertEquals(2, userCount);

    for (int i = 0; i < userCount; i++) {
      usernameLength = clientInput.readInt();
      usernameBytes = new byte[usernameLength];
      clientInput.readFully(usernameBytes);
      String username = new String(usernameBytes);
      assertTrue(username.equals("user2") || username.equals("user3"));
    }
  }
}