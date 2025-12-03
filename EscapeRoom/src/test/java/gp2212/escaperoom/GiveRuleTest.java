package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

/**
 * JUnit tests for GiveRule class
 */
class GiveRuleTest {

    private GameObject goldCoin;
    private GameObject valuableGem;
    private GameObject rustySword;

    @BeforeEach
    void setUp() {
        goldCoin = new TestGameObject("gold_coin", "Gold Coin", "A shiny coin", true);
        goldCoin.setAttribute("valuable", true);
        
        valuableGem = new TestGameObject("ruby", "Ruby", "A precious gem", true);
        valuableGem.setAttribute("valuable", true);
        
        rustySword = new TestGameObject("sword", "Rusty Sword", "An old sword", true);
    }

    @Test
    @DisplayName("Test GiveRule constructor by object name")
    void testConstructorByObjectName() {
        List<String> rewards = Arrays.asList("magic_sword");
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thank you!", rewards, false);
        
        assertEquals("Wizard", rule.getCharacterName());
        assertEquals("gold_coin", rule.getRequiredObjectName());
        assertNull(rule.getRequiredAttribute());
        assertEquals("Thank you!", rule.getResponseText());
        assertEquals(1, rule.getRewardObjects().size());
        assertFalse(rule.endsGame());
    }

    @Test
    @DisplayName("Test GiveRule constructor by attribute")
    void testConstructorByAttribute() {
        List<String> rewards = Arrays.asList("key");
        GiveRule rule = new GiveRule("Guard", "valuable", "I'll help you", rewards, false, true);
        
        assertEquals("Guard", rule.getCharacterName());
        assertNull(rule.getRequiredObjectName());
        assertEquals("valuable", rule.getRequiredAttribute());
        assertEquals("I'll help you", rule.getResponseText());
    }

    @Test
    @DisplayName("Test GiveRule with game ending")
    void testGiveRuleEndsGame() {
        List<String> rewards = Arrays.asList();
        GiveRule rule = new GiveRule("King", "crown", "You win!", rewards, true);
        
        assertTrue(rule.endsGame());
    }

    @Test
    @DisplayName("Test GiveRule with null rewards")
    void testGiveRuleNullRewards() {
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", null, false);
        assertTrue(rule.getRewardObjects().isEmpty());
    }

    @Test
    @DisplayName("Test GiveRule with empty rewards")
    void testGiveRuleEmptyRewards() {
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        assertTrue(rule.getRewardObjects().isEmpty());
    }

    @Test
    @DisplayName("Test GiveRule with multiple rewards")
    void testGiveRuleMultipleRewards() {
        List<String> rewards = Arrays.asList("sword", "shield", "potion");
        GiveRule rule = new GiveRule("Merchant", "gold_coin", "Here's your items", rewards, false);
        
        assertEquals(3, rule.getRewardObjects().size());
        assertTrue(rule.getRewardObjects().contains("sword"));
        assertTrue(rule.getRewardObjects().contains("shield"));
        assertTrue(rule.getRewardObjects().contains("potion"));
    }

    @Test
    @DisplayName("Test matches with object name")
    void testMatchesWithObjectName() {
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        
        assertTrue(rule.matches(goldCoin));
        assertFalse(rule.matches(rustySword));
    }

    @Test
    @DisplayName("Test matches with object ID")
    void testMatchesWithObjectId() {
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        
        assertTrue(rule.matches(goldCoin));
    }

    @Test
    @DisplayName("Test matches with attribute")
    void testMatchesWithAttribute() {
        GiveRule rule = new GiveRule("Collector", "valuable", "Excellent!", Arrays.asList(), false, true);
        
        assertTrue(rule.matches(goldCoin));
        assertTrue(rule.matches(valuableGem));
        assertFalse(rule.matches(rustySword));
    }

    @Test
    @DisplayName("Test matches with null object")
    void testMatchesWithNull() {
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        assertFalse(rule.matches(null));
    }

    @Test
    @DisplayName("Test matches case-insensitive for object name")
    void testMatchesCaseInsensitive() {
        GameObject upperCoin = new TestGameObject("GOLD_COIN", "Gold Coin", "A coin", true);
        GiveRule rule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        
        assertTrue(rule.matches(upperCoin));
    }

    @Test
    @DisplayName("Test matches by name when object name matches")
    void testMatchesByName() {
        GiveRule rule = new GiveRule("Wizard", "Gold Coin", "Thanks!", Arrays.asList(), false);
        
        assertTrue(rule.matches(goldCoin));
    }

    @Test
    @DisplayName("Test getRewardObjects returns immutable list")
    void testGetRewardObjectsImmutable() {
        List<String> rewards = Arrays.asList("sword", "shield");
        GiveRule rule = new GiveRule("Merchant", "gold_coin", "Here you go", rewards, false);
        
        List<String> returnedRewards = rule.getRewardObjects();
        assertThrows(UnsupportedOperationException.class, () -> {
            returnedRewards.add("potion");
        });
    }

    @Test
    @DisplayName("Test matches does not match wrong attribute")
    void testMatchesWrongAttribute() {
        GiveRule rule = new GiveRule("Collector", "valuable", "Great!", Arrays.asList(), false, true);
        
        GameObject heavyObject = new TestGameObject("rock", "Rock", "A heavy rock", true);
        heavyObject.setAttribute("heavy", true);
        
        assertFalse(rule.matches(heavyObject));
    }

    @Test
    @DisplayName("Test matches handles object without required attribute")
    void testMatchesObjectWithoutAttribute() {
        GiveRule rule = new GiveRule("Collector", "magical", "Amazing!", Arrays.asList(), false, true);
        
        assertFalse(rule.matches(goldCoin)); // goldCoin doesn't have "magical" attribute
    }

    @Test
    @DisplayName("Test GiveRule differentiates object name vs attribute matching")
    void testDifferentiateObjectNameVsAttribute() {
        // Rule matching by object name
        GiveRule nameRule = new GiveRule("Wizard", "gold_coin", "Thanks!", Arrays.asList(), false);
        
        // Rule matching by attribute
        GiveRule attrRule = new GiveRule("Wizard", "valuable", "Thanks!", Arrays.asList(), false, true);
        
        // goldCoin has ID "gold_coin" and attribute "valuable"
        assertTrue(nameRule.matches(goldCoin));
        assertTrue(attrRule.matches(goldCoin));
        
        // valuableGem has attribute "valuable" but different ID
        assertFalse(nameRule.matches(valuableGem));
        assertTrue(attrRule.matches(valuableGem));
    }

    /**
     * Concrete test implementation of GameObject
     */
    private static class TestGameObject extends GameObject {
        public TestGameObject(String id, String name, String description, boolean canBePicked) {
            super(id, name, description, canBePicked);
        }
    }
}
