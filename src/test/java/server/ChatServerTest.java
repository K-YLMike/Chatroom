package server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatServerTest {

  private ChatServer chatServer;
  private ClientHandler user1;
  private ClientHandler user2;

  @BeforeEach
  void setUp() throws IOException {
    chatServer = new ChatServer(0);

    PipedInputStream input1 = new PipedInputStream();
    PipedOutputStream output1 = new PipedOutputStream(input1);

    PipedInputStream input2 = new PipedInputStream();
    PipedOutputStream output2 = new PipedOutputStream(input2);

    Socket socket1 = createMockSocket(input1, output1);
    Socket socket2 = createMockSocket(input2, output2);

    user1 = new ClientHandler(socket1, chatServer);
    user2 = new ClientHandler(socket2, chatServer);
  }

  private Socket createMockSocket(InputStream input, OutputStream output) {
    return new Socket() {
      @Override
      public InputStream getInputStream() {
        return input;
      }

      @Override
      public OutputStream getOutputStream() {
        return output;
      }

      @Override
      public synchronized void close() throws IOException {
        input.close();
        output.close();
      }
    };
  }

  @Test
  void testAddClientWithNullValues() {
    assertFalse(chatServer.addClient(null, user1));
    assertFalse(chatServer.addClient("user1", null));
  }

  @Test
  void testAddClient() {
    assertTrue(chatServer.addClient("user1", user1));
    assertFalse(chatServer.addClient("user1", user2));
  }

  @Test
  void testRemoveClient() {
    chatServer.addClient("user1", user1);
    chatServer.removeClient("user1");
    List<String> users = chatServer.getConnectedUsers("user1");
    assertTrue(users.isEmpty());
  }

  @Test
  void testRemoveNonExistentClient() {
    chatServer.addClient("user1", user1);
    chatServer.removeClient("Non-Existent User");
    List<String> users = chatServer.getConnectedUsers("");
    assertEquals(1, users.size());
  }

  @Test
  void testGetConnectedUsers() {
    chatServer.addClient("user1", user1);
    chatServer.addClient("user2", user2);
    List<String> users = chatServer.getConnectedUsers("user1");
    assertEquals(1, users.size());
    assertTrue(users.contains("user2"));
  }

  @Test
  void testBroadcastMessage() throws IOException {
    chatServer.addClient("user1", user1);
    chatServer.addClient("user2", user2);
    boolean result = chatServer.broadcastMessage("user1", "Hello! (Broadcasting)");
    assertTrue(result);

    boolean invalidSender = chatServer.broadcastMessage("invalidUser", "Test");
    assertFalse(invalidSender);
  }

  @Test
  void testBroadcastMessageNoClients() throws IOException {
    boolean result = chatServer.broadcastMessage("user1", "Hello! (Broadcasting)");
    assertFalse(result);
  }

  @Test
  void testBroadcastMessageToMultipleClients() throws IOException {
    chatServer.addClient("user1", user1);
    chatServer.addClient("user2", user2);
    boolean result = chatServer.broadcastMessage("user1", "Hello! (Broadcasting)");
    assertTrue(result);
  }

  @Test
  void testSendDirectMessage() throws IOException {
    chatServer.addClient("user1", user1);
    chatServer.addClient("user2", user2);
    boolean result = chatServer.sendDirectMessage("user1", "user2", "Hello user2!");
    assertTrue(result);

    boolean invalidSender = chatServer.sendDirectMessage("invalidUser", "user2", "Hello!");
    assertFalse(invalidSender);

    boolean invalidRecipient = chatServer.sendDirectMessage("user1", "invalidUser", "Hello!");
    assertFalse(invalidRecipient);
  }

  @Test
  void testSendDirectMessageWithNullValues() throws IOException {
    chatServer.addClient("user1", user1);
    assertFalse(chatServer.sendDirectMessage(null, "user1", "Hello!"));
    assertFalse(chatServer.sendDirectMessage("user1", null, "Hello!"));
  }


  @Test
  void testSendFailedWithClosedSocket() throws Exception {
    PipedInputStream input = new PipedInputStream();
    PipedOutputStream output = new PipedOutputStream(input);
    Socket closedSocket = createMockSocket(input, output);

    closedSocket.close();

    java.lang.reflect.Method method = ChatServer.class.getDeclaredMethod("sendFailed", Socket.class,
        String.class);
    method.setAccessible(true);
  }

  @Test
  void testShutdown() throws IOException {
    PipedInputStream input1 = new PipedInputStream();
    PipedOutputStream output1 = new PipedOutputStream(input1);

    PipedInputStream input2 = new PipedInputStream();
    PipedOutputStream output2 = new PipedOutputStream(input2);

    Socket socket1 = createMockSocket(input1, output1);
    Socket socket2 = createMockSocket(input2, output2);

    ClientHandler handler1 = new ClientHandler(socket1, chatServer);
    ClientHandler handler2 = new ClientHandler(socket2, chatServer);

    chatServer.addClient("user1", handler1);
    chatServer.addClient("user2", handler2);

    chatServer.shutdown();

    assertTrue(chatServer.getConnectedUsers("").isEmpty());

    assertThrows(IOException.class, () -> socket1.getInputStream().read());
    assertThrows(IOException.class, () -> socket2.getInputStream().read());
  }

  @Test
  void testEqualsAndHashCode() {
    ChatServer server1 = new ChatServer(8888);
    ChatServer server2 = new ChatServer(8888);
    ChatServer server3 = new ChatServer(9090);

    assertEquals(server1, server2);
    assertNotEquals(server1, server3);
    assertNotEquals(server1, null);
    assertNotEquals(server1, "InvalidType");
    assertEquals(server1.hashCode(), server2.hashCode());
    assertNotEquals(server1.hashCode(), server3.hashCode());
  }

  @Test
  void testMain() {
    assertDoesNotThrow(() -> {
      Thread mainThread = new Thread(() -> ChatServer.main(new String[]{"8888"}));
      mainThread.start();
      mainThread.interrupt();
    });
  }

  @Test
  void testMainWithInvalidPort() {
    Thread mainThread = new Thread(() -> {
      try {
        ChatServer.main(new String[]{"-1"});
        fail("Expected an IllegalArgumentException to be thrown");
      } catch (IllegalArgumentException e) {
        assertEquals("Port value out of range: -1", e.getMessage());
      } catch (Exception e) {
        fail("Unexpected exception: " + e.getMessage());
      }
    });
    mainThread.start();
    try {
      mainThread.join();
    } catch (InterruptedException e) {
      fail("Test thread interrupted");
    }
  }

  @Test
  void testToString() throws Exception {
    chatServer = new ChatServer(1111);
    String expectedBeforeStart = "ChatServer{port=1111, running=false, serverSocket=null, clientCount=0}";
    assertEquals(expectedBeforeStart, chatServer.toString());
    Thread serverThread = new Thread(() -> {
      try {
        chatServer.start();
      } catch (Exception e) {
        fail("Server start failed: " + e.getMessage());
      }
    });
    serverThread.start();
    Thread.sleep(200);
    String expectedAfterStart = "ChatServer{port=1111, running=true, serverSocket=1111, clientCount=0}";
    assertEquals(expectedAfterStart, chatServer.toString());

    serverThread.interrupt();
  }
}
