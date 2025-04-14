package main.scoringresult;

import main.blueprint.Blueprint;
import main.building.Building;
import main.exceptions.checked.InvalidPlacementException;
import main.violations.RuleViolation;
import main.violations.ViolationList;
import main.scorers.GlassScorer;
import main.scorers.RecycledScorer;
import main.scorers.StoneScorer;
import main.scorers.WoodScorer;
import main.space.Col;
import main.space.Row;
import main.space.Space;

/**
 * ScoringResult Represents the result of scoring a building against a
 * blueprint. This class calculates scores for different materials according to
 * the Blueprints game rules and determines if the building matches its
 * blueprint.
 */
public class ScoringResult {
    // Constants for scoring calculations
    private static final int BLUEPRINT_BONUS = 6;

    private final Blueprint blueprint;
    private final Building building;
    private final ViolationList violations;

    // Scores for each material type and total
    private int glassScore;
    private int recycledScore;
    private int stoneScore;
    private int woodScore;
    private int bonusScore;
    private int totalScore;

    /**
     * ScoringResult() - Default constructor for blueprint and building. Calculates
     * scores for all materials and determines if the building matches the
     * blueprint.
     * 
     * @param blueprint the blueprint to score against
     * @param building  the building to score
     */
    public ScoringResult() {
        this.blueprint = new Blueprint();
        this.building = new Building();
        this.violations = new ViolationList();

        // Check for rule violations in the building
        checkViolations();

        // If there are violations, all scores should be zero
        if (violations.hasViolations()) {
            glassScore = 0;
            recycledScore = 0;
            stoneScore = 0;
            woodScore = 0;
            bonusScore = 0;
            totalScore = 0;
            return;
        }
    }

    /**
     * ScoringResult Constructor for blueprint and building. Calculates scores for
     * all materials and determines if the building matches the blueprint.
     * 
     * @param blueprint the blueprint to score against
     * @param building  the building to score
     * @throws InvalidPlacementException if the building has stacks on prohibited spaces
     */
    public ScoringResult(Blueprint blueprint, Building building) throws InvalidPlacementException {
        this.blueprint = blueprint;
        this.building = building;
        this.violations = new ViolationList();

        // First check for invalid placement - this must be done before other checks
        checkInvalidPlacement();

        // Check for rule violations in the building
        checkViolations();

        // If there are violations or if the building is empty, all scores should be zero
        if (violations.hasViolations() || building.isEmpty()) {
            glassScore = 0;
            recycledScore = 0;
            stoneScore = 0;
            woodScore = 0;
            bonusScore = 0;
            totalScore = 0;
        } else {
            // Calculate scores for each material type
            calculateAllScores();
        }
    }

    /**
     * Helper method to calculate all scores
     */
    private void calculateAllScores() {
        try {
            // Calculate scores for each material type
            glassScore = getGlassScore();
            recycledScore = getRecycledScore();
            stoneScore = getStoneScore();
            woodScore = getWoodScore();
            
            // Calculate blueprint bonus
            bonusScore = getBonusScore();
            
            // Calculate total score
            totalScore = glassScore + recycledScore + stoneScore + woodScore + bonusScore;
        } catch (Exception e) {
            // If any exception occurs during calculation, set all scores to zero
            glassScore = 0;
            recycledScore = 0;
            stoneScore = 0;
            woodScore = 0;
            bonusScore = 0;
            totalScore = 0;
        }
    }

    /**
     * Returns the blueprint used for scoring.
     * 
     * @return the blueprint
     */
    public Blueprint getBlueprint() {
        return blueprint;
    }

    /**
     * Returns the building being scored.
     * 
     * @return the building
     */
    public Building getBuilding() {
        return building;
    }

    /**
     * Returns the list of rule violations detected during scoring.
     * 
     * @return the violation list
     */
    public ViolationList getViolations() {
        return new ViolationList(violations);
    }

