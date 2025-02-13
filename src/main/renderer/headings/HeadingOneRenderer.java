package renderer.headings;

import java.awt.Color;

import model.BlockData;
import renderer.HeadingRenderer;
import ui.Renderer;

/**
 * Renderer for a first level heading
 */
public class HeadingOneRenderer extends HeadingRenderer {
    static final Color TEXT_COLOR = Color.decode("#cd3131");
    static final int FONT_SIZE = 36;

    /**
     * EFFECTS: Constructs a new HeadingOneRenderer
     */
    public HeadingOneRenderer(BlockData data, Renderer renderer) {
        super(data, renderer, TEXT_COLOR, FONT_SIZE);
    }
}
