package renderer;

import model.BlockData;
import model.Selection;
import ui.GlobalPageConfig;
import ui.Renderer;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Factory for different renderer types
 */
public class RendererFactory {
    private static final Map<Pattern, String> keybindsMap = new HashMap<>();
    private static final Map<String, Class<? extends BlockRenderer>> rendererTypeMap = new HashMap<>();

    /**
     * MODIFIES: this
     * EFFECTS: Adds a renderer to the static keybind renderer map
     * REQUIRES: `registerRenderer` must have already been called with `type` and a
     * rendererClass.
     */
    public static void registerKeybind(String regex, String type) {
        keybindsMap.put(Pattern.compile(regex), type);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Adds a renderer to the static renderer type map
     * REQUIRES: `GlobalPageConfig` to have a renderer
     */
    public static void registerRenderer(String type, Class<? extends BlockRenderer> rendererClass) {
        rendererTypeMap.put(type, rendererClass);
    }

    public BlockRenderer getRenderer(
            String type,
            BlockData data) {
        Class<? extends BlockRenderer> rendererClass = rendererTypeMap.getOrDefault(type, TextRenderer.class);

        try {
            return rendererClass
                    .getConstructor(BlockData.class, Renderer.class)
                    .newInstance(data, GlobalPageConfig.getInstance().getRenderer());
        } catch (InstantiationException | NoSuchMethodException | IllegalAccessException
                | InvocationTargetException e) {
            throw new RuntimeException("Registered renderer does not conform to renderer spec");
        }
    }

    /**
     * MODIFIES: selection, data
     * EFFECTS: Checks for renderers based on their regex pattern and instantiates
     * a new one, updates the caret position, and removes the keybind from the
     * content, also produces an instance of the renderer found.
     */
    public String updateRenderer(BlockData data, Selection selection) {
        String content = data.getContent();

        for (Map.Entry<Pattern, String> entry : keybindsMap.entrySet()) {
            Matcher matcher = entry.getKey().matcher(content);

            if (!matcher.find()) {
                continue;
            }

            String updatedContent = data.getContent().substring(matcher.end());
            data.setContent(updatedContent);

            selection.setColumn(selection.getColumn() - matcher.end() + matcher.start());

            return entry.getValue();
        }

        return "text";
    }
}
