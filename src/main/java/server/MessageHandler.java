package server;

import java.io.IOException;

/**
 * Defines the contract for handling different types of chat messages.
 */
public interface MessageHandler {

  /**
   * Handles client connection requests.
   *
   * @throws IOException if there is an error in handling the connection
   */
  void handleConnect() throws IOException;

  /**
   * Handles client disconnection requests.
   *
   * @throws IOException if there is an error in handling the disconnection
   */
  void handleDisconnect() throws IOException;

  /**
   * Handles requests to query connected users.
   *
   * @throws IOException if there is an error in querying users
   */
  void handleQueryUsers() throws IOException;

  /**
   * Handles broadcast message requests.
   *
   * @throws IOException if there is an error in broadcasting the message
   */
  void handleBroadcast() throws IOException;

  /**
   * Handles direct message requests.
   *
   * @throws IOException if there is an error in sending the direct message
   */
  void handleDirectMessage() throws IOException;

  /**
   * Handles insult message requests.
   *
   * @throws IOException if there is an error in sending the insult
   */
  void handleInsult() throws IOException;
}