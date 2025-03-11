package main.scorers;

import main.building.Building;
import main.building.Material;

/**
 * Scorer for stone dice in a building.
 * Stone dice score based on their level in the building:
 * - 2 points for level 1 (bottom level)
 * - 3 points for level 2
 * - 5 points for level 3
 * - 8 points for level 4 or higher
 */
public class StoneScorer {
    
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
        
        // The stone score depends on the level (1-indexed) of the stone die in the building
        // Level 1 (bottom): 2 points
        // Level 2: 3 points
        // Level 3: 5 points
        // Level 4+: 8 points
        
        for (int row = 0; row < building.getRows(); row++) {
            for (int col = 0; col < building.getColumns(); col++) {
                int stackHeight = building.getHeight(row, col);
                
                for (int level = 0; level < stackHeight; level++) {
                    if (building.getMaterial(row, col, level) == Material.STONE) {
                        // Convert 0-indexed level to 1-indexed level for scoring purposes
                        int scoringLevel = level + 1;
                        
                        switch (scoringLevel) {
                            case 1:
                                totalScore += 2;
                                break;
                            case 2:
                                totalScore += 3;
                                break;
                            case 3:
                                totalScore += 5;
                                break;
                            default: // 4 or higher
                                totalScore += 8;
                                break;
                        }
                    }
                }
            }
        }
        
        return totalScore;
    }
}