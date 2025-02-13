package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;
import java.awt.Color;

public class FenceRenderer extends BlockRenderer {
    static final Color TEXT_COLOR = Color.decode("#000000");
    static final Color BACKGROUND_COLOR = Color.decode("#bbbbbb");

    static final TextStyle CONTENT_STYLE = new TextStyle.TextStyleBuilder()
            .setColor(TEXT_COLOR)
            .setBackgroundColor(BACKGROUND_COLOR)
            .build();

    public FenceRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                "   " + data.getProperties().getOrDefault("content", "") + "   ",
                CONTENT_STYLE);

        renderer.closeSection();
    }

    @Override
    public int getCaretOffset() {
        return 4;
    }
}
