package client;

import java.util.Arrays;
import java.util.Objects;

/**
 * The message class consists of all information required to print on the console
 */
public class Message {

  private int messageType;
  private String message;
  private String sender;
  private String[] usersOnline;
  private boolean success;

  /**
   * Constructor of message class
   */
  public Message() {
  }

  /**
   * Get the message type
   *
   * @return the message type
   */
  public int getMessageType() {
    return messageType;
  }

  /**
   * Set the message type
   *
   * @param messageType the message type
   */
  public void setMessageType(int messageType) {
    this.messageType = messageType;
  }

  /**
   * Get the message info
   *
   * @return the message info
   */
  public String getMessage() {
    return message;
  }

  /**
   * Set the message info
   *
   * @param message the message info
   */
  public void setMessage(String message) {
    this.message = message;
  }

  /**
   * Get the sender
   *
   * @return the sender
   */
  public String getSender() {
    return sender;
  }

  /**
   * Set the sender
   *
   * @param sender the sender
   */
  public void setSender(String sender) {
    this.sender = sender;
  }

  /**
   * Get an array of other users online
   *
   * @return an array of other users online
   */
  public String[] getUsersOnline() {
    return usersOnline;
  }

  /**
   * Set the array of other users online
   *
   * @param usersOnline the array of other users online
   */
  public void setUsersOnline(String[] usersOnline) {
    this.usersOnline = usersOnline;
  }

  /**
   * Get the request success status
   *
   * @return the request success status
   */
  public boolean isSuccess() {
    return success;
  }

  /**
   * Set the request success status
   *
   * @param success the request success status
   */
  public void setSuccess(boolean success) {
    this.success = success;
  }

  // equals, hashcode, toString

  /**
   * Whether this message is equal to another object
   *
   * @param o another object
   * @return a boolean shows whether they are equal
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Message message1 = (Message) o;
    return messageType == message1.messageType && success == message1.success
        && Objects.equals(message, message1.message) && Objects.equals(sender,
        message1.sender) && Objects.deepEquals(usersOnline, message1.usersOnline);
  }

  /**
   * get the hashcode of the message
   *
   * @return the hashcode of the message
   */
  @Override
  public int hashCode() {
    return Objects.hash(messageType, message, sender, Arrays.hashCode(usersOnline), success);
  }

  /**
   * get the string of the message
   *
   * @return the string of the message
   */
  @Override
  public String toString() {
    return "Message{" +
        "messageType=" + messageType +
        ", message='" + message + '\'' +
        ", sender='" + sender + '\'' +
        ", usersOnline=" + Arrays.toString(usersOnline) +
        ", success=" + success +
        '}';
  }
}
