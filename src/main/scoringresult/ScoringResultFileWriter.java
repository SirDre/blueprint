package main.scoringresult;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * ScoringResultFileWriter Class - 
 * Writes a ScoringResult to a file in the
 * format shown in the example files.
 */
public class ScoringResultFileWriter {

    // ScoringResult for scoring result and total
    private final ScoringResult result;

    /**
     * ScoringResultFileWriter() - Default constructor for the given scoring result.
     * 
     * @param result the scoring result to be written to a file
     */
    public ScoringResultFileWriter() {
        this.result = null;
    }

    /**
     * ScoringResultFileWriter(ScoreResult) - 
     * Constructor for the given scoring
     * result.
     * 
     * @param result the scoring result to be written to a file
     */
    public ScoringResultFileWriter(ScoringResult result) {
        this.result = result;
    }

    /**
     * write(String) - 
     * Writes the scoring result to the specified file path.
     * 
     * @param resultPath the path where the result should be written
     * @throws IOException if an I/O error occurs during writing
     */
    public void write(String resultPath) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter(resultPath));

        // Write the blueprint pattern
        writer.write(result.getBlueprint().toString());
        writer.write("\n");
        writer.write("\n"); // Add an extra newline for the empty line between blueprint and building

        // Write the building representation directly from the Building object
        writer.write(result.getBuilding().toString());
        writer.write("\n");
        writer.write("\n");

        // Write the score breakdown table
        // Write table header
        writer.write("+-----------+----+");
        writer.write("\n");

        // Write material scores
        writer.write(String.format("| %-9s | %2d |", "glass", result.getGlassScore()));
        writer.write("\n");
        writer.write(String.format("| %-9s | %2d |", "recycled", result.getRecycledScore()));
        writer.write("\n");
        writer.write(String.format("| %-9s | %2d |", "stone", result.getStoneScore()));
        writer.write("\n");
        writer.write(String.format("| %-9s | %2d |", "wood", result.getWoodScore()));
        writer.write("\n");
        writer.write(String.format("| %-9s | %2d |", "**bonus**", result.getBonusScore()));
        writer.write("\n");

        // Write table divider
        writer.write("+===========+====+");
        writer.write("\n");

        // Write total score
        writer.write(String.format("| %-9s | %2d |", "total", result.getTotalScore()));
        writer.write("\n");

        // Write table footer
        writer.write("+-----------+----+");
        writer.write("\n");
        writer.write("\n");

        // Write rule violations
        writer.write("Rule violations: " + result.getViolations().toString());

        writer.close(); // Always close the writer

    }
 
}
