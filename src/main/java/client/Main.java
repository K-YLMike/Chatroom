package client;

import java.io.IOException;

/**
 * The Main class where the client application begins
 */
public class Main {

  /**
   * This method creates an instance of the interface class to read the user inputs
   *
   * @param args arguments from command line
   * @throws IOException throws when driver throws IOException
   */
  public static void main(String[] args) throws IOException {
    Interface.readInput();
  }
}
