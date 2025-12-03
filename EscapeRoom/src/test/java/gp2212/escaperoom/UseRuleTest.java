package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

/**
 * JUnit tests for UseRule class
 */
class UseRuleTest {

    private GameObject key;
    private GameObject door;
    private GameObject sharpKnife;
    private GameObject rope;

    @BeforeEach
    void setUp() {
        key = new TestGameObject("brass_key", "Brass Key", "A brass key", true);
        door = new TestGameObject("locked_door", "Locked Door", "A locked door", false);
        
        sharpKnife = new TestGameObject("knife", "Knife", "A sharp knife", true);
        sharpKnife.setAttribute("sharp", true);
        
        rope = new TestGameObject("rope", "Rope", "A thick rope", true);
    }

    @Test
    @DisplayName("Test single object UseRule by name")
    void testSingleObjectRuleByName() {
        List<String> results = Arrays.asList("open_door");
        UseRule rule = new UseRule("brass_key", "You unlock the door", results);
        
        assertEquals("brass_key", rule.getPrimaryObjectName());
        assertNull(rule.getPrimaryAttribute());
        assertNull(rule.getSecondaryObjectName());
        assertNull(rule.getSecondaryAttribute());
        assertEquals("You unlock the door", rule.getResultText());
        assertEquals(1, rule.getResultingObjects().size());
        assertTrue(rule.getResultingObjects().contains("open_door"));
    }

    @Test
    @DisplayName("Test single object UseRule by attribute")
    void testSingleObjectRuleByAttribute() {
        List<String> results = Arrays.asList("cut_rope");
        UseRule rule = new UseRule("sharp", "You cut through the rope", results, true);
        
        assertNull(rule.getPrimaryObjectName());
        assertEquals("sharp", rule.getPrimaryAttribute());
        assertNull(rule.getSecondaryObjectName());
        assertNull(rule.getSecondaryAttribute());
    }

    @Test
    @DisplayName("Test two object UseRule by names")
    void testTwoObjectRuleByNames() {
        List<String> results = Arrays.asList("unlocked_door");
        UseRule rule = new UseRule("brass_key", "locked_door", "The key fits!", results);
        
        assertEquals("brass_key", rule.getPrimaryObjectName());
        assertEquals("locked_door", rule.getSecondaryObjectName());
        assertNull(rule.getPrimaryAttribute());
        assertNull(rule.getSecondaryAttribute());
    }

    @Test
    @DisplayName("Test two object UseRule with primary attribute")
    void testTwoObjectRuleWithPrimaryAttribute() {
        List<String> results = Arrays.asList("cut_rope");
        UseRule rule = new UseRule("sharp", "rope", "You cut the rope", results, 0);
        
        assertEquals("sharp", rule.getPrimaryAttribute());
        assertEquals("rope", rule.getSecondaryObjectName());
        assertNull(rule.getPrimaryObjectName());
        assertNull(rule.getSecondaryAttribute());
    }

    @Test
    @DisplayName("Test two object UseRule with both attributes")
    void testTwoObjectRuleWithBothAttributes() {
        List<String> results = Arrays.asList("fire");
        UseRule rule = new UseRule("flammable", "hot", "It catches fire!", results, true, true);
        
        assertEquals("flammable", rule.getPrimaryAttribute());
        assertEquals("hot", rule.getSecondaryAttribute());
        assertNull(rule.getPrimaryObjectName());
        assertNull(rule.getSecondaryObjectName());
    }

    @Test
    @DisplayName("Test matchesSingle with object name")
    void testMatchesSingleWithObjectName() {
        UseRule rule = new UseRule("brass_key", "You use the key", Arrays.asList("result"));
        
        assertTrue(rule.matchesSingle(key));
        assertFalse(rule.matchesSingle(door));
    }

    @Test
    @DisplayName("Test matchesSingle with object ID")
    void testMatchesSingleWithObjectId() {
        GameObject item = new TestGameObject("special_id", "Regular Name", "Description", true);
        UseRule rule = new UseRule("special_id", "You use the item", Arrays.asList("result"));
        
        assertTrue(rule.matchesSingle(item));
    }

    @Test
    @DisplayName("Test matchesSingle with attribute")
    void testMatchesSingleWithAttribute() {
        UseRule rule = new UseRule("sharp", "You use the sharp object", Arrays.asList("result"), true);
        
        assertTrue(rule.matchesSingle(sharpKnife));
        assertFalse(rule.matchesSingle(key));
    }

