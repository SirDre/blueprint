package main.scorers;

import main.building.Building;
import main.building.Material;

/**
 * A scorer class for the recycled material (green dice) in Buildings.
 * According to the rulebook, recycled materials are scored in a specific way:
 * Score 2/5/10/15/20/30 points for using a total of 1/2/3/4/5/6 green dice.
 */
public class RecycledScorer {

    private static final int[] RECYCLED_SCORES = {0, 2, 5, 10, 15, 20, 30};
    
    private Building building; // A Building field to hold the Building being scored.

    /**
     * Constructor RecycledScorer
     * @param building The building to score
     */
    public RecycledScorer(Building building) {
        this.building = building;
    }
    
    /**
     * score()
     * Returns the current recycled score for the Building in the field.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the recycled score for that building, as calculated in assignment 1.
     * 
     * @return The recycled score for this building
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        // Calculate the recycled score for the building
        return score(building);
    }

    /**
     * score(Building)
     * Returns the recycled score for the provided Building.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the recycled score for that building, as calculated in assignment 1.
     * 
     * @param building The building to score
     * @return The recycled score for the provided building
     */
    public static int score(Building building) {
        if (building == null || building.getViolations().hasViolations()) {
            return 0;
        }
        
        // Count the number of recycled (green) dice in the building
        int recycledCount = building.countDiceOfMaterial(Material.RECYCLED);
        
        // Ensure we don't exceed the array bounds
        if (recycledCount >= RECYCLED_SCORES.length) {
            recycledCount = RECYCLED_SCORES.length - 1;
        }
        
        // Return the appropriate score based on the count
        return RECYCLED_SCORES[recycledCount];
    }
}