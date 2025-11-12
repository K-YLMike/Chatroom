package client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.ChatServer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class InterfaceTest {

  int port = 7000;

  InputStream in;
  AtomicBoolean isServerOn = new AtomicBoolean(false);

  // initiate the server
  ChatServer server = new ChatServer(port);

  Thread serverThread = new Thread(new ServerRunnable());

  @BeforeEach
  void setUp() throws Exception {
    isServerOn.set(false);

    while (!isServerOn.get()) {
      try {
        serverThread.start();
      } catch (Exception e) {
        isServerOn.set(true);
      }
    }
  }

  @AfterEach
  void tearDown() throws Exception {
    // clear the instance of message reader
    if (MessageReader.getInstance() != null) {
      MessageReader.getInstance().clear();
    }
//    server.shutdown();
    isServerOn.set(false);
  }

  public class ServerRunnable implements Runnable {

    @Override
    public void run() {
      server.start();
    }
  }

  @Test
  void testReadInput() {
    try {
      String typing = port + "\nuser\nlogoff\n";

      in = new ByteArrayInputStream(typing.getBytes());
      System.setIn(in);

      Interface.readInput();
    } catch (Exception e) {
      return;
    }
  }

  @Test
  void testReadInputWrongPortNumber() {
    try {
      String typing = "3000\n" + port + "\nuser\nlogoff\n";

      in = new ByteArrayInputStream(typing.getBytes());
      System.setIn(in);

      Interface.readInput();
    } catch (Exception e) {
      return;
    }
  }

  @Test
  void testReadInputEmptyString() {
    try {
      String typing = "\n";

      in = new ByteArrayInputStream(typing.getBytes());
      System.setIn(in);

      Interface.readInput();
    } catch (Exception e) {
      return;
    }
  }
}