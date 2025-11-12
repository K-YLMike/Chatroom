package client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import utils.StyleType;
import utils.CommandType;
import utils.MessageType;

/**
 * The message reader class converts user input to protocols and vice versa
 */
public class MessageReader {

  private static MessageReader instance;
  private final Driver driver;
  private final Pattern patternAtTo;
  private final Pattern patternInsultTo;
  private String username;
  private byte[] usernameBytes;
  private final AtomicBoolean isLogin;

  /**
   * Constructor of message reader class
   *
   * @param driver the driver that initiates the message reader instance
   */
  private MessageReader(Driver driver) {
    this.driver = driver;
    this.patternAtTo = Pattern.compile(CommandType.FIND_AT_TO);
    this.patternInsultTo = Pattern.compile(CommandType.FIND_INSULT_TO);
    this.isLogin = new AtomicBoolean(false);
  }

  /**
   * Get the instance of message reader
   *
   * @return the instance of message reader
   */
  public static MessageReader getInstance() {
    return instance;
  }

  /**
   * Initiate and get the instance of message reader
   *
   * @param driver the driver that initiates the instance of the message reader
   * @return the instance of message reader
   */
  public static MessageReader getInstance(Driver driver) {
    if (instance == null) {
      instance = new MessageReader(driver);
    }
    return instance;
  }

  /**
   * Prepare the protocol that will forward to the server
   *
   * @param messageType the message type
   * @throws IOException exception occurred when write to the data output stream
   */
  public void prepare(int messageType) throws IOException {
    prepare(messageType, "", "");
  }

  /**
   * Prepare the protocol that will forward to the server
   *
   * @param messageType the message type
   * @param message     the message sent with the protocol
   * @throws IOException exception occurred when write to the data output stream
   */
  public void prepare(int messageType, String message) throws IOException {
    prepare(messageType, message, "");
  }

  /**
   * Prepare the protocol that will forward to the server
   *
   * @param messageType the message type
   * @param message     the message sent with the protocol
   * @param recipient   the receiver of this message
   * @throws IOException exception occurred when write to the data output stream
   */
  public void prepare(int messageType, String message, String recipient)
      throws IOException {

    DataOutputStream out = driver.getOut();

    if (!MessageType.MESSAGE_TYPES_IGNORE.contains(messageType)) {
      out.writeInt(messageType);
    }

    switch (messageType) {
      case MessageType.CONNECT_MESSAGE:
        // connect message - 19
        out.writeInt(message.length());
        usernameBytes = getBytes(message);
        username = message;
        out.write(usernameBytes);
        break;
      case MessageType.DISCONNECT_MESSAGE:
        // disconnect message - 21
        out.writeInt(usernameBytes.length);
        out.write(usernameBytes);
        break;
      case MessageType.QUERY_CONNECTED_USERS:
        // query connected users - 22
        out.writeInt(usernameBytes.length);
        out.write(usernameBytes);
        break;
      case MessageType.GET_HELP:
        // list all commands - ?
        printAllCommands();
        driver.printUsername(this);
        break;
      case MessageType.BROADCAST_MESSAGE:
        // broadcast message - 24
        out.writeInt(usernameBytes.length);
        out.write(usernameBytes);
        out.writeInt(message.length());
        out.write(getBytes(message));
        driver.printUsername(this);
        break;
      case MessageType.DIRECT_MESSAGE:
        // direct message - 25
        out.writeInt(usernameBytes.length);
        out.write(usernameBytes);
        out.writeInt(recipient.length());
        out.write(getBytes(recipient));
        out.writeInt(message.length());
        out.write(getBytes(message));
        driver.printUsername(this);
        break;
      case MessageType.SEND_INSULT:
        // send insult - 27
        out.writeInt(usernameBytes.length);
        out.write(usernameBytes);
        out.writeInt(recipient.length());
        out.write(getBytes(recipient));
        break;
    }

    if (!MessageType.MESSAGE_TYPES_IGNORE.contains(messageType)) {
      out.flush();
    }
  }

  /**
   * Convert output stream from the server and execute its request (print out if required)
   *
   * @param streamFromServer the data input stream listening to the server
   * @return a Message class contains all information from the data stream
   * @throws IOException exception occurred when reading from the data stream
   */
  public Message readFromServer(DataInputStream streamFromServer) throws IOException {

    // protocol format: [messageType], ...
    int messageType = streamFromServer.readInt();
    int byteLength;

    Message message = new Message();
    message.setMessageType(messageType);

    switch (messageType) {

      case MessageType.CONNECT_RESPONSE:
        // connect/disconnect response - 20
        message.setSuccess(streamFromServer.readBoolean());
        byteLength = streamFromServer.readInt();
        message.setMessage(getString(byteLength, streamFromServer));
        break;

      case MessageType.QUERY_USER_RESPONSE:
        // query user response - 23
        int userNum = streamFromServer.readInt();
        String[] users = new String[userNum];
        for (int i = 0; i < userNum; i++) {
          byteLength = streamFromServer.readInt();
          users[i] = getString(byteLength, streamFromServer);
        }
        message.setUsersOnline(users);
        break;

      case MessageType.BROADCAST_MESSAGE:
        // broadcast message - 24

      case MessageType.DIRECT_MESSAGE:
        // direct message - 25
        byteLength = streamFromServer.readInt();
        message.setSender(getString(byteLength, streamFromServer));
        byteLength = streamFromServer.readInt();
        message.setMessage(getString(byteLength, streamFromServer));
        break;

      case MessageType.FAILED_MESSAGE:
        // failed message - 26
        byteLength = streamFromServer.readInt();
        message.setMessage(getString(byteLength, streamFromServer));
        break;
    }

    return message;
  }

