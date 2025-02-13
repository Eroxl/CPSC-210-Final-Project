package renderer;

import model.BlockData;
import ui.Renderer;

/**
 * An abstract renderer for all blocks
 */
public abstract class BlockRenderer {
    BlockData data;
    Renderer renderer;

    /**
     * EFFECTS: Constructs a new BlockRenderer
     */
    public BlockRenderer(BlockData data, Renderer renderer) {
        this.data = data;
        this.renderer = renderer;
    }

    /**
     * EFFECTS: Gets the current ui renderer
     */
    public Renderer getRenderer() {
        return renderer;
    }

    /**
     * EFFECTS: Gets the amount of columns the cursor needs to be offset in this
     * block, ie for padding or margin
     */
    public int getCaretOffset() {
        return 0;
    }

    public abstract void render();
}
