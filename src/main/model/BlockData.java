package model;

import java.util.HashMap;
import java.util.UUID;

/**
 * Represents a single "block" of text on a `Page`
 */
public class BlockData {
    String id;
    HashMap<String, String> properties;

    public BlockData() {
        this(new HashMap<String, String>());
    }

    public BlockData(HashMap<String, String> properties) {
        this.properties = properties;

        id = UUID
                .randomUUID()
                .toString();
    }

    public String getId() {
        return id;
    }

    public void removeCharacters(int index, int count) {
        int startIndex = Math.max(0, index - count);
        int endIndex = Math.min(getContent().length(), index);

        String before = getContent().substring(0, startIndex);
        String after = getContent().substring(endIndex);

        setContent(before + after);
    }

    public void insertCharacters(int index, String stringToInsert) {
        String before = getContent().substring(0, index);
        String after = getContent().substring(index);

        String updatedContent = before + stringToInsert + after;

        setContent(updatedContent);
    }

    public String getContent() {
        return properties.getOrDefault("content", "");
    }

    public void setContent(String content) {
        properties.put("content", content);
    }

    public HashMap<String, String> getProperties() {
        return properties;
    }

    public void setProperties(HashMap<String, String> properties) {
        this.properties = properties;
    }
}
