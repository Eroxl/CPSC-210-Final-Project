package ui;

import model.BlockData;
import renderer.*;

/**
 * Represents a single block on the screen
 */
class Block {
    BlockData data;
    BlockRenderer renderer;

    /**
     * EFFECTS: Construct a new empty text block
     */
    public Block(Renderer outputRenderer) {
        this(new BlockData(), outputRenderer);
    }

    /**
     * EFFECTS: Construct a new populated text block
     */
    public Block(BlockData data, Renderer outputrenderer) {
        this(data, new TextRenderer(data, outputrenderer));
    }

    /**
     * EFFECTS: Construct a new populated block with a custom {@link BlockRenderer}
     */
    public Block(BlockData data, BlockRenderer renderer) {
        this.data = data;
        this.renderer = renderer;
    }

    /**
     * EFFECTS: Returns the current data
     */
    public BlockData getData() {
        return data;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the data to the provided data
     */
    public void setData(BlockData data) {
        this.data = data;
    }

    /**
     * EFFECTS: Returns the current {@link BlockRenderer} renderer
     */
    public BlockRenderer getRenderer() {
        return renderer;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the current {@link BlockRenderer} renderer
     */
    public void setRenderer(BlockRenderer renderer) {
        this.renderer = renderer;
    }

    /**
     * EFFECTS: Render this block to the screen
     */
    public void render() {
        this.renderer.render();
    }
}
