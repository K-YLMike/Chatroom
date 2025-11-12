package client;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.SocketException;
import java.util.Objects;

import utils.StyleType;
import utils.MessageType;
import utils.CommandType;

import javax.swing.text.Style;

/**
 * The server listener class, by its name, listening to whatever data sent from the server
 */
public class ServerListener implements Runnable {

  private final Driver driver;

  /**
   * Constructor of server listener
   *
   * @param driver the driver that initiates this listener as a thread
   */
  public ServerListener(Driver driver) {
    this.driver = driver;
  }

  /**
   * Run the server listener from spying on the socket data input stream
   */
  @Override
  public void run() {
    MessageReader messageReader = MessageReader.getInstance();
    DataInputStream in = driver.getIn();
    // listening to server response
    Message message = new Message();
    while (driver.getIsConnected()) {
      try {
        message = messageReader.readFromServer(in);
        showMessage(message, messageReader);
      } catch (IOException e) {
        if (!message.getMessage().contains(CommandType.SERVER_FULL)) {
          System.out.printf(Constant.WARNING_SERVER_SHUTDOWN, StyleType.ANSI_YELLOW,
              StyleType.ANSI_RESET);
        }
        try {
          closeIOApplications();
          driver.setIsConnected(false);
        } catch (IOException ex) {
          System.out.println(ex.getMessage());
        }
      }
    }
  }

  /**
   * Distribute the message to different actions according to its type
   *
   * @param message       the message that contains all information sent from the server
   * @param messageReader the message reader that stores login status and username
   * @throws IOException exception occurred when closing I/0 objects
   */
  private void showMessage(Message message, MessageReader messageReader) throws IOException {

    String time = driver.printTime();

    switch (message.getMessageType()) {

      case MessageType.CONNECT_RESPONSE:
        System.out.println(message.getMessage());
        // set to the opposite of the current login status
        if (message.isSuccess()) {
          messageReader.setLogin(!messageReader.isLogin());
          if (!messageReader.isLogin()) {
            // close application when logged off
            driver.setIsConnected(false);
            closeIOApplications();
          }
        }
        driver.setIsLoading(false);

        break;

      case MessageType.QUERY_USER_RESPONSE:
        System.out.printf(Constant.INFO_USERS_ONLINE, StyleType.ANSI_UNDERLINE,
            StyleType.ANSI_RESET);
        String usersOnline = String.join(CommandType.WHITESPACE, message.getUsersOnline());
        System.out.println(usersOnline);
        break;

      case MessageType.BROADCAST_MESSAGE:
        // check if it is insult
        if (message.getMessage().matches(CommandType.INSULT_MESSAGE_MATCH)) {
          System.out.printf(Constant.INFO_INSULT, StyleType.ANSI_RED, time, message.getMessage(),
              StyleType.ANSI_RESET);
        } else {
          if (message.getSender().equals(messageReader.getUsername()))
          // broadcast message sent by you
          {
            System.out.printf(Constant.INFO_BROADCAST, StyleType.ANSI_GREEN, time,
                message.getSender(), StyleType.ANSI_RESET, message.getMessage());
          } else
          // broadcast message sent by others
          {
            System.out.printf(Constant.INFO_BROADCAST, StyleType.ANSI_CYAN, time,
                message.getSender(), StyleType.ANSI_RESET, message.getMessage());
          }
        }

        break;

      case MessageType.DIRECT_MESSAGE:
        System.out.printf(Constant.INFO_DIRECT, StyleType.ANSI_CYAN, time, message.getSender(),
            StyleType.ANSI_GREY, StyleType.ANSI_RESET, message.getMessage());
        break;

      case MessageType.FAILED_MESSAGE:
        boolean isServerFull = message.getMessage().contains(CommandType.SERVER_FULL);
        if (isServerFull) {
          System.out.println();
        }
        System.out.printf(Constant.GENERAL_WARNING, StyleType.ANSI_YELLOW, message.getMessage(),
            StyleType.ANSI_RESET);
        if (isServerFull) {
          System.out.print(StyleType.ANSI_YELLOW);
          System.out.printf(Constant.REQUEST_ENTER, StyleType.ANSI_RESET);
        }
        driver.setIsLoading(false);
        break;
    }

    if (messageReader.isLogin() && message.getMessageType() != MessageType.CONNECT_RESPONSE) {

      driver.printUsername(messageReader);
    }
  }

  /**
   * Close all I/O applications
   *
   * @throws IOException exception occurred when closing I/0 objects
   */
  private void closeIOApplications() throws IOException {

    driver.setIsConnected(false);
    driver.getSocket().close();
    driver.getOut().close();
    driver.getIn().close();
  }

  /**
   * Whether this server listener equals to another object
   *
   * @param o another object
   * @return a boolean indicating the equality
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ServerListener that = (ServerListener) o;
    return Objects.equals(driver, that.driver);
  }

  /**
   * return the hashcode of the event listener
   *
   * @return the hashcode of the event listener
   */
  @Override
  public int hashCode() {
    return Objects.hashCode(driver);
  }

  /**
   * return the string of the event listener
   *
   * @return the string of the event listener
   */
  @Override
  public String toString() {
    return "ServerListener{" +
        "driver=" + driver +
        '}';
  }
}
