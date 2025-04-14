package main.scorers;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.space.Col;
import main.space.Row;
import main.space.Space;
import main.violations.ViolationList;

/**
 * RecycledScorer
 * A scorer class for the recycled material (green dice) in Buildings.
 * According to the rulebook, recycled materials are scored in a specific way:
 * Score 2/5/10/15/20/30 points for using a total of 1/2/3/4/5/6 green dice.
 */
public class RecycledScorer {

    private static final int[] RECYCLED_SCORES = { 0, 2, 5, 10, 15, 20, 30 };

    private Building building; // A Building field to hold the Building being scored.

    /**
     * Constructor RecycledScorer
     * 
     * @param building The building to score
     */
    public RecycledScorer(Building building) {
        this.building = building;
    }

    /**
     * score()
     * Returns the current recycled score for the Building in the field.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the recycled score for that
     * building, as calculated in assignment 1.
     * 
     * @return The recycled score for this building
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        // Check if building has violations
        if (!building.isValid()) {
            return 0;
        }
        // Calculate the recycled score for the building
        return score(building);
    }

    /**
     * score(Building)
     * Returns the recycled score for the provided Building.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the recycled score for that
     * building, as calculated in assignment 1.
     * 
     * According to the rulebook:
     * GREEN (recycled): Score a total of 2/5/10/15/20/30 points for using a total
     * of 1/2/3/4/5/6 green dice.
     * 
     * @param building The building to score
     * @return The recycled score for the provided building
     */
    public static int score(Building building) {
        if (building == null) {
            return 0;
        }

        // Ensure we check for violations by calling getViolations() and checking if the
        // building is valid
        ViolationList violations = building.getViolations();
        if (violations.hasViolations() || !building.isValid()) {
            return 0;
        }

        // Count the number of recycled (green) dice in the building
        int recycledCount = countRecycledDice(building);

        // Cap the count at 6 for scoring purposes
        int scoreIndex = Math.min(recycledCount, 6);

        // Return the appropriate score based on the count using our score table
        return RECYCLED_SCORES[scoreIndex];
    }

    /**
     * Count the number of recycled dice in the building using direct access
     * to ensure accurate counting
     * 
     * @param building The building to count recycled dice in
     * @return The number of recycled dice
     */
    private static int countRecycledDice(Building building) {
        int count = 0;

        // Iterate through all positions in the building
        for (int row = 1; row <= Building.MAX_ROWS; row++) {
            for (int col = 1; col <= Building.MAX_COLS; col++) {
                Space space = Space.from(Row.at(row), Col.at(col));
                int stackHeight = building.getHeight(row - 1, col - 1);

                // Check each level in this stack
                for (int level = 1; level <= stackHeight; level++) {
                    try {
                        Die die = building.getDie(space, level);
                        if (die != null && die.getMaterial() == Material.RECYCLED) {
                            count++;
                        }
                    } catch (Exception e) {
                        // Skip this die if there's an exception
                    }
                }
            }
        }

        return count;
    }
}