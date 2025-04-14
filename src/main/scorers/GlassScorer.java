package main.scorers;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.space.Col;
import main.space.Row;
import main.space.Space;
import main.violations.ViolationList;

public class GlassScorer {

    private Building building; // A Building field to hold the Building being scored.

    /**
     * Constructor GlassScorer
     * 
     * @param building The building to score
     */
    public GlassScorer(Building building) {
        this.building = building;
    }

    /**
     * score() - Returns the current glass score for the Building in the field. If
     * the building is invalid, the score is 0. If the building is valid, the score
     * will be the glass score for that building, as calculated in assignment 1.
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

    /**
     * score(Building) -
     * Returns the glass score for the provided Building. If the
     * building is invalid, the score is 0. If the building is valid, the score will
     * be the glass score for that building, as calculated in assignment 1.
     * 
     * According to the rulebook: CLEAR (glass): Score each clear die individually;
     * the clear die being scored is worth the value of its top face. Note: These
     * dice score even if covered by other dice.
     * 
     * @param building The building to score
     * 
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

        // Iterate through all positions in the building
        for (int row = 0; row < Building.MAX_ROWS; row++) {
            for (int col = 0; col < Building.MAX_COLS; col++) {
                // Get the space at this position
                Space space = Space.from(Row.at(row + 1), Col.at(col + 1));
                
                // Get the height of this stack
                int stackHeight = building.getHeight(row, col);
                
                // Check each die in the stack
                for (int level = 1; level <= stackHeight; level++) {
                    // Get the die at this position and level
                    Die die = building.getDie(space, level);
                    
                    // Check if the die is clear glass
                    if (die != null && die.getMaterial() == Material.GLASS) {
                        // Add the face value to the score
                        glassScore += die.getFace();
                    }
                }
            }
        }

        return glassScore;
    }
}