package client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ServerListenerTest {

  Driver driver;
  ServerListener listener;
  ServerListener listener2;
  ServerListener listener3;

  @BeforeEach
  void setUp() {
    this.driver = new Driver();
    this.listener = new ServerListener(driver);
    this.listener2 = new ServerListener(driver);
    this.listener3 = new ServerListener(null);
  }

  @Test
  void equals() {
    assertEquals(listener, listener2);
    // null
    assertNotEquals(null, listener);
    // object
    assertNotEquals(new Object(), listener);
    // driver
    assertNotEquals(listener, listener3);
  }

  @Test
  void testEquals() {
    assertEquals(listener, listener);
  }

  @Test
  void testNotEqualsNull() {
    assertNotEquals(listener, null);
  }

  @Test
  void testNotEqualsDifferentClass() {
    assertNotEquals(listener, new Object());
  }

  @Test
  void testNotEqualsDifferentDriver() {
    assertNotEquals(listener, listener3);
  }

  @Test
  void testNashCode() {
    assertEquals(listener.hashCode(), listener2.hashCode());
  }

  @Test
  void testToString() {
    assertEquals(listener.toString(), listener2.toString());
  }
}