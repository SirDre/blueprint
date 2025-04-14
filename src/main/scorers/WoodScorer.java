package main.scorers;

import java.util.ArrayList;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.space.Col;
import main.space.Row;
import main.space.Space;

/**
 * WoodScorer -
 * Class for scoring WOOD materials in a Building. 
 * According to the rulebook,
 * WOOD (orange dice) are scored as follows: Score each wood die individually;
 * score 2 points per die adjacent to the wood die being scored. Dice are
 * adjacent if they share a face.
 */
public class WoodScorer {

    private Building building; // A Building field to hold the Building being scored.

    /**
     * Constructor for WoodScorer.
     * 
     * @param building The building to score
     */
    public WoodScorer(Building building) {
        this.building = building;
    }

    /**
     * score() Returns the current wood score for the Building in the field. If the
     * building is invalid, the score is 0. If the building is valid, the score will
     * be the wood score for that building.
     * 
     * @return The wood score for the building
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        
        // Check if building has violations
        if (building.getViolations().hasViolations()) {
            return 0;
        }

        // Calculate the wood score using the static method
        return score(building);
    }

    /**
     * score(Building) -
     * Returns the wood score for the provided Building. If the
     * building is invalid, the score is 0. If the building is valid, the score will
     * be the wood score for that building.
     * 
     * Wood dice score 2 points per adjacent die.
     * 
     * @param building The building to score
     * @return The wood score for the provided building
     */
    public static int score(Building building) {
        // Check if building is null or has violations
        if (building == null || building.getViolations().hasViolations()) {
            return 0;
        }

        // Initialize score
        int totalScore = 0;

        // Iterate through each position in the building
        for (int row = 0; row < Building.MAX_ROWS; row++) {
            for (int col = 0; col < Building.MAX_COLS; col++) {
                int stackHeight = building.getHeight(row, col);
                
                // Iterate through each die in the current stack
                for (int level = 0; level < stackHeight; level++) {

                    // Get the space at this position
                    Space space = Space.from(Row.at(row + 1), Col.at(col + 1));

                    // Check if the current die is a wood die
                    Die currentDie = building.getDie(space, level + 1);

                    // Check if the current die is wood
                    if (currentDie != null && currentDie.getMaterial() == Material.WOOD) {
                        
                        // Get the space at this position
                        Space spaceNorth = Space.from(Row.at(row), Col.at(col + 1));
                        Space spaceSouth = Space.from(Row.at(row + 2), Col.at(col + 1));
                        Space spaceWest = Space.from(Row.at(row + 1), Col.at(col));
                        Space spaceEast = Space.from(Row.at(row + 1), Col.at(col + 2));

                        int adjacentCount = 0;
                        
                        // Check die above (if not at top of stack)
                        if (level + 1 < stackHeight) {
                            adjacentCount++;
                        }
                        
                        // Check die below (if not at bottom of stack)
                        if (level > 0) {
                            adjacentCount++;
                        }
                        
                        // Check adjacent positions (north, south, east, west)
                        // Check die to the north
                        if (row > 0) {
                            Die northDie = building.getDie(spaceNorth, level + 1);
                            if (northDie != null) {
                                adjacentCount++;
                            }
                        }
                        
                        // Check die to the south
                        if (row + 1 < Building.MAX_ROWS) {
                            Die southDie = building.getDie(spaceSouth, level + 1);
                            if (southDie != null) {
                                adjacentCount++;
                            }
                        }
                        
                        // Check die to the west
                        if (col > 0) {
                            Die westDie = building.getDie(spaceWest, level + 1);
                            if (westDie != null) {
                                adjacentCount++;
                            }
                        }
                        
                        // Check die to the east
                        if (col + 1 < Building.MAX_COLS) {
                            Die eastDie = building.getDie(spaceEast, level + 1);
                            if (eastDie != null) {
                                adjacentCount++;
                            }
                        }
                        
                        // Add 2 points per adjacent die to the total score
                        totalScore += 2 * adjacentCount;
                    }
                }
            }
        }

        return totalScore;
    }
}