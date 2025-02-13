package renderer;

import java.awt.Color;

import ui.Renderer;
import ui.TextStyle;
import model.BlockData;

public class HeadingRenderer extends BlockRenderer {
    protected Color textColor;
    protected int fontSize;

    public HeadingRenderer(
            BlockData data,
            Renderer renderer,
            Color textColor,
            int fontSize) {
        super(data, renderer);

        this.textColor = textColor;
        this.fontSize = fontSize;
    }

    @Override
    public void render() {
        TextStyle style = new TextStyle.TextStyleBuilder()
                .setColor(textColor)
                .setFontSize(fontSize)
                .setFontStyle("bold")
                .build();

        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", ""),
                style);

        renderer.closeSection();
    }
}
