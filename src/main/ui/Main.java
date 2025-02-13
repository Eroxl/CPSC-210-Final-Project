package ui;

import ui.input.InputHandler;
import ui.input.TerminalInputHandler;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Renderer tuiRenderer = new TerminalRenderer();
        InputHandler inputHandler = new TerminalInputHandler();

        Page page = new Page(tuiRenderer, inputHandler);

        page.handleInput();
    }
}
