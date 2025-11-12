package client;

/**
 * Constants used in client package
 */
public class Constant {
  // socket host
  /**
   * localhost string
   */
  public static final String LOCALHOST = "localhost";
  // time format
  /**
   * format of the time in the 24-hour base
   */
  public static final String FORMAT_TIME = "HH:mm:ss";
  // information
  /**
   * format of username information
   */
  public static final String INFO_USERNAME = "%s%s:%s ";
  /**
   * format of the time information
   */
  public static final String INFO_TIME = "[%s]";
  /**
   * helpful information of the all commands
   */
  public static final String INFO_COMMAND = """
      
      ?               list all commands
      logoff          log off from the server
      who             list all connected uses
      @<user>         send message to a specific user
                      - replace <user> with user_name
                      * send a message with no @ also broadcasts
      @all            send message to all users
      !<user>         send a insult message to a specific user
                      - replace <user> with user_name
      """;
  /**
   * format of the users online
   */
  public static final String INFO_USERS_ONLINE = "%sUsers online:%s\n";
  /**
   * format of the insult message
   */
  public static final String INFO_INSULT = "%s%s (Broadcast) %s%s\n";
  /**
   * format of the broadcast message
   */
  public static final String INFO_BROADCAST = "\n%s%s (Broadcast) %s: %s%s\n";
  /**
   * format of the direct message
   */
  public static final String INFO_DIRECT = "\n%s%s (Direct) %s%s says to you: %s%s\n";
  // request
  /**
   * request of the username
   */
  public static final String REQUEST_USERNAME = "Please enter your username: %s";
  /**
   * request of the port number
   */
  public static final String REQUEST_PORT_NUMBER = "Enter the server's port number: ";
  /**
   * request of the port number again
   */
  public static final String REQUEST_PORT_NUMBER_AGAIN = "Server is not found. Please try again: ";
  /**
   * request of ENTER input
   */
  public static final String REQUEST_ENTER = "Press ENTER to exit.%s";
  // loading
  /**
   * information of waiting for server response
   */
  public static final String LOADING_LOGIN = "%sWaiting for server to login...\n";
  // warning
  /**
   * general warning template
   */
  public static final String GENERAL_WARNING = "%s%s%s\n";
  /**
   * warning of invalid username
   */
  public static final String WARNING_USERNAME = """
      %sUsername is invalid. It should only contains A-Z, a-z and 0-9, and non-keywords
      Keyword lists: [ all ] %s
      """;
  /**
   * warning of empty message
   */
  public static final String WARNING_EMPTY_MESSAGE = "%sThe message is empty. Please enter again.%s\n";
  /**
   * warning of server shutdown
   */
  public static final String WARNING_SERVER_SHUTDOWN =
      "\n%sServer is shutting down, you are disconnected.\n" + REQUEST_ENTER;
  /**
   * warning of how to see all available commands
   */
  public static final String WARNING_HELP = "%sEnter ? to see all available commands.%s\n";
  // error
  /**
   * error of server with port number not found
   */
  public static final String ERR_CONNECTION = "Connection failed";
  /**
   * error of port number input
   */
  public static final String ERR_PORT_NUMBER = "Input is not a integer. Please try again: ";
  // success - GOOD
  /**
   * success message of established connection
   */
  public static final String GOOD_CONNECTION = "Successfully connected to the server!";
  /**
   * success message of login as the input username
   */
  public static final String GOOD_LOGIN = "Login as %s%s%s\n";
}
