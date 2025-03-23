package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;

/**
 * Renderer for an unstyled text block
 */
public class TextRenderer extends BlockRenderer {
    /**
     * EFFECTS: Constructs a new text renderer
     */
    public TextRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    /**
     * MODIFIES: renderer
     * EFFECTS: Draw this data to the screen as unstyled text
     */
    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", "") + "\n",
                new TextStyle.TextStyleBuilder().build());

        renderer.closeSection();
    }
}
