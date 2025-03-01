package ui;

import ui.input.InputHandler;

public class GlobalPageConfig {
    private static GlobalPageConfig config = null;

    Renderer renderer;
    InputHandler inputHandler;

    public static GlobalPageConfig getInstance() {
        if (config == null) {
            config = new GlobalPageConfig();
        }

        return config;
    }

    public Renderer getRenderer() {
        return renderer;
    }

    public GlobalPageConfig setRenderer(Renderer renderer) {
        this.renderer = renderer;

        return this;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    public GlobalPageConfig setInputHandler(InputHandler inputHandler) {
        this.inputHandler = inputHandler;

        return this;
    }
}
