package main.building;

/**
 * Dice Class -
 * in a building must follow placement rules - a die can only be placed on top
 * of a die with equal or lower value.
 * Each die has two main properties:
 * <ul>
 *   <li>material: The type of building material (Wood, Recycled, Stone, or Glass)</li>
 *   <li>face: The number on the top face of the die (1-6)</li>
 * </ul>
 * <p>
 * According to the rulebook:
 * <ul>
 *   <li>WOOD (orange): 2 points per adjacent die</li>
 *   <li>RECYCLED (green): 2/5/10/15/20/30 points for using 1/2/3/4/5/6 dice</li>
 *   <li>STONE (black): 2/3/5/8 points for being on the 1st/2nd/3rd/4th+ level</li>
 *   <li>GLASS (clear): Worth the face value</li>
 * </ul>
 * <p>
 */
public class Die {
    
    private final Material material; // A final Material field to hold this Die's material.
    private final int face; // field to hold the number on the top of the die - its face.


    /**
     * Default Constructor
     * Constructs a die with a String representing the die (as in assignment 1).
     * The format is a letter representing the material followed by a number for the face.
     * For example: "W3" = Wood die with face value 3, "G6" = Glass die with face value 6
     */
    public Die(String die) {
        if (die != null && die.length() >= 2) {
            char materialChar = die.charAt(0);
            char faceChar = die.charAt(1);
            
            // Parse material
            switch (materialChar) {
                case 'W':
                    this.material = Material.WOOD;
                    break;
                case 'R':
                    this.material = Material.RECYCLED;
                    break;
                case 'S':
                    this.material = Material.STONE;
                    break;
                case 'G':
                    this.material = Material.GLASS;
                    break;
                default:
                    this.material = Material.WOOD; // Default to WOOD if unrecognized
            }
            
            // Parse face value
            if (Character.isDigit(faceChar)) {
                this.face = Character.getNumericValue(faceChar);
            } else {
                this.face = 0; // Default to 0 if not a digit
            }
        } else {
            // Default values if the string is null or too short
            this.material = Material.WOOD;
            this.face = 0;
        }
    }

    /**
     * Copy constructor.
     * Creates a deep copy of another Die.
     * 
     * @param die the Die to copy
     */
    public Die(Die die) { 
        this.material = die.material;
        this.face = die.face;
    }

    /**
    * Die Constructor
    * An overloaded constructor. Constructs a die with the provided material and the provided face.
    */
    public Die(Material material, int face) {
        this.material = material; 
        this.face = face;
    }

    /**
    * getMaterial() -
    *
    * @return the material of this die
    */
    public Material getMaterial() {
        return material;
    } 

    /**
    * getFace() -
    *
    * @return the face value of this die
    */
    public int getFace() {
        return face;
    }

    /**
    * toString () -
    * The format is the first letter of the material followed by the face value.
    * @return the string face of this Die.
    */
    @Override
    public String toString() {
        String mCode;
        
        if (material == Material.WOOD) {
            mCode = "W";
        } else if (material == Material.RECYCLED) {
            mCode = "R";
        } else if (material == Material.STONE) {
            mCode = "S";
        } else if (material == Material.GLASS) {
            mCode = "G";
        } else {
            mCode = " ";
        }
        
        return mCode + face;
    }     
}