    @Test
    @DisplayName("Test matchesSingle returns false for two-object rule")
    void testMatchesSingleReturnsFalseForTwoObjectRule() {
        UseRule rule = new UseRule("brass_key", "locked_door", "You unlock it", Arrays.asList("result"));
        
        assertFalse(rule.matchesSingle(key));
    }

    @Test
    @DisplayName("Test matchesSingle with null object")
    void testMatchesSingleWithNull() {
        UseRule rule = new UseRule("brass_key", "Result", Arrays.asList("result"));
        assertFalse(rule.matchesSingle(null));
    }

    @Test
    @DisplayName("Test matchesPair with object names")
    void testMatchesPairWithObjectNames() {
        UseRule rule = new UseRule("brass_key", "locked_door", "Success!", Arrays.asList("open_door"));
        
        assertTrue(rule.matchesPair(key, door));
        assertFalse(rule.matchesPair(key, rope));
        assertFalse(rule.matchesPair(door, key)); // Order matters
    }

    @Test
    @DisplayName("Test matchesPair with object IDs")
    void testMatchesPairWithObjectIds() {
        UseRule rule = new UseRule("brass_key", "locked_door", "Success!", Arrays.asList("result"));
        
        assertTrue(rule.matchesPair(key, door));
    }

    @Test
    @DisplayName("Test matchesPair with primary attribute")
    void testMatchesPairWithPrimaryAttribute() {
        UseRule rule = new UseRule("sharp", "rope", "You cut it", Arrays.asList("cut_rope"), 0);
        
        assertTrue(rule.matchesPair(sharpKnife, rope));
        assertFalse(rule.matchesPair(key, rope));
    }

    @Test
    @DisplayName("Test matchesPair with both attributes")
    void testMatchesPairWithBothAttributes() {
        GameObject hotObject = new TestGameObject("torch", "Torch", "A burning torch", true);
        hotObject.setAttribute("hot", true);
        
        GameObject flammableObject = new TestGameObject("paper", "Paper", "Dry paper", true);
        flammableObject.setAttribute("flammable", true);
        
        UseRule rule = new UseRule("hot", "flammable", "It burns!", Arrays.asList("fire"), true, true);
        
        assertTrue(rule.matchesPair(hotObject, flammableObject));
        assertFalse(rule.matchesPair(key, door));
    }

    @Test
    @DisplayName("Test matchesPair with null objects")
    void testMatchesPairWithNull() {
        UseRule rule = new UseRule("brass_key", "locked_door", "Success!", Arrays.asList("result"));
        
        assertFalse(rule.matchesPair(null, door));
        assertFalse(rule.matchesPair(key, null));
        assertFalse(rule.matchesPair(null, null));
    }

    @Test
    @DisplayName("Test getResultingObjects is immutable")
    void testGetResultingObjectsImmutable() {
        List<String> results = Arrays.asList("result1", "result2");
        UseRule rule = new UseRule("brass_key", "Success!", results);
        
        List<String> returnedResults = rule.getResultingObjects();
        assertThrows(UnsupportedOperationException.class, () -> {
            returnedResults.add("new_result");
        });
    }

    @Test
    @DisplayName("Test UseRule with null resulting objects")
    void testUseRuleWithNullResults() {
        UseRule rule = new UseRule("brass_key", "Success!", null);
        assertTrue(rule.getResultingObjects().isEmpty());
    }

    @Test
    @DisplayName("Test UseRule with empty resulting objects")
    void testUseRuleWithEmptyResults() {
        UseRule rule = new UseRule("brass_key", "Success!", Arrays.asList());
        assertTrue(rule.getResultingObjects().isEmpty());
    }

    @Test
    @DisplayName("Test UseRule with multiple resulting objects")
    void testUseRuleWithMultipleResults() {
        List<String> results = Arrays.asList("obj1", "obj2", "obj3");
        UseRule rule = new UseRule("brass_key", "Success!", results);
        
        assertEquals(3, rule.getResultingObjects().size());
        assertTrue(rule.getResultingObjects().contains("obj1"));
        assertTrue(rule.getResultingObjects().contains("obj2"));
        assertTrue(rule.getResultingObjects().contains("obj3"));
    }

    @Test
    @DisplayName("Test case-insensitive matching for object names")
    void testCaseInsensitiveMatching() {
        GameObject upperKey = new TestGameObject("BRASS_KEY", "Brass Key", "A key", true);
        UseRule rule = new UseRule("brass_key", "Success!", Arrays.asList("result"));
        
        assertTrue(rule.matchesSingle(upperKey));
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
