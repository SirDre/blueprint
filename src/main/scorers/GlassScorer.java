package main.scorers;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.violations.ViolationList;

public class GlassScorer {
    
    private Building building; // A Building field to hold the Building being scored.

    /**
     * Constructor GlassScorer
     * 
     */
    public GlassScorer(Building building) {
        this.building = building;
    }

    /* 
     * score()
     * Returns the current glass score for the Building in the field.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the glass score for that building, as calculated in assignment 1.
     * 
     * @return The glass score
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        // Calculate the glass score for the building as per assignment 1
        return score(building);
    }

    /* 
    * score(Building)
    * Returns the glass score for the provided Building.
    * If the building is invalid, the score is 0.
    * If the building is valid, the score will be the glass score for that building, as calculated in assignment 1.
    * 
    * According to the rulebook:
    * CLEAR (glass): Score each clear die individually; the clear die being scored
    * is worth the value of its top face. Note: These dice score even if covered by other dice.
    * 
    * @param building The building to score
    * @return The glass score
    */
    public static int score(Building building) {
        if (building == null) {
            return 0;
        }
        
        ViolationList violations = building.getViolations(); // check for rule violations

        if (violations.hasViolations()) {
            return 0; // invalid building
        }
        
        int glassScore = 0;
        
        // Iterate through all dice in the building
        for (int row = 0; row < building.getRows(); row++) {
            for (int col = 0; col < building.getColumns(); col++) {
                // For each position that has at least one die
                if (building.getDiceCount(row, col) > 0) {
                    // Check each die in the stack at this position
                    for (int level = 0; level < building.getDiceCount(row, col); level++) {
                        // If the die is glass, add its face value to the score
                        if (building.getMaterial(row, col, level) == Material.GLASS) {
                            glassScore += building.getFaceValue(row, col, level);
                        }
                    }
                }
            }
        }
        
        return glassScore;
    }
}