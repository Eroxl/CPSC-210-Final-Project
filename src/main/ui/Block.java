package ui;

import model.BlockData;
import renderer.*;

class Block {
    BlockData data;
    BlockRenderer renderer;

    public Block(Renderer outputRenderer) {
        this(new BlockData(), outputRenderer);
    }

    public Block(BlockData data, Renderer outputrenderer) {
        this(data, new TextRenderer(data, outputrenderer));
    }

    public Block(BlockData data, BlockRenderer renderer) {
        this.data = data;
        this.renderer = renderer;
    }

    public BlockData getData() {
        return data;
    }

    public void setData(BlockData data) {
        this.data = data;
    }

    public BlockRenderer getRenderer() {
        return renderer;
    }

    public void setRenderer(BlockRenderer renderer) {
        this.renderer = renderer;
    }

    public void render() {
        this.renderer.render();
    }
}
