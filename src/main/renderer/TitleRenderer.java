package renderer;

import java.awt.Color;

import ui.Renderer;
import ui.TextStyle;
import model.BlockData;

/**
 * Renderer for the title of a page
 */
public class TitleRenderer extends BlockRenderer {
    static final Color TEXT_COLOR = Color.decode("#ffffff");
    static final int FONT_SIZE = 32;

    /**
     * EFFECTS: Construct a new title renderer
     */
    public TitleRenderer(
            BlockData data,
            Renderer renderer) {
        super(data, renderer);
    }

    /**
     * MODIFIES: renderer
     * EFFECTS: Draw this data to the screen as a pages title
     */
    @Override
    public void render() {
        TextStyle style = new TextStyle.TextStyleBuilder()
                .setColor(TEXT_COLOR)
                .setFontSize(FONT_SIZE)
                .setFontStyle("underlined")
                .build();

        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", "") + "\n",
                style);

        renderer.closeSection();
    }
}
