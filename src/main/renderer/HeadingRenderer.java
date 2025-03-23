package renderer;

import java.awt.Color;

import ui.Renderer;
import ui.TextStyle;
import model.BlockData;

/**
 * Renderer for a heading
 *
 * TODO: This could probably just become a generic styled text renderer instead
 * of just headings
 */
public class HeadingRenderer extends BlockRenderer {
    protected Color textColor;
    protected int fontSize;

    /**
     * EFFECTS: Constructs a new heading renderer
     */
    public HeadingRenderer(
            BlockData data,
            Renderer renderer,
            Color textColor,
            int fontSize) {
        super(data, renderer);

        this.textColor = textColor;
        this.fontSize = fontSize;
    }

    /**
     * MODIFIES: renderer
     * EFFECTS: Draw this data to the screen as a heading
     */
    @Override
    public void render() {
        TextStyle style = new TextStyle.TextStyleBuilder()
                .setColor(textColor)
                .setFontSize(fontSize)
                .setFontStyle("bold")
                .build();

        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", "") + "\n",
                style);

        renderer.closeSection();
    }
}
