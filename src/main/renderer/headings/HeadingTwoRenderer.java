package renderer.headings;

import java.awt.Color;

import model.BlockData;
import renderer.HeadingRenderer;
import ui.Renderer;

/**
 * Renderer for a second level heading
 */
public class HeadingTwoRenderer extends HeadingRenderer {
    static final Color TEXT_COLOR = Color.decode("#e5e510");
    static final int FONT_SIZE = 32;

    /**
     * EFFECTS: Constructs a new HeadingTwoRenderer
     */
    public HeadingTwoRenderer(BlockData data, Renderer renderer) {
        super(data, renderer, TEXT_COLOR, FONT_SIZE);
    }
}
