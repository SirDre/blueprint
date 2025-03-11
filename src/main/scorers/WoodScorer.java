package main.scorers;

import java.util.ArrayList;

import main.building.Building;
import main.building.Die;
import main.building.Material;
import main.violations.ViolationList;

/**
 * Class for scoring WOOD materials in a Building.
 * According to the rulebook, WOOD (orange dice) are scored as follows:
 * Score each wood die individually; score 2 points per die adjacent to the wood die being scored.
 * Dice are adjacent if they share a face.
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
     * score()
     * Returns the current wood score for the Building in the field.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the wood score for that building, as calculated in assignment 1.
     * 
     * @return The wood score for the building
     */
    public int score() {
        if (building == null) {
            return 0;
        }
        
        // Calculate the wood score using the static method
        return score(building);
    }

    /**
     * score(Building)
     * Returns the wood score for the provided Building.
     * If the building is invalid, the score is 0.
     * If the building is valid, the score will be the wood score for that building, as calculated in assignment 1.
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
        
        int totalScore = 0;
        
        // Get all wood dice in the building
        ArrayList<Die> woodDice = building.all(Material.WOOD);
        
        // For each wood die, find adjacent dice and score 2 points per adjacent die
        for (int row = 0; row < building.getRows(); row++) {
            for (int col = 0; col < building.getColumns(); col++) {
                // For each position, check each level
                for (int level = 0; level < building.getHeight(row, col); level++) {
                    // If the die at this position is wood, score it
                    if (building.getMaterial(row, col, level) == Material.WOOD) {
                        // Count adjacent dice
                        int adjacentCount = 0;
                        
                        // Check die above
                        if (level + 1 < building.getHeight(row, col)) {
                            adjacentCount++;
                        }
                        
                        // Check die below
                        if (level > 0) {
                            adjacentCount++;
                        }
                        
                        // Check north
                        if (row > 0 && level < building.getHeight(row - 1, col)) {
                            adjacentCount++;
                        }
                        
                        // Check south
                        if (row + 1 < building.getRows() && level < building.getHeight(row + 1, col)) {
                            adjacentCount++;
                        }
                        
                        // Check west
                        if (col > 0 && level < building.getHeight(row, col - 1)) {
                            adjacentCount++;
                        }
                        
                        // Check east
                        if (col + 1 < building.getColumns() && level < building.getHeight(row, col + 1)) {
                            adjacentCount++;
                        }
                        
                        // Add 2 points per adjacent die
                        totalScore += 2 * adjacentCount;
                    }
                }
            }
        }
        
        return totalScore;
    }
}