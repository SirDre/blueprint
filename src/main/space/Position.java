package main.space;

import java.util.ArrayList;
import java.util.List;
import main.building.Die;

/**
 * Provides a superclass for Row and Col.
 */
public abstract class Position {

    private final int val;

    /**
     * List of dice associated with this position (for building file reading).
     * This is used when parsing building files to store the dice before adding
     * them to the building.
     */
    private List<Die> dice;

    /**
     * Constructs a Position with the given value.
     * 
     * @param val the position value
     */
    public Position(int val) {
        this.val = val;
        this.dice = new ArrayList<>();
    }

    /**
     * Returns the value of this position.
     * 
     * @return the position value
     */
    public int getVal() {
        return val;
    }
    
    /**
     * Adds a die to this position.
     * 
     * @param die the die to add
     */
    public void addDie(Die die) {
        if (dice == null) {
            dice = new ArrayList<>();
        }
        dice.add(die);
    }
    
    /**
     * Returns the list of dice at this position.
     * 
     * @return the list of dice
     */
    public List<Die> getDice() {
        return dice;
    }
    
    /**
     * Clears all dice from this position.
     */
    public void clearDice() {
        if (dice != null) {
            dice.clear();
        }
    }
    
    /**
     * Returns the number of dice at this position.
     * 
     * @return the number of dice
     */
    public int getDiceCount() {
        return dice == null ? 0 : dice.size();
    }
    
    /**
     * DicePosition - Utility class for working with positions and dice during file loading.
     * This class helps track row, column, and dice lists during building file parsing.
     */
    public static class DicePosition {
        private int row;
        private int col;
        private List<Die> dice;
        
        /**
         * Constructs a DicePosition with the given row and column.
         * 
         * @param row the row number
         * @param col the column number
         */
        public DicePosition(int row, int col) {
            this.row = row;
            this.col = col;
            this.dice = new ArrayList<>();
        }
        
        /**
         * Returns the row number.
         * 
         * @return the row number
         */
        public int getRow() {
            return row;
        }
        
        /**
         * Returns the column number.
         * 
         * @return the column number
         */
        public int getCol() {
            return col;
        }
        
        /**
         * Returns the list of dice.
         * 
         * @return the list of dice
         */
        public List<Die> getDice() {
            return dice;
        }
        
        /**
         * Adds a die to this position.
         * 
         * @param die the die to add
         */
        public void addDie(Die die) {
            dice.add(die);
        }
    }
}