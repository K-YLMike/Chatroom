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

class DriverTest {

  int port = 2345;

  InputStream in;
  final AtomicBoolean isServerOn = new AtomicBoolean(false);


  // initiate the server
  ChatServer server = new ChatServer(port);

  Thread serverThread = new Thread(new ServerRunnable());

  @BeforeEach
  void setUp() {
    synchronized (isServerOn) {
      isServerOn.set(false);

      while (!isServerOn.get()) {
        try {
          serverThread.start();
        } catch (Exception e) {
          isServerOn.set(true);
        }
      }
    }
  }

  @AfterEach
  void tearDown() {
    // clear the instance of message reader
    if (MessageReader.getInstance() != null) {
      MessageReader.getInstance().clear();
    }
    server.shutdown();
  }

  public class ServerRunnable implements Runnable {

    @Override
    public void run() {
      server.start();
    }
  }

  @Test
  void testLogin() {
    String typing = "user\nwho\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testBroadCastWithAt() {
    String typing = "user\n@all helloworld\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testInvalidUsername() {
    String typing = "\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (NullPointerException | InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testBroadCastWithoutAt() {
    String typing = "user\nwho\nhelloworld\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testBoardCastOthersFail() {
    String typing = "user\n@user2 helloworld\nlogoff\n";

    Driver driver = new Driver();
    Driver driver2 = new Driver();
    driver.connect(port);
    driver2.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (Exception e) {
      return;
    }
  }

  @Test
  void testBoardCastEmpty() {
    String typing = "user\n@user\nlogoff\n";

    Driver driver = new Driver();
    Driver driver2 = new Driver();
    driver.connect(port);
    driver2.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (Exception e) {
      return;
    }
  }

  @Test
  void testDirect() {
    String typing = "user\n@user helloworld\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testInsult() {
    String typing = "user\n!user\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testWho() {
    String typing = "user\nwho\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }

  @Test
  void testHelp() {
    String typing = "user\n?\nlogoff\n";

    Driver driver = new Driver();
    driver.connect(port);

    in = new ByteArrayInputStream(typing.getBytes());
    System.setIn(in);

    try {
      driver.communicate();
    } catch (InterruptedException | IOException e) {
      return;
    }
  }
}