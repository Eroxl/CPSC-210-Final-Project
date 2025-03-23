package ui.input;

import java.awt.*;
import java.awt.event.KeyEvent;

// TODO: Move most of this logic into the InputHandler class because it's mostly redundant
public class GraphicInputHandler implements InputHandler {
    private EditingMode mode;
    private String lastCommand = "";
    private boolean hasNewCommand = false;

    public GraphicInputHandler() {
        this.mode = EditingMode.NORMAL;
        Toolkit.getDefaultToolkit().addAWTEventListener(this::handleKeyEvent, AWTEvent.KEY_EVENT_MASK);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Gets a "piece" of input from the user and potential changes
     * the editor mode
     */
    @Override
    public String getInput() {
        System.out.flush();

        if (!hasNewCommand) {
            return "\\none";
        }

        hasNewCommand = false;

        return lastCommand;
    }

    /**
     * EFFECTS: Gets the mode of the editor
     */
    @Override
    public EditingMode getMode() {
        return mode;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the mode of the editor to the provided mode
     */
    @Override
    public void setMode(EditingMode editingMode) {
        this.mode = editingMode;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles a single input key and potentially switches the mode
     */
    private void handleKeyEvent(AWTEvent event) {
        if (!(event instanceof KeyEvent keyEvent)
                || keyEvent.getID() != KeyEvent.KEY_PRESSED
                || hasNewCommand) {
            return;
        }

        char key = keyEvent.getKeyChar();
        String command = handleKeyPress(key);

        if (command == "\\none") {
            return;
        }

        lastCommand = command;
        hasNewCommand = true;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles a single input key and potentially switches the mode
     */
    private String handleKeyPress(char key) {
        if ((int) key == KeyEvent.VK_ESCAPE) {
            mode = EditingMode.NORMAL;
            return "";
        }

        return switch (mode) {
            case INSERT -> handleInsertMode(key);
            case NORMAL -> handleNormalMode(key);
            case COMMAND -> handleCommandMode(key);
            default -> "\\none";
        };
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single insert mode key, potentially
     * switching back to normal mode.
     */
    private String handleInsertMode(char key) {
        if (key == KeyEvent.VK_ESCAPE) {
            mode = EditingMode.NORMAL;

            return "";
        }

        if (key == KeyEvent.VK_BACK_SPACE) {
            return "\\delete";
        }

        if (key == KeyEvent.VK_ENTER) {
            return "\n";
        }

        if (key < 32 || key > 126) {
            return "\\none";
        }

        return String.valueOf(key);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single command mode key, potentially
     * switching back to normal mode.
     */
    private String handleCommandMode(char key) {
        if (key == KeyEvent.VK_ENTER) {
            return "\\execute";
        }

        return handleInsertMode(key);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single normal mode key, potentially
     * switching to insert mode.
     */
    private String handleNormalMode(char key) {
        switch (key) {
            case 'h':
                return "\\left";
            case 'j':
                return "\\down";
            case 'k':
                return "\\up";
            case 'l':
                return "\\right";
            case 'i':
                mode = EditingMode.INSERT;
                return "";
            case 'o': {
                mode = EditingMode.INSERT;

                return "\n";
            }

            case ':':
                mode = EditingMode.COMMAND;
                return "";
            default:
                return "\\none";
        }
    }
}
