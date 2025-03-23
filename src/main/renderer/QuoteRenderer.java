package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;
import java.awt.Color;

/**
 * The renderer for a quote block
 */
public class QuoteRenderer extends BlockRenderer {
    static final TextStyle INDENT_STYLE = new TextStyle.TextStyleBuilder()
            .setBackgroundColor(Color.decode("#bbbbbb"))
            .build();

    /**
     * EFFECTS: Constructs a new quote renderer
     */
    public QuoteRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    /**
     * MODIFIES: renderer
     * EFFECTS: Draw this data to the screena as a quote
     */
    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                " ",
                INDENT_STYLE);

        renderer.drawText(
                " " + data.getProperties().getOrDefault("content", "") + "\n",
                new TextStyle.TextStyleBuilder().build());

        renderer.closeSection();
    }

    /**
     * EFFECTS: Gets the amount of columns the cursor needs to be offset in this
     * block, ie for padding or margin
     */
    @Override
    public int getCaretOffset() {
        return 2;
    }
}
