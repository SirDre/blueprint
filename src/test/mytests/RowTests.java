package test.mytests;

import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import main.space.Row;


public class RowTests {
    // Replace this with *real* test code.
    // assertTrue(false);
    // assertEquals(1, 2);
    @Test
    public void testRowAtMinValue() {
        // Create a Row at minimum valid value (1)
        Row row = Row.at(1);
        
        // Verify that getVal() returns 1
        assertEquals(1, row.getVal(), "Row at 1, then when you ask for its value with getVal(), it returns 1.");
    }
    
    @Test
    public void testRowAtMaxValue() {
        // Create a Row at maximum valid value (3)
        Row row = Row.at(3);
        
        // Verify that getVal() returns 3
        assertEquals(3, row.getVal(), "Row at 3, then when you ask for its value with getVal(), it returns 3");
    }
}