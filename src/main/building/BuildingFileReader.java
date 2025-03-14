package main.building;

import java.io.BufferedReader;
import java.io.FileReader;

/**
 * BuildingFileReader - reads a building from a file. The format of the file
 * building-01.txt is: [row.1] col.1 = "G3"
 * 
 * [row.2]
 * 
 * [row.3]
 * 
 * 
 * Where: - Each [row.X] indicates the start of a new row section - col.Y = "XZ"
 * entries specify a die at column Y with material X and face value Z
 */
public class BuildingFileReader {

  /**
   * BuildingFileReader() - Private constructor to prevent instantiation
   */
  private BuildingFileReader() {
  }

  /**
   * Loads a building from the specified file path in the new format: [row.1]
   * col.1 = "G3"
   * 
   * [row.2]
   * 
   * [row.3]
   * 
   * @param filenamePath the path to the building file
   * @return a Building object constructed from the file contents
   * @throws Exception if the file cannot be read or has an invalid format
   */
  public static Building load(String filenamePath) throws Exception {
    Building building = new Building();

    try (BufferedReader reader = new BufferedReader(new FileReader(filenamePath))) {
      String line;
      int currentRow = -1;

      while ((line = reader.readLine()) != null) {
        line = line.trim();

        // Process non-empty lines
        if (!line.isEmpty()) {
          // Check if line defines a row
          if (line.startsWith("[row.") && line.endsWith("]")) {
            String rowNumberStr = line.substring(5, line.length() - 1);
            try {
              currentRow = Integer.parseInt(rowNumberStr);
            } catch (NumberFormatException e) {
              throw new Exception("Invalid row format: " + line);
            }
          } else if (currentRow >= 1 && currentRow <= Building.MAX_ROWS && line.startsWith("col.")) {
            // Process column entries if we're in a valid row section
            int equalsPos = line.indexOf('=');
            if (equalsPos != -1) {
              String colPart = line.substring(0, equalsPos).trim();
              String valuePart = line.substring(equalsPos + 1).trim();

              // Extract column number
              if (colPart.startsWith("col.")) {
                String colNumberStr = colPart.substring(4).trim();
                try {
                  int column = Integer.parseInt(colNumberStr);

                  // Extract die information from the quoted value: "G3 S2 W1"
                  if (valuePart.startsWith("\"") && valuePart.endsWith("\"")) {
                    String diceStr = valuePart.substring(1, valuePart.length() - 1);
                    String[] diceArr = diceStr.split(" ");

                    // Process each die in the string
                    for (String dieCode : diceArr) {
                      if (dieCode.length() == 2) {
                        char materialChar = dieCode.charAt(0);
                        char faceChar = dieCode.charAt(1);

                        // Validate face value is a digit between 1-6
                        if (Character.isDigit(faceChar) && faceChar >= '1' && faceChar <= '6') {
                          int faceValue = Character.getNumericValue(faceChar);

                          // Create die only if material is valid
                          if (materialChar == 'W' || materialChar == 'G' || materialChar == 'R'
                              || materialChar == 'S') {

                            // Map material character to Material enum
                            Material material = null;
                            if (materialChar == 'W') {
                              material = Material.WOOD;
                            } else if (materialChar == 'G') {
                              material = Material.GLASS;
                            } else if (materialChar == 'R') {
                              material = Material.RECYCLED;
                            } else if (materialChar == 'S') {
                              material = Material.STONE;
                            }

                            // Create the die and add it to the building
                            Die die = new Die(material, faceValue);
                            building.add(die, currentRow, column);
                          }
                        }
                      }
                    }
                  }
                } catch (NumberFormatException e) {
                  // Invalid column number, skip this line
                }
              }
            }
          }
        }
      }
    }

    // Check for rule violations
    building.getViolations();

    return building;
  }
}