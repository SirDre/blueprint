package main.building;

public class Die {
    
    private final Material material; // A final Material field to hold this Die's material.
    private final int face; // field to hold the number on the top of the die - its face.


    /*
     * Default Constructor
     * Constructs a die with a String representing the die (as in assignment 1).
     */
    public Die(String die) {
        this.material = Material.WOOD;
        this.face = 0;
    }

    /*
     * Copy constructor.
     * Creates a deep copy of another Die.
     * 
     * @param die the Die to copy
     */
    public Die(Die die) { 
        this.material = die.material;
        this.face = die.face;
    }

    /*
    * Die Constructor
    * An overloaded constructor. Constructs a die with the provided material and the provided face.
    */
    public Die(Material material, int face) {
        this.material = material; 
        this.face = face;
    }

    /*
    * getMaterial
    *
    * @return the material of this die
    */
    public Material getMaterial() {
        return material;
    } 

    /*
    * getFace
    *
    * @return the face value of this die
    */
    public int getFace() {
        return face;
    }

    /*
    * getFace
    * The format is the first letter of the material followed by the face value.
    * @return the string face of this Die.
    */
    @Override
    public String toString() {
        super.toString();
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
