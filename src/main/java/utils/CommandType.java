package utils;

/**
 * the match strings used when converting between user inputs and protocols
 */
public class CommandType {

  /**
   * logoff string
   */
  public static final String LOG_OFF = "logoff";
  /**
   * who string
   */
  public static final String WHO = "who";
  /**
   * all string
   */
  public static final String ALL = "all";
  /**
   * single whitespace string
   */
  public static final String WHITESPACE = " ";
  /**
   * string to find help
   */
  public static final String FIND_HELP = "?";
  /**
   * String of server is full
   */
  public static final String SERVER_FULL = "Server is full.";
  /**
   * regex that finds @ in the beginning
   */
  public static final String FIND_AT_TO = "(?<=^@)\\w+";
  /**
   * regex that finds ! in the beginning
   */
  public static final String FIND_INSULT_TO = "(?<=^!)\\w+$";
  /**
   * regex that restricts username characters
   */
  public static final String USERNAME_MATCH = "^[A-Za-z0-9]+$";
  /**
   * regex that matches the insult message
   */
  public static final String INSULT_MESSAGE_MATCH = "^\\w+\\s->\\s\\w+:.+";
}
