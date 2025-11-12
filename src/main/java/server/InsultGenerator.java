package server;

/**
 * Interface for generating insults.
 */
public interface InsultGenerator {

  /**
   * Generates an insult string.
   *
   * @return the generated insult
   */
  String generateInsult();
}