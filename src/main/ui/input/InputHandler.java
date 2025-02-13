package ui.input;

public interface InputHandler {
    String getInput();

    EditingMode getMode();

    void setMode(EditingMode editingMode);
}
