package renderer.headings;

import java.awt.Color;

import model.BlockData;
import renderer.HeadingRenderer;
import ui.Renderer;

/**
 * Renderer for a fourth level heading
 */
public class HeadingFourRenderer extends HeadingRenderer {
    static final Color TEXT_COLOR = Color.decode("#11a8cd");
    static final int FONT_SIZE = 24;

    /**
     * EFFECTS: Constructs a new HeadingFourRenderer
     */
    public HeadingFourRenderer(BlockData data, Renderer renderer) {
        super(data, renderer, TEXT_COLOR, FONT_SIZE);
    }
}
