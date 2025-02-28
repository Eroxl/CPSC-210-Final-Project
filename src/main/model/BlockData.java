package model;

import java.util.HashMap;
import java.util.UUID;

/**
 * Represents a single "block" of text on a `Page`
 */
public class BlockData {
    String id;
    HashMap<String, String> properties;

    /**
     * EFFECTS: Construct a BlockData with no properties
     */
    public BlockData() {
        this(new HashMap<String, String>());
    }

    /**
     * EFFECTS: Construct a BlockData with initial properties
     */
    public BlockData(HashMap<String, String> properties) {
        this.properties = properties;

        id = UUID
                .randomUUID()
                .toString();
    }

    /**
     * EFFECTS: Get the blocks id
     */
    public String getId() {
        return id;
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
        properties.put("content", content);
    }

    /**
     * EFFECTS: Gets the blocks properties
     */
    public HashMap<String, String> getProperties() {
        return properties;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the blocks properties
     */
    public void setProperties(HashMap<String, String> properties) {
        this.properties = properties;
    }

    
}
