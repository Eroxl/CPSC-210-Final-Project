package renderer;

import model.BlockData;
import ui.Renderer;
import ui.TextStyle;
import java.awt.Color;

public class QuoteRenderer extends BlockRenderer {
    static final TextStyle INDENT_STYLE = new TextStyle.TextStyleBuilder()
            .setBackgroundColor(Color.decode("#bbbbbb"))
            .build();

    public QuoteRenderer(BlockData data, Renderer renderer) {
        super(data, renderer);
    }

    @Override
    public void render() {
        renderer.openSection();

        renderer.drawText(
                " ",
                INDENT_STYLE);

        renderer.drawText(
                " " + data.getProperties().getOrDefault("content", ""),
                new TextStyle.TextStyleBuilder().build());

        renderer.closeSection();
    }

    @Override
    public int getCaretOffset() {
        return 2;
    }
}
