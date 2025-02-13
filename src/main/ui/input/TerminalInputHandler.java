package ui.input;

import java.io.IOException;

public class TerminalInputHandler implements InputHandler {
    private EditingMode mode;

    public EditingMode getMode() {
        return mode;
    }

    public void setMode(EditingMode mode) {
        this.mode = mode;
    }

    public TerminalInputHandler() {
        mode = EditingMode.NORMAL;

        try {
            enableRawMode();
        } catch (IOException e) {
            System.out.println("ERROR: Failed to initialize raw mode.");
        }
    }

    private static void enableRawMode() throws IOException {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        if (isWindows) {
            new ProcessBuilder("cmd", "/c", "echo off").inheritIO().start();
            return;
        }

        new ProcessBuilder("sh", "-c", "stty raw -echo </dev/tty").inheritIO().start();
    }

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

    private String handleInsertMode(char key) {
        // ESC
        if (key == 27) {
            mode = EditingMode.NORMAL;

            return "";
        }

        // Delete
        if (key == 127) {
            return "\\delete";
        }

        if (key == '\n' || key == '\r') {
            return "\n";
        }

        return String.valueOf(key);
    }

    private String handleNormalMode(char key) {
        switch (key) {
            case 3:
                return "\\exit";
            case 'h':
                return "\\left";
            case 'j':
                return "\\down";
            case 'k':
                return "\\up";
            case 'l':
                return "\\right";
            case 'o': {
                mode = EditingMode.INSERT;

                return "\n";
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

    private String handleKeyPress(char key) {
        if (key == 3) {
            return "\\exit";
        }

        return switch (mode) {
            case INSERT -> handleInsertMode(key);
            case NORMAL -> handleNormalMode(key);
            default -> "";
        };
    }
}
