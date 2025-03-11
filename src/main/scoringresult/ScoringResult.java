package main.scoringresult;

import main.blueprint.Blueprint;
import main.building.Building;
import main.building.Material;
import main.violations.RuleViolation;
import main.violations.ViolationList;

/**
 * Represents the result of scoring a building against a blueprint.
 * This class calculates scores for different materials according to the Blueprints game rules
 * and determines if the building matches its blueprint.
 */
public class ScoringResult {
    // Constants for scoring calculations
    private static final int BLUEPRINT_BONUS = 6;
    private static final int[] RECYCLED_SCORING = {0, 2, 5, 10, 15, 20, 30};
    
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
     * Constructs a new ScoringResult with the provided blueprint and building.
     * Calculates scores for all materials and determines if the building matches the blueprint.
     * 
     * @param blueprint the blueprint to score against
     * @param building the building to score
     */
    public ScoringResult(Blueprint blueprint, Building building) {
        this.blueprint = blueprint;
        this.building = building;
        this.violations = new ViolationList();
        
        // Check for rule violations in the building
        checkViolations();
        
        // Calculate scores for each material type
        calculateGlassScore();
        calculateRecycledScore();
        calculateStoneScore();
        calculateWoodScore();
        
        // Calculate blueprint bonus
        calculateBonusScore();
        
        // Calculate total score
        calculateTotalScore();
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
     * Returns the score for glass dice.
     * Glass dice score their face value.
     * 
     * @return the glass score
     */
    public int getGlassScore() {
        return glassScore;
    }
    
    /**
     * Returns the score for recycled dice.
     * Recycled dice score based on the total number used: 2/5/10/15/20/30 points for 1/2/3/4/5/6 dice.
     * 
     * @return the recycled score
     */
    public int getRecycledScore() {
        return recycledScore;
    }
    
    /**
     * Returns the score for stone dice.
     * Stone dice score based on their level in the building: 2/3/5/8 points for being on the 1st/2nd/3rd/4th+ level.
     * 
     * @return the stone score
     */
    public int getStoneScore() {
        return stoneScore;
    }
    
    /**
     * Returns the score for wood dice.
     * Wood dice score 2 points per adjacent die.
     * 
     * @return the wood score
     */
    public int getWoodScore() {
        return woodScore;
    }
    
    /**
     * Returns the blueprint bonus score.
     * A bonus of 6 points is awarded if the building perfectly matches the blueprint.
     * 
     * @return the bonus score
     */
    public int getBonusScore() {
        return bonusScore;
    }
    
    /**
     * Returns the total score (sum of all material scores and bonus).
     * 
     * @return the total score
     */
    public int getTotalScore() {
        return totalScore;
    }
    
    /**
     * Checks for rule violations in the building against the blueprint.
     * Updates the violations list accordingly.
     */
    private void checkViolations() {
        // First, check for standard rule violations in the building
        ViolationList buildingViolations = building.checkViolations();
        violations.addAll(buildingViolations);
        
        // Then check if the building matches the blueprint layout
        // This will check for INVALID_PLACEMENT violations
        if (!building.matchesBlueprint(blueprint)) {
            // If there's no other violations but the building doesn't match the blueprint,
            // it's likely an INVALID_PLACEMENT violation
            if (!buildingViolations.hasViolations() && !violations.hasViolations()) {
                violations.add(RuleViolation.INVALID_PLACEMENT);
            }
        }
        
        // If there are rule violations, all scores should be zero
        if (violations.hasViolations()) {
            glassScore = 0;
            recycledScore = 0;
            stoneScore = 0;
            woodScore = 0;
            bonusScore = 0;
            totalScore = 0;
        }
    }
    
    /**
     * Calculates the score for glass dice.
     * Glass dice score their face value.
     */
    private void calculateGlassScore() {
        glassScore = building.calculateGlassScore();
    }
    
    /**
     * Calculates the score for recycled dice.
     * Recycled dice score based on the total number used.
     */
    private void calculateRecycledScore() {
        int recycledCount = building.countDiceOfMaterial(Material.RECYCLED);
        recycledScore = recycledCount > 0 && recycledCount <= RECYCLED_SCORING.length - 1 
                        ? RECYCLED_SCORING[recycledCount] : 0;
    }
    
    /**
     * Calculates the score for stone dice.
     * Stone dice score based on their level in the building.
     */
    private void calculateStoneScore() {
        stoneScore = building.calculateStoneScore();
    }
    
    /**
     * Calculates the score for wood dice.
     * Wood dice score 2 points per adjacent die.
     */
    private void calculateWoodScore() {
        woodScore = building.calculateWoodScore();
    }
    
    /**
     * Calculates the blueprint bonus score.
     * A bonus of 6 points is awarded if the building perfectly matches the blueprint.
     */
    private void calculateBonusScore() {
        // Check if building perfectly matches blueprint
        bonusScore = building.matchesBlueprint(blueprint) && !violations.hasViolations() 
                    ? BLUEPRINT_BONUS : 0;
    }
    
    /**
     * Calculates the total score by summing all material scores and bonus.
     */
    private void calculateTotalScore() {
        totalScore = glassScore + recycledScore + stoneScore + woodScore + bonusScore;
    }
}