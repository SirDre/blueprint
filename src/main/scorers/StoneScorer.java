package main.scorers;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.space.Col;
import main.space.Row;
import main.space.Space;

/**
 * StoneScorer 
 * Scorer for stone dice in a building.
 * Stone dice score based on their level in the building:
 * - 2 points for level 1 (bottom level)
 * - 3 points for level 2
 * - 5 points for level 3
 * - 8 points for level 4 or higher
 */
public class StoneScorer {

    // Points for each level (1-indexed)
    private static final int[] LEVEL_POINTS = {0, 2, 3, 5, 8};
    
    private Building building;

    /**
     * Constructs a StoneScorer for the specified building.
     * 
     * @param building the building to score
     */
    public StoneScorer(Building building) {
        this.building = building;
    }

    /**
     * Returns the stone score for the building.
     * 
     * @return the stone score
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        return score(building);
    }

    /**
     * Calculates the stone score for a building.
     * 
     * @param building the building to score
     * @return the stone score
     */
    public static int score(Building building) {
        if (building == null || building.getViolations().hasViolations()) {
            return 0;
        }
        
        int totalScore = 0;
        
        // According to the rulebook:
        // BLACK (stone): Score each black die individually; the black die being scored is worth
        // 2/3/5/8 points for being on the 1st/2nd/3rd/4th (or higher) level of a building.
        
        // Iterate through each position in the building
        for (int row = 1; row <= Building.MAX_ROWS; row++) {
            for (int col = 1; col <= Building.MAX_COLS; col++) {
                // Check each level at this position
                for (int level = 1; level <= 6; level++) { // Maximum of 6 dice in a stack
                   
                    // Get the space at this position
                    Space space = Space.from(Row.at(row), Col.at(col));
                    // Get the die at this position and level
                    Die die = building.getDie(space, level);

                    // Check if the die is stone
                    if (die != null && die.getMaterial() == Material.STONE) {
                        
                        // Calculate points based on level
                        int points;
                        if (level >= 4) {
                            points = 8; // 4th level or higher gets 8 points
                        } else {
                            points = LEVEL_POINTS[level];
                        }
                        
                        totalScore += points;
                    }
                }
            }
        }
        
        return totalScore;
    }
}