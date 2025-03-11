package main.building;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a building from a file.
 * The format of the file expected is a grid:
 * - "--|--" represents empty spaces
 * - "==+==" represents section dividers (not part of the building)
 * - Entries like "W3", "S6" represent dice with material and value
 *   (W=Wood, S=Stone, R=Recycled, G=Glass)
 * 
 * The file is read from top to bottom, where:
 * - The top section in the file represents row 2 in the building
 * - The middle section in the file represents row 1 in the building
 * - The bottom section in the file represents row 0 in the building
 */
public class BuildingFileReader {

    private static final String EMPTY_SPACE = "--";
    private static final String DIVIDER = "\\|"; // Regex for splitting on vertical bar
    private static final String SECTION_DIVIDER = "==+=="; 

    /**
     * Private constructor to prevent instantiation
     */
    private BuildingFileReader() {        
    }

    /**
     * Loads a building from a file.
     * 
     * @param filenamePath the path to the building file
     * @return a Building object constructed from the file contents
     * @throws Exception if the file cannot be read or has an invalid format
     */
    public static Building load(String filenamePath) throws Exception {
        Building building = new Building();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filenamePath))) {
            List<String> lines = new ArrayList<>();
            String line;
            
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            
            if (lines.isEmpty()) {
                return building; // Empty file, return empty building
            }
            
            // Process the building sections
            List<List<String>> sections = new ArrayList<>();
            List<String> currentSection = new ArrayList<>();
            
            for (String currentLine : lines) {
                if (currentLine.equals(SECTION_DIVIDER)) {
                    if (!currentSection.isEmpty()) {
                        sections.add(new ArrayList<>(currentSection));
                        currentSection.clear();
                    }
                } else {
                    currentSection.add(currentLine);
                }
            }
            
            // Add the last section if it's not empty
            if (!currentSection.isEmpty()) {
                sections.add(new ArrayList<>(currentSection));
            }
            
            // Process each section (top to bottom in file = row 2 to 0 in building)
            for (int i = 0; i < sections.size(); i++) {
                List<String> sectionLines = sections.get(i);
                int row = 2 - i; // Map file sections to building rows
                
                // Process each line in the section (top to bottom in file = top to bottom in stack)
                // But we need to add dice from bottom to top in the stack
                // So we'll reverse the order of adding
                List<List<Die>> stacksInRow = new ArrayList<>();
                for (int col = 0; col < 2; col++) {
                    stacksInRow.add(new ArrayList<>());
                }
                
                // First, collect all dice in each stack (top to bottom)
                for (String sectionLine : sectionLines) {
                    String[] cells = sectionLine.split(DIVIDER);
                    
                    // Process left and right positions
                    for (int col = 0; col < Math.min(cells.length, 2); col++) {
                        String cellContent = cells[col].trim();
                        
                        // Skip empty cells
                        if (cellContent.equals(EMPTY_SPACE)) {
                            continue;
                        }
                        
                        // Parse die information
                        if (cellContent.length() == 2) {
                            char materialChar = cellContent.charAt(0);
                            char valueChar = cellContent.charAt(1);
                            
                            // Validate the die format
                            if (valueChar >= '1' && valueChar <= '6') {
                                int value = Character.getNumericValue(valueChar);
                                Material material = getMaterial(materialChar);
                                
                                if (material != null) {
                                    // Create the die
                                    Die die = new Die(material, value);
                                    
                                    // Add to our temporary list (top to bottom)
                                    stacksInRow.get(col).add(die);
                                }
                            }
                        }
                    }
                }
                
                // Now add dice to the building in reverse order (bottom to top)
                for (int col = 0; col < 2; col++) {
                    List<Die> diceInStack = stacksInRow.get(col);
                    for (int j = diceInStack.size() - 1; j >= 0; j--) {
                        building.add(diceInStack.get(j), row, col);
                    }
                }
            }
        } catch (IOException e) {
            throw new Exception("Error reading building file: " + e.getMessage());
        }
        
        // Check for rule violations
        building.checkViolations();
        
        return building;
    }
    
    /**
     * Helper method to convert a character to a Material enum value.
     * 
     * @param materialChar the character representing a material (W, R, S, G)
     * @return the corresponding Material enum value, or null if invalid
     */
    private static Material getMaterial(char materialChar) {
        switch (materialChar) {
            case 'W': return Material.WOOD;
            case 'R': return Material.RECYCLED;
            case 'S': return Material.STONE;
            case 'G': return Material.GLASS;
            default: return null;
        }
    }
}