package model;

import java.util.HashMap;
import persistence.annotations.JsonDeserializable;
import persistence.annotations.JsonSerializable;

/**
 * Represents a single "block" of text on a `Page`
 */
public class BlockData {
    HashMap<String, String> properties;
    String rendererType;

    /**
     * EFFECTS: Construct a BlockData with no properties
     */
    public BlockData() {
        this(new HashMap<>());
    }

    /**
     * EFFECTS: Construct a BlockData with initial properties
     */
    public BlockData(HashMap<String, String> properties) {
        this(properties, "text");
    }

    /**
     * EFFECTS: Construct a BlockData with initial properties and an initial
     * renderer
     */
    public BlockData(HashMap<String, String> properties, String initialRendererType) {
        this.properties = properties;
        this.rendererType = initialRendererType;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Removes an amount of characters from before a given index from the
     * blocks content
     */
    public void removeCharacters(int index, int count) {
        int startIndex = Math.max(0, index - count);
        int endIndex = Math.min(getContent().length(), index);

        String before = getContent().substring(0, startIndex);
        String after = getContent().substring(endIndex);

        setContent(before + after);
    }

    /**
     * MODIFIES: this
     * EFFECTS: Adds a string after a given index to the blocks content
     */
    public void insertCharacters(int index, String stringToInsert) {
        String before = getContent().substring(0, index);
        String after = getContent().substring(index);

        String updatedContent = before + stringToInsert + after;

        setContent(updatedContent);
    }

    /**
     * EFFECTS: Gets the block's content
     */
    public String getContent() {
        return properties.getOrDefault("content", "");
    }

    /**
     * MODIFIES: properties
     * EFFECTS: Changes the blocks content
     */
    public void setContent(String content) {
        EventLog.getInstance().logEvent(new Event("Changed block content to " + content));

        properties.put("content", content);
    }

    /**
     * EFFECTS: Gets the blocks properties
     */
    @JsonSerializable(key = "properties")
    public HashMap<String, String> getProperties() {
        return properties;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the blocks properties
     */
    @JsonDeserializable(key = "properties")
    public void setProperties(HashMap<String, String> properties) {
        EventLog.getInstance().logEvent(new Event("Changed block properties"));

        this.properties = properties;
    }

    /**
     * EFFECTS: Gets the blocks current renderer type
     */
    @JsonSerializable(key = "renderer")
    public String getRendererType() {
        return rendererType;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the blocks renderer
     */
    @JsonDeserializable(key = "renderer")
    public void setRendererType(String rendererType) {
        EventLog.getInstance().logEvent(new Event("Changed block renderer to " + rendererType));

        this.rendererType = rendererType;
    }
}
