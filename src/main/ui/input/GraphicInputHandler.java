package ui.input;

import java.awt.*;
import java.awt.event.KeyEvent;

public class GraphicInputHandler implements InputHandler {
    private EditingMode mode;
    private String lastCommand = "";
    private boolean hasNewCommand = false;

    public GraphicInputHandler() {
        this.mode = EditingMode.NORMAL;
        Toolkit.getDefaultToolkit().addAWTEventListener(this::handleKeyEvent, AWTEvent.KEY_EVENT_MASK);
    }

    @Override
    public String getInput() {
        System.out.flush();

        if (!hasNewCommand) {
            return "\\none";
        }

        hasNewCommand = false;

        return lastCommand;
    }

    @Override
    public EditingMode getMode() {
        return mode;
    }

    @Override
    public void setMode(EditingMode editingMode) {
        this.mode = editingMode;
    }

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

    private String handleInsertMode(char key) {
        if (key == KeyEvent.VK_ESCAPE) {
            System.out.println("terst");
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

    private String handleCommandMode(char key) {
        if (key == KeyEvent.VK_ENTER) {
            return "\\execute";
        }

        return String.valueOf(key);
    }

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
