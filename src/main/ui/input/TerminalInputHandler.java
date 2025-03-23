package ui.input;

import java.io.IOException;

public class TerminalInputHandler implements InputHandler {
    private static final int DELETE_KEY = 127;
    private static final int ESC_KEY = 27;
    private static final int CTRL_C_KEY = 3;

    private EditingMode mode;

    /**
     * EFFECTS: Gets the mode of the editor
     */
    public EditingMode getMode() {
        return mode;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the mode of the editor to the provided mode
     */
    public void setMode(EditingMode mode) {
        this.mode = mode;
    }

    /**
     * EFFECTS: Constructs a new terminal input handler and switches the terminal to
     * raw mode
     */
    public TerminalInputHandler() {
        mode = EditingMode.NORMAL;

        try {
            enableRawMode();
        } catch (IOException e) {
            System.out.println("ERROR: Failed to initialize raw mode.");
        }
    }

    /**
     * EFFECTS: Switches the terminal to "raw" mode, see
     * https://www.gnu.org/software/mit-scheme/documentation/stable/mit-scheme-ref/Terminal-Mode.html
     */
    private static void enableRawMode() throws IOException {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        if (isWindows) {
            new ProcessBuilder("cmd", "/c", "echo off").inheritIO().start();
            return;
        }

        new ProcessBuilder("sh", "-c", "stty raw -echo </dev/tty").inheritIO().start();
    }

    /**
     * MODIFIES: this
     * EFFECTS: Gets a "piece" of input from the user and potential changes
     * the editor mode
     */
    @Override
    public String getInput() {
        try {
            int key = System.in.read();
            return handleKeyPress((char) key);
        } catch (IOException e) {
            System.out.println("ERROR: Failed to get raw input.");
            return "";
        }
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single command mode key, potentially
     * switching back to normal mode.
     */
    private String handleCommandMode(char key) {
        if (key == ESC_KEY) {
            mode = EditingMode.NORMAL;

            return "\\clear";
        }

        if (key == '\n' || key == '\r') {
            return "\\execute";
        }

        if (key == DELETE_KEY) {
            return "\\delete";
        }

        return String.valueOf(key);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single insert mode key, potentially
     * switching back to normal mode.
     */
    private String handleInsertMode(char key) {
        if (key == ESC_KEY) {
            mode = EditingMode.NORMAL;

            return "";
        }

        if (key == DELETE_KEY) {
            return "\\delete";
        }

        if (key == '\n' || key == '\r') {
            return "\n";
        }

        return String.valueOf(key);
    }

    /**
     * EFFECTS: Handles all navigation keys in normal mode
     */
    private String handleNavigation(char key) {
        switch (key) {
            case 'h':
                return "\\left";
            case 'j':
                return "\\down";
            case 'k':
                return "\\up";
            case 'l':
                return "\\right";
            default:
                return "";
        }
    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles processing of a single normal mode key, potentially
     * switching to insert mode.
     */
    private String handleNormalMode(char key) {
        switch (key) {
            case 'h':
            case 'j':
            case 'k':
            case 'l': {
                return handleNavigation(key);
            }
            case 'o': {
                mode = EditingMode.INSERT;

                return "\n";
            }
            case ':': {
                mode = EditingMode.COMMAND;

                return "";
            }
            case 'i': {
                mode = EditingMode.INSERT;

                return "";
            }
            default: {
                return "";
            }
        }

    }

    /**
     * MODIFIES: this
     * EFFECTS: Handles a single input key and potentially switches the mode
     */
    private String handleKeyPress(char key) {
        if (key == CTRL_C_KEY) {
            return "\\exit";
        }

        return switch (mode) {
            case INSERT -> handleInsertMode(key);
            case NORMAL -> handleNormalMode(key);
            case COMMAND -> handleCommandMode(key);
            default -> "";
        };
    }
}
