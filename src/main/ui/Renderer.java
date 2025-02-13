package ui;

import model.Selection;

public interface Renderer {
    public void drawCaret(Selection selection, boolean isBlockCaret);

    public void drawText(String text, TextStyle style);

    public void flush();
}
