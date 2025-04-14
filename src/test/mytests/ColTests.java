package test.mytests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import main.space.Col;

public class ColTests {
    
    @Test
    public void testColAtMinValue() {
        // Create a Col at minimum valid value (1)
        Col col = Col.at(1);
        
        // Verify that getVal() returns 1
        assertEquals(1, col.getVal(), "Col at 1, then when you ask for its value with getVal(), it returns 1");
    }
    
    @Test
    public void testColAtMaxValue() {
        // Create a Col at maximum valid value (2)
        Col col = Col.at(2);
        
        // Verify that getVal() returns 2
        assertEquals(2, col.getVal(), "Col at 2, then when you ask for its value with getVal(), it returns 2");
    }
}