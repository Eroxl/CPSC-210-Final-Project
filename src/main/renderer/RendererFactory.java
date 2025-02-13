package renderer;

import model.BlockData;
import model.Selection;
import ui.Renderer;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RendererFactory {
    private static final Map<Pattern, Class<? extends BlockRenderer>> rendererMap = new HashMap<>();
    private Renderer outputRenderer;

    public RendererFactory(Renderer outputRenderer) {
        this.outputRenderer = outputRenderer;
    }

    public static void registerRenderer(String regex, Class<? extends BlockRenderer> rendererClass) {
        rendererMap.put(Pattern.compile(regex), rendererClass);
    }

    public BlockRenderer updateRenderer(BlockData data, Selection selection) {
        String content = data.getContent();

        for (Map.Entry<Pattern, Class<? extends BlockRenderer>> entry : rendererMap.entrySet()) {
            Matcher matcher = entry.getKey().matcher(content);

            if (!matcher.find()) {
                continue;
            }

            try {
                String updatedContent = data.getContent().substring(matcher.end());
                data.setContent(updatedContent);

                selection.setColumn(selection.getColumn() - matcher.end() + matcher.start());

                return entry.getValue().getConstructor(BlockData.class, Renderer.class)
                        .newInstance(data, outputRenderer);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create renderer", e);
            }
        }

        return new TextRenderer(data, outputRenderer);
    }
}
