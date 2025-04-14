package test.mytests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import main.space.Space;
import main.space.Row;
import main.space.Col;

public class SpaceTests {
    
    @Test
    public void testSpaceCreationFromRowAndCol() {
        // Create Row and Col objects
        Row row = Row.at(2);
        Col col = Col.at(1);
        
        // Create a Space from Row and Col
        Space space = Space.from(row, col);
        
        // Verify that rowVal() and colVal() return the correct values
        assertEquals(2, space.rowVal(), "Space rowVal should match the value of the Row used to create it");
        assertEquals(1, space.colVal(), "Space colVal should match the value of the Col used to create it");
    }
    
    @Test
    public void testSpaceCreationWithReversedParameters() {
        // Create Row and Col objects
        Row row = Row.at(3);
        Col col = Col.at(2);
        
        // Create a Space using the reversed parameter order (Col first, then Row)
        Space space = Space.from(col, row);
        
        // Verify that rowVal() and colVal() return the correct values regardless of parameter order
        assertEquals(3, space.rowVal(), "Space rowVal should be correct even when parameters are reversed");
        assertEquals(2, space.colVal(), "Space colVal should be correct even when parameters are reversed");
    }
    
    @Test
    public void testSpaceAtCornerPositions() {
        // Test top-left corner (Row 1, Col 1)
        Space topLeft = Space.from(Row.at(1), Col.at(1));
        assertEquals(1, topLeft.rowVal(), "Top-left space should have row value 1");
        assertEquals(1, topLeft.colVal(), "Top-left space should have col value 1");
        
        // Test bottom-right corner (Row 3, Col 2)
        Space bottomRight = Space.from(Row.at(3), Col.at(2));
        assertEquals(3, bottomRight.rowVal(), "Bottom-right space should have row value 3");
        assertEquals(2, bottomRight.colVal(), "Bottom-right space should have col value 2");
    }
}