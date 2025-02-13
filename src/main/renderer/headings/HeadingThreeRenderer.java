package renderer.headings;

import java.awt.Color;

import model.BlockData;
import renderer.HeadingRenderer;
import ui.Renderer;

public class HeadingThreeRenderer extends HeadingRenderer {
    static final Color TEXT_COLOR = Color.decode("#0dbc79");
    static final int FONT_SIZE = 28;

    public HeadingThreeRenderer(BlockData data, Renderer renderer) {
        super(data, renderer, TEXT_COLOR, FONT_SIZE);
    }
}
