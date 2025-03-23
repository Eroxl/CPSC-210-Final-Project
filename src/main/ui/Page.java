package ui;

import java.util.ArrayList;

import model.BlockData;
import model.Selection;
import persistence.annotations.JsonDeserializable;
import persistence.annotations.JsonSerializable;
import renderer.RendererFactory;
import ui.input.EditingMode;
import ui.input.InputHandler;
import ui.commands.CommandRunner;

/**
 * A page being edited by the user
 */
public class Page {
    Selection selection;
    ArrayList<Block> blocks;
    CommandRunner commandRunner;
    RendererFactory rendererFactory;

    /**
     * EFFECTS: Construct a new empty page and render it to the screen
     * REQUIRES: `GlobalPageConfig` to have a renderer
     */
    public Page() {
        blocks = new ArrayList<Block>();
        selection = new Selection(0, 0);
        commandRunner = new CommandRunner(this);

        BlockData titleData = new BlockData();
        titleData.setRendererType("title");
        titleData.setContent("Untitled Page");

        Block titleBlock = new Block(titleData);

        blocks.add(titleBlock);

        selection.setColumn(titleData.getContent().length());

        this.rendererFactory = new RendererFactory();

        this.render();
    }

    @JsonSerializable(key = "blocks")
    public ArrayList<Block> getBlocks() {
        return blocks;
    }

    @JsonDeserializable(key = "blocks")
    public void setBlocks(ArrayList<Block> blocks) {
        this.blocks = blocks;
    }

    @JsonSerializable(key = "selection")
    public Selection getSelection() {
        return selection;
    }

    @JsonDeserializable(key = "selection")
    public void setSelection(Selection selection) {
        this.selection = selection;
    }

    /**
     * EFFECTS: Get the currently selected block
     * REQUIRES: The current selection to be within a blocks text
     */
    private Block getCurrentBlock() {
        return blocks.get(selection.getRow());
    }

    /**
     * MODIFIES: `selection`
     * EFFECTS: Move the caret up one line
     */
    public void moveUp() {
        int newRow = Math.max(0, selection.getRow() - 1);

        selection.setRow(newRow);
        selection.setColumn(0);
    }

    /**
     * MODIFIES: selection
     * EFFECTS: Move the caret down one line
     */
    public void moveDown() {
        int maxRow = blocks.size() - 1;

        int newRow = Math.min(maxRow, selection.getRow() + 1);
        selection.setRow(newRow);

        selection.setColumn(0);
    }

    /**
     * MODIFIES: selection
     * EFFECTS: Move the caret left one character
     */
    public void moveLeft() {
        int newCol = Math.max(0, selection.getColumn() - 1);
        selection.setColumn(newCol);
    }

    /**
     * MODIFIES: selection
     * EFFECTS: Move the caret right one character
     */
    public void moveRight() {
        int maxCol = getCurrentBlock().getData().getContent().length();

        int newCol = Math.min(maxCol, selection.getColumn() + 1);
        selection.setColumn(newCol);
    }

    /**
     * MODIFIES: currentBlock, selection
     * EFFECTS: Deletes a single character behind the caret
     * REQUIRES: The selection to be within a blocks content, and `GlobalPageConfig`
     * to have an inputHandler
     */
    public void deleteCharacter() {
        InputHandler inputHandler = GlobalPageConfig.getInstance().getInputHandler();

        if (inputHandler.getMode() == EditingMode.COMMAND) {
            commandRunner.deleteCharacter();

            return;
        }

        Block currentBlock = getCurrentBlock();

        if (selection.getColumn() == 0 && selection.getRow() != 0) {
            if (currentBlock.getRenderer().equals("text")) {
                blocks.remove(selection.getRow());
                moveUp();
            } else {
                currentBlock.setRenderer("text");
            }
        }

        currentBlock.getData().removeCharacters(selection.getColumn(), 1);

        moveLeft();
    }

    /**
     * MODIFIES: currentBlock, selection
     * EFFECTS: Handles a single editor command
     * REQUIRES: The selection to be within a blocks content
     */
    public void handleCommand(String cmd) {
        switch (cmd) {
            case "left" -> moveLeft();
            case "right" -> moveRight();
            case "up" -> moveUp();
            case "down" -> moveDown();
            case "delete" -> deleteCharacter();
            case "clear" -> commandRunner.clearInput();
            case "execute" -> {
                if (!commandRunner.execute()) {
                    return;
                }

                GlobalPageConfig
                        .getInstance()
                        .getInputHandler()
                        .setMode(EditingMode.NORMAL);
            }
        }
    }

    /**
     * MODIFIES: this, currentBlock
     * EFFECTS: Handle a single character being typed into a block
     */
    public void handleTyping(String input) {
        Block selectedBlock = blocks.get(selection.getRow());
        selectedBlock.getData().insertCharacters(selection.getColumn(), input);

        selection.setColumn(selection.getColumn() + input.length());

        String newRenderer = rendererFactory.updateRenderer(selectedBlock.getData(), selection);

        if (!(newRenderer.equals("text"))) {
            selectedBlock.setRenderer(newRenderer);
        }
    }

    /**
     * MODIFIES: this, selection
     * EFFECTS: Creates a new block below the current one and selects it
     */
    public void createNewBlock() {
        blocks.add(
                selection.getRow() + 1,
                new Block());

        moveDown();
    }

    /**
     * MODIFIES: this, currentBlock, selection
     * EFFECTS: Handle a single keypress
     */
    public void handleInput() {
        while (true) {
            String inputKey = GlobalPageConfig.getInstance().getInputHandler().getInput();

            if (inputKey == "\\none") {
                continue;
            }

            if (inputKey == "\\exit") {
                break;
            }

            if (inputKey == "\n") {
                createNewBlock();
            } else if (inputKey.startsWith("\\")) {
                for (String cmd : inputKey.split("\\\\")) {
                    handleCommand(cmd);
                }
            } else if (inputKey.length() != 0) {
                if (GlobalPageConfig.getInstance().getInputHandler().getMode() == EditingMode.COMMAND) {
                    commandRunner.addInput(inputKey);
                } else {
                    handleTyping(inputKey);
                }
            }

            this.render();
        }
    }

    /**
     * EFFECTS: Draws the page onto the screen
     */
    public void render() {
        InputHandler inputHandler = GlobalPageConfig.getInstance().getInputHandler();
        Renderer renderer = GlobalPageConfig.getInstance().getRenderer();

        for (Block block : blocks) {
            block.render();
        }

        if (inputHandler.getMode() == EditingMode.COMMAND) {
            commandRunner.render();
        } else {
            Block currentBlock = getCurrentBlock();
            int caretOffset = rendererFactory.getRenderer(
                    currentBlock.getRenderer(),
                    currentBlock.getData())
                    .getCaretOffset();

            renderer.drawCaret(
                    selection,
                    inputHandler.getMode() == EditingMode.NORMAL,
                    caretOffset);
        }

        renderer.flush();
    }
}
