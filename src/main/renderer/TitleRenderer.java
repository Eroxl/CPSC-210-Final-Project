package renderer;

import java.awt.Color;

import ui.Renderer;
import ui.TextStyle;
import model.BlockData;

public class TitleRenderer extends BlockRenderer {
    static final Color TEXT_COLOR = Color.decode("#ffffff");
    static final int FONT_SIZE = 32;

    public TitleRenderer(
            BlockData data,
            Renderer renderer) {
        super(data, renderer);
    }

    @Override
    public void render() {
        TextStyle style = new TextStyle.TextStyleBuilder()
                .setColor(TEXT_COLOR)
                .setFontSize(FONT_SIZE)
                .setFontStyle("underlined")
                .build();

        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", ""),
                style);

        renderer.closeSection();
    }
}
