package ui;

import model.BlockData;
import persistence.annotations.JsonDeserializable;
import persistence.annotations.JsonSerializable;
import renderer.*;

/**
 * Represents a single block on the screen
 */
public class Block {
    BlockData data;
    RendererFactory rendererFactory;

    /**
     * EFFECTS: Construct a new empty text block
     */
    public Block() {
        this(new BlockData());
    }

    /**
     * EFFECTS: Construct a new populated text block
     */
    public Block(BlockData data) {
        this.data = data;
        this.rendererFactory = new RendererFactory();
    }

    /**
     * EFFECTS: Returns the current data
     */
    @JsonSerializable(key = "data")
    public BlockData getData() {
        return data;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the data to the provided data
     */
    @JsonDeserializable(key = "data")
    public void setData(BlockData data) {
        this.data = data;
    }

    /**
     * EFFECTS: Returns the current {@link BlockRenderer} renderer
     */
    public String getRenderer() {
        return this.data.getRendererType();
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the current {@link BlockRenderer} renderer
     */
    public void setRenderer(String renderer) {
        this.data.setRendererType(renderer);
    }

    /**
     * EFFECTS: Render this block to the screen
     */
    public void render() {
        this.rendererFactory.getRenderer(
                this.getData().getRendererType(),
                this.getData())
                .render();
    }
}
