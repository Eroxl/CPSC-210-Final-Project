package ui;

import ui.input.InputHandler;

/**
 * Stores information related to which renderer and input handlers to use
 */
public class GlobalPageConfig {
    private static GlobalPageConfig config = null;

    Renderer renderer;
    InputHandler inputHandler;

    /**
     * EFFECTS: Gets the singleton instance, creating a new one if there isn't one
     */
    public static GlobalPageConfig getInstance() {
        if (config == null) {
            config = new GlobalPageConfig();
        }

        return config;
    }

    /**
     * EFFECTS: Gets the current global renderer
     */
    public Renderer getRenderer() {
        return renderer;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the current global renderer
     */
    public GlobalPageConfig setRenderer(Renderer renderer) {
        this.renderer = renderer;

        return this;
    }

    /**
     * EFFECTS: Gets the current global input handler
     */
    public InputHandler getInputHandler() {
        return inputHandler;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the current global input handler
     */
    public GlobalPageConfig setInputHandler(InputHandler inputHandler) {
        this.inputHandler = inputHandler;

        return this;
    }
}
