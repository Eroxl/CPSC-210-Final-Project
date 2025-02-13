package ui;

import utils.ColorToAnsiIndex;
import model.Selection;

class TerminalRenderer implements Renderer {
    String output;

    public TerminalRenderer() {
        this.output = "";
    }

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

    @Override
    public void flush() {
        System.out.print("\033[2J\033[H" + output);
        output = "";
    }

    @Override
    public void drawCaret(Selection selection, boolean isBlockCaret, int offset) {
        output += isBlockCaret ? "\033[2 q" : "\033[5 q";
        output += "\033[?25h";

        output += String.format("\033[%d;%dH", selection.getRow() + 1, selection.getColumn() + 1 + offset);
    }

    @Override
    public void openSection() {
        output += "\033[0G";
    }

    public void closeSection() {
        output += "\033[0m\n";
    }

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
