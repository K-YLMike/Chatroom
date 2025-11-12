package client;

import utils.CommandType;

import static java.lang.Integer.parseInt;
import static java.lang.System.exit;

import java.io.IOException;
import java.util.Scanner;

/**
 * Interface class manages all user inputs
 */
public class Interface {

  /**
   * Read the user input, mainly deal with the interaction before user enters the username
   *
   * @throws IOException throws when driver throws IOException
   */
  public static void readInput() throws IOException {
    try (Scanner scanner = new Scanner(System.in)) {
      Driver driver = new Driver();
      System.out.print(Constant.REQUEST_PORT_NUMBER);

      while (true) {
        String input = scanner.nextLine();

        try {
          if (driver.connect(parseInt(input))) {
            driver.communicate();
            break;
          } else {
            System.out.print(Constant.REQUEST_PORT_NUMBER_AGAIN);
          }
          if (input.isEmpty()) {
            break;
          }
        } catch (NumberFormatException e) {
          System.out.print(Constant.ERR_PORT_NUMBER);
        } catch (Exception e) {
          // ctrl c
          MessageReader.getInstance().readFromUser(CommandType.LOG_OFF);
        }
      }
    } catch (Exception e) {
      return;
    }
  }
}