    /**
     * getGlassScore - Glass dice score their face value. Calculates the score for
     * glass dice. Returns the score for glass dice.
     * 
     * @return the glass score
     */
    public int getGlassScore() {
        // Return cached value if already calculated
        if (glassScore > 0) {
            return glassScore;
        }
        
        // Return 0 if there are violations or the building is empty
        if (violations.hasViolations() || building.isEmpty()) {
            return 0;
        }
        
        try {
            GlassScorer scorer = new GlassScorer(building);
            return scorer.score();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * getRecycledScore - Recycled dice score based on the total number used:
     * 2/5/10/15/20/30 points for 1/2/3/4/5/6 dice. Calculates the score for
     * recycled dice. Returns the score for recycled dice.
     * 
     * @return the recycled score
     */
    public int getRecycledScore() {
        // Return cached value if already calculated
        if (recycledScore > 0) {
            return recycledScore;
        }
        
        // Return 0 if there are violations or the building is empty
        if (violations.hasViolations() || building.isEmpty()) {
            return 0;
        }
        
        try {
            RecycledScorer scorer = new RecycledScorer(building);
            return scorer.score();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * getStoneScore - Stone dice score based on their level in the building:
     * 2/3/5/8 points for being on the 1st/2nd/3rd/4th+ level. Calculates the score
     * for stone dice. Returns the score for stone dice.
     * 
     * @return the stone score
     */
    public int getStoneScore() {
        // Return cached value if already calculated
        if (stoneScore > 0) {
            return stoneScore;
        }
        
        // Return 0 if there are violations or the building is empty
        if (violations.hasViolations() || building.isEmpty()) {
            return 0;
        }
        
        try {
            StoneScorer scorer = new StoneScorer(building);
            return scorer.score();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * getWoodScore - Wood dice score 2 points per adjacent die. Calculates the
     * score for wood dice. Returns the score for wood dice.
     * 
     * @return the wood score
     */
    public int getWoodScore() {
        // Return cached value if already calculated
        if (woodScore > 0) {
            return woodScore;
        }
        
        // Return 0 if there are violations or the building is empty
        if (violations.hasViolations() || building.isEmpty()) {
            return 0;
        }
        
        try {
            WoodScorer scorer = new WoodScorer(building);
            return scorer.score();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * getBonusScore - Calculates the blueprint bonus score. A bonus of 6 points is
     * awarded if the building perfectly matches the blueprint. Returns the
     * blueprint bonus score.
     * 
     * @return the bonus score
     */
    public int getBonusScore() {
        // Return cached value if already calculated
        if (bonusScore > 0) {
            return bonusScore;
        }
        
        // If there are any rule violations, no bonus is awarded
        if (violations.hasViolations()) {
            return 0;
        }
        
        try {
            // Check if the building matches the blueprint
            if (checkBlueprintMatch()) {
                return BLUEPRINT_BONUS;
            } else {
                return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Helper method to check if a building matches a blueprint
     * 
     * @return true if the building matches the blueprint, false otherwise
     */
    private boolean checkBlueprintMatch() {
        // Check if the building has any rule violations
        if (violations.hasViolations()) {
            return false;
        }

        // Special case: if building is empty, check if blueprint allows empty
        if (building.isEmpty()) {
            // For empty buildings, check if all spaces in the blueprint are either:
            // 1. Prohibited spaces (marked with X)
            // 2. Have a target height of 0 (not specified)
            for (int row = 1; row <= Building.MAX_ROWS; row++) {
                for (int col = 1; col <= Building.MAX_COLS; col++) {
                    Space space = Space.from(Row.at(row), Col.at(col));
                    int blueprintHeight = blueprint.getHeight(space);
                    
                    // If the blueprint specifies a height greater than 0, the empty building doesn't match
                    if (blueprintHeight > 0) {
                        return false;
                    }
                }
            }
            return true; // All spaces are either prohibited or unspecified
        }

        // Check each position in the blueprint
        for (int row = 0; row < Building.MAX_ROWS; row++) {
            for (int col = 0; col < Building.MAX_COLS; col++) {

                // Get the space at this position
                Space space = Space.from(Row.at(row + 1), Col.at(col + 1));

                // Blueprint coordinates are 1-based
                int blueprintHeight = blueprint.getHeight(space);
                
                // Building coordinates are 0-based
                int buildingHeight = building.getHeight(row, col);
                
                // If this is a prohibited space (marked with X in the blueprint)
                if (blueprintHeight == -1) {
                    // There should be no dice here
                    if (buildingHeight > 0) {
                        return false;
                    }
                }
                // If there's a target height, the stack must match exactly
                else if (blueprintHeight > 0) {
                    if (buildingHeight != blueprintHeight) {
                        return false;
                    }
                }
                // If the blueprint has a 0 (empty or not specified), any height is allowed
            }
        }
        
        // If we got here, all positions match the blueprint
        return true;
    }

    /**
     * getTotalScore - Calculates the total score by summing all material scores and
     * bonus. Returns the total score (sum of all material scores and bonus).
     * 
     * @return the total score
     */
    public int getTotalScore() {
        return totalScore;
    }

    /**
     * Checks if the building has any stacks on prohibited spaces in the blueprint.
     * This method must be called before other validation to ensure the exception
     * is thrown first.
     * 
     * @throws InvalidPlacementException if the building has stacks on prohibited spaces
     */
    private void checkInvalidPlacement() throws InvalidPlacementException {
        // If building is empty, there can't be any invalid placements
        if (building.isEmpty()) {
            return;
        }
        
        for (int row = 0; row < Building.MAX_ROWS; row++) {
            for (int col = 0; col < Building.MAX_COLS; col++) {
                // Get the space at this position (convert from 0-based to 1-based indices)
                Space space = Space.from(Row.at(row + 1), Col.at(col + 1));

                // Check if this is a prohibited space in the blueprint
                if (blueprint.isProhibitedSpace(space)) {
                    // If there are dice here, it's an invalid placement
                    if (building.getHeight(row, col) > 0) {
                        throw new InvalidPlacementException(
                            String.format("Invalid placement happened at %s.", space));
                    }
                }
            }
        }
    }

    /**
     * checkViolations() - 
     * Checks for rule violations in the building.
     * Updates the violations list accordingly.
     */
    private void checkViolations() {
        // If building is empty, there are no violations
        if (building.isEmpty()) {
            return;
        }
        
        // First, check for standard rule violations in the building
        ViolationList buildingViolations = building.getViolations();
        violations.addAll(buildingViolations);

        // Check for invalid placement against the blueprint
        for (int row = 0; row < Building.MAX_ROWS; row++) {
            for (int col = 0; col < Building.MAX_COLS; col++) {
                // Get the space at this position
                Space space = Space.from(Row.at(row + 1), Col.at(col + 1));

                // Check if this is a prohibited space in the blueprint
                if (blueprint.isProhibitedSpace(space)) {
                    // If there are dice here, it's an invalid placement
                    if (building.getHeight(row, col) > 0) {
                        violations.add(RuleViolation.INVALID_PLACEMENT);
                    }
                }
            }
        }
    }
}