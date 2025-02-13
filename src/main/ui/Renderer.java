package ui;

import model.Selection;

/**
 * Handles the rendering of objects to the screen
 */
public interface Renderer {
    public void drawCaret(Selection selection, boolean isBlockCaret, int offset);

    public void openSection();

    public void closeSection();

    public void drawText(String text, TextStyle style);

    public void flush();
}
