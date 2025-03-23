package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;
import java.awt.Color;

/**
 * Renderer for a fence block
 */
public class FenceRenderer extends BlockRenderer {
    static final Color TEXT_COLOR = Color.decode("#000000");
    static final Color BACKGROUND_COLOR = Color.decode("#bbbbbb");

    static final TextStyle CONTENT_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(TEXT_COLOR)
            .setBackgroundColor(BACKGROUND_COLOR)
            .build();

    /**
     * EFFECTS: Constructs a new fence renderer
     */
    public FenceRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    /**
     * MODIFIES: renderer
     * EFFECTS: Draw this data to the screen as a fence
     */
    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                "   " + data.getProperties().getOrDefault("content", "") + "   \n",
                CONTENT_STYLE);

        renderer.closeSection();
    }

    /**
     * EFFECTS: Gets the amount of columns the cursor needs to be offset in this
     * block, ie for padding or margin
     */
    @Override
    public int getCaretOffset() {
        return 4;
    }
}
