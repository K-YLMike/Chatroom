package server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RandomInsultGeneratorTest {

  private RandomInsultGenerator insultGenerator1;
  private RandomInsultGenerator insultGenerator2;

  public static class TestRandomInsultGenerator extends RandomInsultGenerator {

  }

  @BeforeEach
  void setUp() {
    insultGenerator1 = new TestRandomInsultGenerator();
    insultGenerator2 = new TestRandomInsultGenerator() {
      @Override
      public String generateInsult() {
        return "A custom insult";
      }
    };
  }

  @Test
  void testGenerateInsult_NotNullOrEmpty() {
    String insult = insultGenerator1.generateInsult();
    assertNotNull(insult);
    assertFalse(insult.isEmpty());
  }

  @Test
  void testEqualsReflexive() {
    assertEquals(insultGenerator1, insultGenerator1);
  }


  @Test
  void testEqualsNull() {
    assertNotEquals(null, insultGenerator1);
  }

  @Test
  void testEqualsDifferentObject() {
    assertNotEquals(insultGenerator1, insultGenerator2);
  }

  @Test
  void testEqualsDifferentType() {
    assertNotEquals(insultGenerator1, "DifferentType");
  }

  @Test
  void testHashCodeConsistency() {
    int hashCode1 = insultGenerator1.hashCode();
    int hashCode2 = insultGenerator1.hashCode();
    assertEquals(hashCode1, hashCode2);
  }

  @Test
  void testHashCodeInequality() {
    assertNotEquals(insultGenerator1, insultGenerator2);
    assertNotEquals(insultGenerator1.hashCode(), insultGenerator2.hashCode());
  }

  @Test
  void testToString() {
    String toStringValue = insultGenerator1.toString();
    assertNotNull(toStringValue);
    assertTrue(toStringValue.contains("RandomInsultGenerator"));
  }

  @Test
  void testEqualsWithDifferentRandomState() {
    RandomInsultGenerator generator1 = new RandomInsultGenerator();
    RandomInsultGenerator generator2 = new RandomInsultGenerator();
    generator1.generateInsult();
    assertNotEquals(generator1, generator2);
  }

  @Test
  void testEqualsWithNullReference() {
    assertFalse(insultGenerator1 == null);
  }
}
