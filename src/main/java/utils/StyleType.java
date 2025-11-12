package utils;

import static java.lang.String.format;

/**
 * styles used when print to the console
 */
public class StyleType {
  // color
  /**
   * reset color
   */
  public static final String ANSI_RESET = "\u001B[0m";

  /**
   * red
   */
  public static final String ANSI_RED = "\u001B[31m";

  /**
   * green
   */
  public static final String ANSI_GREEN = "\u001B[32m";

  /**
   * yellow
   */
  public static final String ANSI_YELLOW = "\u001B[33m";

  /**
   * blue
   */
  public static final String ANSI_BLUE = "\u001B[34m";

  /**
   * purple
   */
  public static final String ANSI_PURPLE = "\u001B[35m";

  /**
   * cyan
   */
  public static final String ANSI_CYAN = "\u001B[36m";

  /**
   * white
   */
  public static final String ANSI_WHITE = "\u001B[37m";

  /**
   * grey
   */
  public static final String ANSI_GREY = "\u001B[90m";

  // font-style
  /**
   * bold font
   */
  public static final String ANSI_BOLD = "\u001B[1m";

  /**
   * italic font
   */
  public static final String ANSI_ITALIC = "\u001B[3m";

  /**
   * underline font
   */
  public static final String ANSI_UNDERLINE = "\u001B[4m";
}
