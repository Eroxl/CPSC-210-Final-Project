package ui;

import model.Event;
import model.EventLog;
import renderer.FenceRenderer;
import renderer.QuoteRenderer;
import renderer.RendererFactory;
import renderer.TextRenderer;
import renderer.TitleRenderer;
import renderer.headings.HeadingFiveRenderer;
import renderer.headings.HeadingFourRenderer;
import renderer.headings.HeadingOneRenderer;
import renderer.headings.HeadingThreeRenderer;
import renderer.headings.HeadingTwoRenderer;
import ui.input.GraphicInputHandler;
import ui.input.InputHandler;
import ui.input.TerminalInputHandler;

public class Main {
    static final boolean IS_TERMINAL = true;

    static final Renderer GRAPHICS_RENDERER = IS_TERMINAL ? new TerminalRenderer() : new GraphicRenderer();
    static final InputHandler INPUT_HANDLER = IS_TERMINAL ? new TerminalInputHandler() : new GraphicInputHandler();

    public static void main(String[] args) throws InterruptedException {
        GlobalPageConfig.getInstance()
                .setRenderer(GRAPHICS_RENDERER)
                .setInputHandler(INPUT_HANDLER);

        // Initialize Renderers
        RendererFactory.registerRenderer("text", TextRenderer.class);
        RendererFactory.registerRenderer("h1", HeadingOneRenderer.class);
        RendererFactory.registerRenderer("h2", HeadingTwoRenderer.class);
        RendererFactory.registerRenderer("h3", HeadingThreeRenderer.class);
        RendererFactory.registerRenderer("h4", HeadingFourRenderer.class);
        RendererFactory.registerRenderer("h5", HeadingFiveRenderer.class);

        RendererFactory.registerRenderer("quote", QuoteRenderer.class);
        RendererFactory.registerRenderer("fence", FenceRenderer.class);

        RendererFactory.registerRenderer("title", TitleRenderer.class);

        // Initialize Keybinds
        RendererFactory.registerKeybind("^# ", "h1");
        RendererFactory.registerKeybind("^## ", "h2");
        RendererFactory.registerKeybind("^### ", "h3");
        RendererFactory.registerKeybind("^#### ", "h4");
        RendererFactory.registerKeybind("^##### ", "h5");

        RendererFactory.registerKeybind("^> ", "quote");
        RendererFactory.registerKeybind("^``` ", "fence");

        Page output = new Page();

        output.handleInput();

        for (Event event : EventLog.getInstance()) {
            System.out.println(event);
        }
    }
}
