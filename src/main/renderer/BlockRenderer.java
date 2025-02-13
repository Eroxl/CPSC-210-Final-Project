package renderer;

import model.BlockData;
import ui.Renderer;

public abstract class BlockRenderer {
    BlockData data;
    Renderer renderer;

    public BlockRenderer(BlockData data, Renderer renderer) {
        this.data = data;
        this.renderer = renderer;
    }

    public Renderer getRenderer() {
        return renderer;
    }

    public int getCaretOffset() {
        return 0;
    }

    public abstract void render();
}
