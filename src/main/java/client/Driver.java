package client;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import utils.CommandType;
import utils.StyleType;

import static java.lang.String.format;

/**
 * Driver class contains all the logics interacting with user inputs after login and other I/O
 * classes
 */
public class Driver {

  private Socket socket;
  private DataInputStream in;
  private DataOutputStream out;
  private final AtomicBoolean isConnected;
  private final AtomicBoolean isLoading;
  private final SimpleDateFormat sdfDate;

  /**
   * Constructor of driver class
   */
  public Driver() {
    this.isConnected = new AtomicBoolean(false);
    this.isLoading = new AtomicBoolean(false);
    this.sdfDate = new SimpleDateFormat(Constant.FORMAT_TIME);
  }

  /**
   * Connect the client with a server with specified port number in localhost through sockets
   *
   * @param portNumber the port number socket is looking into
   * @return a boolean indicating the status of the connection with the server
   */
  public boolean connect(int portNumber) {
    try {
      socket = new Socket(Constant.LOCALHOST, portNumber);
      out = new DataOutputStream(socket.getOutputStream());
      in = new DataInputStream(socket.getInputStream());
    } catch (IOException e) {
      System.out.println(Constant.ERR_CONNECTION);
      return false;
    }
    System.out.println(Constant.GOOD_CONNECTION);
    setIsConnected(true);
    return true;
  }

  /**
   * Manages the communication process between the client and the server by exchanging protocols
   *
   * @throws IOException          the socket exception when it got turned off when the client is
   *                              login
   * @throws InterruptedException throws when Ctrl C terminates the application
   */
  public void communicate() throws IOException, InterruptedException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
    MessageReader messageReader = MessageReader.getInstance(this);
    String fromUser;

    Thread serverListener = new Thread(new ServerListener(this));
    serverListener.start();

    // enter username to join the server
    String username = null;

    if (isConnected.get()) {
      while (!messageReader.isLogin()) {
        System.out.printf(Constant.REQUEST_USERNAME, StyleType.ANSI_GREEN);
        username = reader.readLine();

        if (!isConnected.get()) {
          break;
        }

        if (isConnected.get() && isUsernameValid(username)) {
          messageReader.readFromUser(username);

          System.out.printf(Constant.LOADING_LOGIN, StyleType.ANSI_RESET);
          while (isLoading.get()) {
            // wait until it finished loading
          }
        } else {
          System.out.printf(Constant.WARNING_USERNAME,
              StyleType.ANSI_YELLOW, StyleType.ANSI_RESET);
        }
      }

      if (messageReader.isLogin()) {
        System.out.printf(Constant.GOOD_LOGIN, StyleType.ANSI_GREEN, username,
            StyleType.ANSI_RESET);
        System.out.printf(Constant.WARNING_HELP, StyleType.ANSI_YELLOW, StyleType.ANSI_RESET);
        printUsername(messageReader);
      }

      while (messageReader.isLogin()) {
        try {
          while (isLoading.get()) {
            // wait until it finished loading
          }

          // exit the program when received a connect response (disconnect) from the server
          if (!isConnected.get()) {
            break;
          }

          fromUser = reader.readLine();

          // exist the program when server shuts down
          if (!isConnected.get()) {
            break;
          }

          messageReader.readFromUser(fromUser);
        } catch (SocketException e) {
          break;
        }

      }
    }
    reader.close();
  }

  /**
   * print the username of the client
   *
   * @param messageReader message reader class where the username is stored
   */
  public void printUsername(MessageReader messageReader) {
    System.out.printf(Constant.INFO_USERNAME, StyleType.ANSI_GREEN, messageReader.getUsername(),
        StyleType.ANSI_RESET);
  }

  /**
   * print the time in the format hh:mm:ss
   *
   * @return a string of the time information
   */
  public String printTime() {
    Date now = new Date();
    return format(Constant.INFO_TIME, sdfDate.format(now));
  }

  /**
   * check the validity of the username input by user
   *
   * @param username username string from user input
   * @return a boolean indicating its validity
   */
  private boolean isUsernameValid(String username) {
    if (!username.matches(CommandType.USERNAME_MATCH)) {
      return false;
    }
    return !username.equals(CommandType.ALL);
  }

  /**
   * get the socket of the connection
   *
   * @return the socket of the connection
   */
  public Socket getSocket() {
    return socket;
  }

  /**
   * Return the data input stream listening to the server
   *
   * @return the data input stream listening to the server
   */
  public DataInputStream getIn() {
    return in;
  }

  /**
   * Return the data output stream forwards to the server
   *
   * @return the data output stream forwards to the server
   */
  public DataOutputStream getOut() {
    return out;
  }

  /**
   * Return the status of connection
   *
   * @return the status of connection
   */
  public boolean getIsConnected() {
    return isConnected.get();
  }

  /**
   * Set the status of connection
   *
   * @param isConnected the new status of connection
   */
  public void setIsConnected(boolean isConnected) {
    this.isConnected.set(isConnected);
  }

  /**
   * Set the status of is loading (the status indicates whether the program is waiting for the
   * server to respond)
   *
   * @param isLoading the new status of is loading
   */
  public void setIsLoading(boolean isLoading) {
    this.isLoading.set(isLoading);
  }
}
