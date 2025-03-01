package ui;

import utils.ColorToAnsiIndex;
import model.Selection;

/**
 * Renders objects to the terminal
 */
public class TerminalRenderer implements Renderer {
    String output;

    /**
     * EFFECTS: Construct a new renderer and reset the screen
     */
    public TerminalRenderer() {
        this.output = "";
    }

    /**
     * EFFECTS: Get the ANSI code for a given font style
     */
    static int fontStyleCode(String fontStyle) {
        switch (fontStyle) {
            case "bold":
                return 1;
            case "italic":
                return 3;
            case "underlined":
                return 4;
            default:
                return 0;
        }
    }

    /**
     * MODIFIES: this
     * EFFECTS: Writes the output to the screen
     */
    @Override
    public void flush() {
        System.out.print("\033[2J\033[H" + output);
        output = "";
    }

    /**
     * MODIFIES: this
     * EFFECTS: Adds the caret to the currrent output
     */
    @Override
    public void drawCaret(Selection selection, boolean isBlockCaret, int offset) {
        output += isBlockCaret ? "\033[2 q" : "\033[5 q";
        output += "\033[?25h";

        output += String.format("\033[%d;%dH", selection.getRow() + 1, selection.getColumn() + 1 + offset);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Opens a section of text
     */
    @Override
    public void openSection() {
        output += "\033[0G";
    }

    /**
     * MODIFIES: this
     * EFFECTS: Closes a section of text
     */
    @Override
    public void closeSection() {
        output += "\033[0m\n";
    }

    /**
     * MODIFIES: this
     * EFFECTS: Add styled text to the output
     */
    @Override
    public void drawText(
            String text,
            TextStyle style) {
        int ansiColorCode = ColorToAnsiIndex.closestAnsiCode(style.getColor());
        int fontStyleCode = fontStyleCode(style.fontStyle);

        String ansiCode = "\033[";

        ansiCode += String.valueOf(fontStyleCode) + ";";

        if (style.getBackgroundColor().getAlpha() != 0) {
            int ansiBackgroundColorCode = ColorToAnsiIndex.closestAnsiCode(style.getBackgroundColor()) + 10;

            ansiCode += String.valueOf(ansiBackgroundColorCode) + ";";
        }

        ansiCode += String.valueOf(ansiColorCode);

        output += String.format("%sm%s", ansiCode, text);
    }
}
