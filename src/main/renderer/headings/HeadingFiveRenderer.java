package renderer.headings;

import java.awt.Color;

import model.BlockData;
import renderer.HeadingRenderer;
import ui.Renderer;

/**
 * Renderer for a fifth level heading
 */
public class HeadingFiveRenderer extends HeadingRenderer {
    static final Color TEXT_COLOR = Color.decode("#bc3fbc");
    static final int FONT_SIZE = 20;

    /**
     * EFFECTS: Constructs a new HeadingFiveRenderer
     */
    public HeadingFiveRenderer(BlockData data, Renderer renderer) {
        super(data, renderer, TEXT_COLOR, FONT_SIZE);
    }
}
