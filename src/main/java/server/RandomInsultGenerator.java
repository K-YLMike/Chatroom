package server;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

/**
 * Implements InsultGenerator to provide random insults from a predefined list.
 */
public class RandomInsultGenerator implements InsultGenerator {

  private static final String[] INSULTS = {
      "You mutilated goat.",
      "Your IQ is so low, it could trip over a Lego in a pillow factory.",
      "You're about as bright as a moonlit shadow.",
      "Your wit is as sharp as a marshmallow's edge.",
      "Your conversation skills are so bland, they could be used as a sleep aid.",
      "You're the human equivalent of a typo, painfully obvious and always in the wrong place."
  };

  private final Random random = new Random();

  /**
   * Generates a random insult from the predefined list.
   *
   * @return a randomly selected insult string
   */
  @Override
  public String generateInsult() {
    return INSULTS[random.nextInt(INSULTS.length)];
  }

  /**
   * Compares this object to another for equality.
   *
   * @param o the reference object with which to compare
   * @return true if this object is equal to the argument; otherwise false
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    RandomInsultGenerator that = (RandomInsultGenerator) o;
    return Arrays.equals(INSULTS, that.INSULTS) && Objects.equals(random, that.random);
  }

  /**
   * Returns the hash code value for this object.
   *
   * @return the hash code value
   */
  @Override
  public int hashCode() {
    return Objects.hash(Arrays.hashCode(INSULTS), random);
  }

  /**
   * Returns a string representation of this RandomInsultGenerator.
   *
   * @return a string representation of the object
   */
  @Override
  public String toString() {
    return "RandomInsultGenerator{" +
        "INSULTS=" + Arrays.toString(INSULTS) +
        ", random=" + random +
        '}';
  }
}
