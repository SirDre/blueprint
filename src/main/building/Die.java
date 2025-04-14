package main.building;

import main.exceptions.runtime.InvalidDieFaceException;
import main.exceptions.runtime.InvalidDieMaterialException;

/**
 * Dice Class -
 * in a building must follow placement rules - a die can only be placed on top
 * of a die with equal or lower value.
 * Each die has two main properties:
 * <ul>
 * <li>material: The type of building material (Wood, Recycled, Stone, or
 * Glass)</li>
 * <li>face: The number on the top face of the die (1-6)</li>
 * </ul>
 * <p>
 * According to the rulebook:
 * <ul>
 * <li>WOOD (orange): 2 points per adjacent die</li>
 * <li>RECYCLED (green): 2/5/10/15/20/30 points for using 1/2/3/4/5/6 dice</li>
 * <li>STONE (black): 2/3/5/8 points for being on the 1st/2nd/3rd/4th+
 * level</li>
 * <li>GLASS (clear): Worth the face value</li>
 * </ul>
 * <p>
 */
public class Die {

    private final Material material; // A final Material field to hold this Die's material.
    private final int face; // field to hold the number on the top of the die - its face.

    /**
     * Default Constructor
     * Constructs a die with a String representing the die (as in assignment 1).
     * The format is a letter representing the material followed by a number for the
     * face.
     * For example: "W3" = Wood die with face value 3, "G6" = Glass die with face
     * value 6
     * 
     * @throws InvalidDieMaterialException if the material character is invalid
     * @throws InvalidDieFaceException     if the face value is not in [1, 6]
     */
    public Die(String die) {
        Material materials = null; // Initialize to null to detect invalid materials
        int faces = 1; // Default face value

        if (die != null && die.length() >= 2) {
            char materialChar = die.charAt(0);
            char faceChar = die.charAt(1);

            // Parse material using a loop through enum values
            boolean found = false;
            for (Material m : Material.values()) {
                if (!found && m.toString().charAt(0) == materialChar) {
                    materials = m;
                    found = true;
                }
            }

            // Throw exception if the material is invalid
            if (!found) {
                throw new InvalidDieMaterialException(String.format("Invalid die material: %c.", materialChar));
            }

            // Parse face value
            if (Character.isDigit(faceChar)) {
                faces = Character.getNumericValue(faceChar);

                // Validate face value (assuming valid range is 1-6)
                if (faces < 1 || faces > 6) {
                    throw new InvalidDieFaceException(String.format("Invalid die face: %d.", faces));
                }
            } else {
                throw new InvalidDieFaceException(String.format("Invalid die face: %c.", faceChar));
            }
        } else {
            throw new IllegalArgumentException("Die string must be at least 2 characters.");
        }

        this.material = materials;
        this.face = faces;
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
     * An overloaded constructor. Constructs a die with the provided material and
     * the provided face.
     * 
     * @param material The material of the die
     * @param face The face value of the die (must be between 1 and 6)
     * @throws InvalidDieFaceException if the face value is not in [1, 6]
     */
    public Die(Material material, int face) {
        // Validate the material (cannot be null)
        if (material == null) {
            throw new InvalidDieMaterialException("Die material cannot be null.");
        }
        
        // Validate the face value
        if (face < 1 || face > 6) {
            throw new InvalidDieFaceException(String.format("Invalid die face: %d.", face));
        }
        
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
     * 
     * @return the string face of this Die.
     */
    @Override
    public String toString() {
        for (Material m : Material.values()) {
            if (material == m) {
                return m.toString().substring(0, 1) + face;
            }
        }
        return "Invalid Material";
    }

    /**
     * equals() -
     * Compares this Die object to the specified object for equality.
     * is a Die object, and has the same face value and material as this Die.
     * 
     * Copy of that building, - memory references fix for Building test
     *
     * @param obj the object to compare this Die against
     * @return true if the given object represents a Die equivalent to this Die,
     *         false otherwise
     */
    @Override
    public boolean equals(Object other) {
        boolean isEqual = false;
        // Check if the object is compared with itself
        if (this == other) {
            isEqual = true;
        } else if (other != null && getClass() == other.getClass()) {
            Die another = (Die) other;
            isEqual = (this.face == another.face && this.material == another.material);
        }
        // Return the result
        return isEqual;
    }

}