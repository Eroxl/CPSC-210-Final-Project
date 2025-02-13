package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;

public class TextRenderer extends BlockRenderer {
    public TextRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                data.getProperties().getOrDefault("content", ""),
                new TextStyle.TextStyleBuilder().build());

        renderer.closeSection();
    }
}
