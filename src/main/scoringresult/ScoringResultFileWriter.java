package main.scoringresult;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import main.building.Building;

/**
 * ScoringResultFileWriter Class - Writes a ScoringResult to a file in the
 * format shown in the example files.
 */
public class ScoringResultFileWriter {
    
    // ScoringResult for scoring result and total
    private final ScoringResult result;

    /**
     * ScoringResultFileWriter() - 
     * Default constructor for the given
     * scoring result.
     * 
     * @param result the scoring result to be written to a file
     */
    public ScoringResultFileWriter() {
        this.result = null;
    }

    /**
     * ScoringResultFileWriter(ScoreResult) - 
     * Constructor for the given
     * scoring result.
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
        BufferedWriter writer = new BufferedWriter(new FileWriter(resultPath));

        // Write the blueprint pattern
        writer.write(result.getBlueprint().toString());
        writer.newLine();
        writer.newLine(); // Add an extra newline for the empty line between blueprint and building

        // Write the building representation directly from the Building object
        writer.write(result.getBuilding().toString());
        writer.newLine();
        writer.newLine();

        // Write the score breakdown table
        writeScoreTable(writer);
        writer.newLine();
        writer.newLine();

        // Write rule violations
        writer.write("Rule violations: " + result.getViolations().toString());

        // Close the writer
        writer.close();
    }

    /**
     * writeScoreTable(BufferedWriter) - 
     * Helper method to write the score breakdown
     * table.
     * 
     * @param writer the BufferedWriter to write to
     * @throws IOException if an I/O error occurs during writing
     */
    private void writeScoreTable(BufferedWriter writer) throws IOException {
        // Write table header
        writer.write("+-----------+----+");
        writer.newLine();

        // Write material scores
        writeScoreLine(writer, "glass", result.getGlassScore());
        writeScoreLine(writer, "recycled", result.getRecycledScore());
        writeScoreLine(writer, "stone", result.getStoneScore());
        writeScoreLine(writer, "wood", result.getWoodScore());
        writeScoreLine(writer, "**bonus**", result.getBonusScore());

        // Write table divider
        writer.write("+===========+====+");
        writer.newLine();

        // Write total score
        writeScoreLine(writer, "total", result.getTotalScore());

        // Write table footer
        writer.write("+-----------+----+");
    }

    /**
     * writeScoreLine(BufferedWriter, String, int) - Helper method to write a single
     * score line in the table.
     * 
     * @param writer the BufferedWriter to write to
     * @param label  the label for the score (material name or "total")
     * @param score  the score value
     * @throws IOException if an I/O error occurs during writing
     */
    private void writeScoreLine(BufferedWriter writer, String label, int score) throws IOException {
        writer.write(String.format("| %-9s | %2d |", label, score));
        writer.newLine();
    }
}