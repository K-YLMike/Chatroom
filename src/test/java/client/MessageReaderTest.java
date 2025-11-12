package client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.ChatServer;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MessageReaderTest {

  Driver driver;
  MessageReader reader;
  MessageReader reader2;

  @BeforeEach
  void setUp() throws IOException {
    driver = new Driver();
    reader = MessageReader.getInstance(driver);
    reader2 = MessageReader.getInstance();
  }


  @Test
  void testEquals() {
    assertEquals(reader, reader2);
  }

  @Test
  void testNotEquals() {
    assertNotEquals(reader, new Object());
  }

  @Test
  void testHashCode() {
    assertEquals(reader.hashCode(), reader2.hashCode());
  }

  @Test
  void testToString() {
    assertEquals(reader.toString(), reader2.toString());
  }
}