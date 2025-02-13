package ui;

import renderer.FenceRenderer;
import renderer.QuoteRenderer;
import renderer.RendererFactory;
import renderer.headings.HeadingFiveRenderer;
import renderer.headings.HeadingFourRenderer;
import renderer.headings.HeadingOneRenderer;
import renderer.headings.HeadingThreeRenderer;
import renderer.headings.HeadingTwoRenderer;
import ui.input.InputHandler;
import ui.input.TerminalInputHandler;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Renderer tuiRenderer = new TerminalRenderer();
        InputHandler inputHandler = new TerminalInputHandler();

        // Initialize Keybinds
        RendererFactory.registerRenderer("^# ", HeadingOneRenderer.class);
        RendererFactory.registerRenderer("^## ", HeadingTwoRenderer.class);
        RendererFactory.registerRenderer("^### ", HeadingThreeRenderer.class);
        RendererFactory.registerRenderer("^#### ", HeadingFourRenderer.class);
        RendererFactory.registerRenderer("^##### ", HeadingFiveRenderer.class);

        RendererFactory.registerRenderer("^> ", QuoteRenderer.class);
        RendererFactory.registerRenderer("^``` ", FenceRenderer.class);

        Page page = new Page(tuiRenderer, inputHandler);

        page.handleInput();
    }
}