  /**
   * Fetch the user input and find the right message type for it
   *
   * @param fromUser the string from user input
   * @throws IOException exception from Prepare() method
   */
  public void readFromUser(String fromUser) throws IOException {
    fromUser = fromUser.trim();

    if (driver.getIsConnected() && fromUser.isEmpty()) {
      emptyMessageWarning();

      return;
    }

    // login
    if (!isLogin.get()) {
      driver.setIsLoading(true);
      prepare(MessageType.CONNECT_MESSAGE, fromUser);
      return;
    }

    switch (fromUser) {
      // match "?"
      case CommandType.FIND_HELP -> {
        prepare(MessageType.GET_HELP);
        return;
      }

      // match "who"
      case CommandType.WHO -> {
        prepare(MessageType.QUERY_CONNECTED_USERS);
        return;
      }

      // match "logoff"
      case CommandType.LOG_OFF -> {
        driver.setIsLoading(true);
        prepare(MessageType.DISCONNECT_MESSAGE);
        return;
      }
    }

    // detect "!<user>"
    Matcher matcher = patternInsultTo.matcher(fromUser);
    String to;
    if (matcher.find()) {
      to = matcher.group(0);
      // fromUser is ignored in prepare() when send insult
      prepare(MessageType.SEND_INSULT, fromUser, to);
      return;
    }

    // split on the first whitespace encountered
    int firstWhiteSpace = fromUser.indexOf(CommandType.WHITESPACE);

    if (firstWhiteSpace > 0) {

      String command = fromUser.substring(0, firstWhiteSpace);
      String message = fromUser.substring(firstWhiteSpace + 1);

      // detect "@<all|user>"
      matcher = patternAtTo.matcher(command);
      if (matcher.find()) {
        to = matcher.group(0);
        if (to.equals(CommandType.ALL)) {
          // match "@all"
          prepare(MessageType.BROADCAST_MESSAGE, message);
        } else {
          // match "@<user>"
          prepare(MessageType.DIRECT_MESSAGE, message, to);
        }
        return;
      }
    } else {
      matcher = patternAtTo.matcher(fromUser);
      if (matcher.find()) {
        emptyMessageWarning();
        return;
      }
    }

    // if no command detected, send the message to all
    prepare(MessageType.BROADCAST_MESSAGE, fromUser);
  }

  /**
   * print all valid commands
   */
  private void printAllCommands() {
    String allCommands = Constant.INFO_COMMAND;

    System.out.println(allCommands);
  }

  /**
   * Get the bytes of a string in UTF-8 format
   *
   * @param message the message from user input
   * @return an array of byte that represents the message
   */
  private byte[] getBytes(String message) {
    return message.getBytes(StandardCharsets.UTF_8);
  }

  /**
   * Get the string of the message from an array of bytes
   *
   * @param byteLength the number of characters the string consists
   * @param in         the data input stream
   * @return a string of the message information
   * @throws IOException exception from reading the data stream
   */
  private String getString(int byteLength, DataInputStream in) throws IOException {
    byte[] messageBytes = new byte[byteLength];
    for (int i = 0; i < byteLength; i++) {
      messageBytes[i] = in.readByte();
    }
    return new String(messageBytes, StandardCharsets.UTF_8);
  }

  /**
   * print out the empty message warning when sending messages to the server
   */
  private void emptyMessageWarning() {
    System.out.printf(Constant.WARNING_EMPTY_MESSAGE, StyleType.ANSI_YELLOW, StyleType.ANSI_RESET);
    driver.printUsername(this);
  }

  /**
   * get the username
   *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Get the login status
   *
   * @return the login status
   */
  public boolean isLogin() {
    return isLogin.get();
  }

  /**
   * Set the login status
   *
   * @param login the login status
   */
  public void setLogin(boolean login) {
    isLogin.set(login);
  }

  /**
   * clear out the instance
   */
  public void clear() {
    instance = null;
  }

  /**
   * Whether the message reader equals to another object
   *
   * @param o another object
   * @return a boolean indicates the equality
   */
  @Override
  public boolean equals(Object o) {
    return this == o;
  }

  /**
   * return the hashcode of message reader
   *
   * @return the hashcode of the message reader
   */
  @Override
  public int hashCode() {
    return Objects.hashCode(driver);
  }

  /**
   * return the string of message reader
   *
   * @return the string of the message reader
   */
  @Override
  public String toString() {
    return "MessageReader{" +
        "driver=" + driver +
        '}';
  }
}
