package client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

  Message m;
  Message m2; // same as m
  Message m3; // diff: message type
  Message m4; // diff: success
  Message m5; // diff: message
  Message m6; // diff: sender
  Message m7; // diff: usersOnline

  @BeforeEach
  void setUp() {
    m = new Message();
    m2 = new Message();
    m3 = new Message();
    m3.setMessageType(1);
    m4 = new Message();
    m4.setSuccess(true);
    m5 = new Message();
    m5.setMessage("hi");
    m6 = new Message();
    m6.setSender("foo");
    m7 = new Message();
    m7.setUsersOnline(new String[]{"foo"});
  }

  @Test
  void testEquals() {
    assertEquals(m, m2);
  }

  @Test
  void testEqualsSelf() {
    assertEquals(m, m);
  }

  @Test
  void testNotEqualsNull() {
    assertNotEquals(m, null);
  }

  @Test
  void testNotEqualsObject() {
    assertNotEquals(m, new Object());
  }

  @Test
  void testNotEqualsMessageType() {
    assertNotEquals(m, m3);
  }

  @Test
  void testNotEqualsSuccess() {
    assertNotEquals(m, m4);
  }

  @Test
  void testNotEqualsMessage() {
    assertNotEquals(m, m5);
  }

  @Test
  void testNotEqualsSender() {
    assertNotEquals(m, m6);
  }

  @Test
  void testNotEqualsUsersOnline() {
    assertNotEquals(m, m7);
  }

  @Test
  void testHashCode() {
    assertEquals(m.hashCode(), m2.hashCode());
  }

  @Test
  void testToString() {
    assertEquals(m.toString(), m2.toString());
  }
}