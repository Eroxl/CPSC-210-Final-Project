package ui.input;

/**
 * Handles user input and vim bindings and reports back in a standard way.
 */
public interface InputHandler {
    String getInput();

    EditingMode getMode();

    void setMode(EditingMode editingMode);
}
