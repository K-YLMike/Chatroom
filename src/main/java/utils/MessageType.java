package utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines constants for different types of messages used in the chat system.
 */
public class MessageType {

  /**
   * Message type for requesting help information.
   */
  public static final int GET_HELP = 0;

  /**
   * Message type sent when a client tries to connect to the server.
   */
  public static final int CONNECT_MESSAGE = 19;

  /**
   * Message type sent by the server in response to a connection request.
   */
  public static final int CONNECT_RESPONSE = 20;

  /**
   * Message type sent when a client requests to disconnect from the server.
   */
  public static final int DISCONNECT_MESSAGE = 21;

  /**
   * Message type sent when a client requests a list of connected users except itself.
   */
  public static final int QUERY_CONNECTED_USERS = 22;

  /**
   * Message type sent by the server in response to a query for connected users.
   */
  public static final int QUERY_USER_RESPONSE = 23;

  /**
   * Message type for broadcasting a message to all connected clients.
   */
  public static final int BROADCAST_MESSAGE = 24;

  /**
   * Message type for sending a private message to a specific client.
   */
  public static final int DIRECT_MESSAGE = 25;

  /**
   * Message type sent by the server when an operation fails.
   */
  public static final int FAILED_MESSAGE = 26;

  /**
   * Message type for sending an insult to another client.
   */
  public static final int SEND_INSULT = 27;

  /**
   * List of message types that should be ignored during normal processing.
   */
  public static final List<Integer> MESSAGE_TYPES_IGNORE = new ArrayList<>() {{
    add(GET_HELP);
  }};
}