package ui;

import java.util.ArrayList;

import model.BlockData;
import model.Selection;
import renderer.BlockRenderer;
import renderer.RendererFactory;
import renderer.TextRenderer;
import renderer.TitleRenderer;
import ui.input.EditingMode;
import ui.input.InputHandler;

public class Page {
    Selection selection;
    ArrayList<Block> blocks;
    InputHandler inputHandler;
    RendererFactory rendererFactory;

    Renderer renderer;

    public Page(Renderer renderer, InputHandler inputHandler) {
        blocks = new ArrayList<Block>();
        selection = new Selection(0, 0);

        BlockData titleData = new BlockData();
        titleData.setContent("Untitled Page");

        BlockRenderer titleRenderer = new TitleRenderer(titleData, renderer);
        Block titleBlock = new Block(titleData, titleRenderer);

        blocks.add(titleBlock);

        selection.setColumn(titleData.getContent().length());

        this.renderer = renderer;
        this.rendererFactory = new RendererFactory(renderer);
        this.inputHandler = inputHandler;

        this.render();
    }

    private Block getCurrentBlock() {
        return blocks.get(selection.getRow());
    }

    public void moveUp() {
        int newRow = Math.max(0, selection.getRow() - 1);

        selection.setRow(newRow);
        selection.setColumn(0);
    }

    public void moveDown() {
        int maxRow = blocks.size() - 1;

        int newRow = Math.min(maxRow, selection.getRow() + 1);
        selection.setRow(newRow);

        selection.setColumn(0);
    }

    public void moveLeft() {
        int newCol = Math.max(0, selection.getColumn() - 1);
        selection.setColumn(newCol);
    }

    public void moveRight() {
        int maxCol = getCurrentBlock().getData().getContent().length();

        int newCol = Math.min(maxCol, selection.getColumn() + 1);
        selection.setColumn(newCol);
    }

    public void deleteCharacter() {
        Block currentBlock = getCurrentBlock();

        if (selection.getColumn() == 0 && selection.getRow() != 0) {
            if (currentBlock.renderer instanceof TextRenderer) {
                blocks.remove(selection.getRow());
                moveUp();
            } else {
                currentBlock.renderer = new TextRenderer(currentBlock.data, renderer);
            }
        }

        currentBlock.getData().removeCharacters(selection.getColumn(), 1);

        moveLeft();
    }

    public void handleCommand(String cmd) {
        switch (cmd) {
            case "left" -> moveLeft();
            case "right" -> moveRight();
            case "up" -> moveUp();
            case "down" -> moveDown();
            case "delete" -> deleteCharacter();
        }
    }

    public void handleTyping(String input) {
        Block selectedBlock = blocks.get(selection.getRow());
        selectedBlock.getData().insertCharacters(selection.getColumn(), input);

        selection.setColumn(selection.getColumn() + input.length());

        BlockRenderer newRenderer = rendererFactory.updateRenderer(selectedBlock.getData(), selection);

        if (!(newRenderer instanceof TextRenderer)) {
            selectedBlock.renderer = newRenderer;
        }
    }

    public void handleInput() {
        while (true) {
            String inputKey = this.inputHandler.getInput();

            if (inputKey == "\\exit") {
                break;
            }

            if (inputKey == "\n") {
                blocks.add(
                        selection.getRow() + 1,
                        new Block(renderer));

                moveDown();
            } else if (inputKey.startsWith("\\")) {
                for (String cmd : inputKey.split("\\\\")) {
                    handleCommand(cmd);
                }
            } else if (inputKey.length() != 0) {
                handleTyping(inputKey);
            }

            this.render();
        }
    }

    public void render() {
        for (Block block : blocks) {
            block.render();
        }

        renderer.drawCaret(
                selection,
                inputHandler.getMode() == EditingMode.NORMAL,
                getCurrentBlock().getRenderer().getCaretOffset());

        renderer.flush();
    }
}
