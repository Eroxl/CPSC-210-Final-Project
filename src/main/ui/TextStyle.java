package ui;

import java.awt.Color;

/**
 * Represents the styling of a group of text
 */
public class TextStyle {
    public static final int DEFAULT_FONT_SIZE = 16;
    public static final String DEFAULT_FONT_STYLE = "normal";
    public static final Color DEFAULT_COLOR = Color.decode("#ffffff");
    public static final Color DEFAULT_BACKGROUND_COLOR = new Color(0, 0, 0, 0);

    /**
     * A builder pattern for the `TextStyle` class to allow for easier creation
     */
    public static class TextStyleBuilder {
        int fontSize;
        String fontStyle;
        Color color;
        Color backgroundColor;

        /**
         * EFFECTS: Create a new empty builder
         */
        public TextStyleBuilder() {
            this.fontSize = DEFAULT_FONT_SIZE;
            this.fontStyle = DEFAULT_FONT_STYLE;
            this.color = DEFAULT_COLOR;
            this.backgroundColor = DEFAULT_BACKGROUND_COLOR;
        }

        /**
         * MODIFIES: this
         * EFFECTS: Set the fonts size of the text style
         */
        public TextStyleBuilder setFontSize(int fontSize) {
            this.fontSize = fontSize;

            return this;
        }

        /**
         * MODIFIES: this
         * EFFECTS: Set the font style of the text style
         */
        public TextStyleBuilder setFontStyle(String fontStyle) {
            this.fontStyle = fontStyle;

            return this;
        }

        /**
         * MODIFIES: this
         * EFFECTS: Set the color of the text style
         */
        public TextStyleBuilder setColor(Color color) {
            this.color = color;

            return this;
        }

        /**
         * MODIFIES: this
         * EFFECTS: Set the background color of the text style
         */
        public TextStyleBuilder setBackgroundColor(Color backgroundColor) {
            this.backgroundColor = backgroundColor;

            return this;
        }

        /**
         * EFFECTS: Constructs a new TextStyle object with the parameters
         * defined in this builder
         */
        public TextStyle build() {
            return new TextStyle(this);
        }
    }

    int fontSize;
    String fontStyle;
    Color color;
    Color backgroundColor;

    /**
     * EFFECTS: Construct a new TextStyle object from it's builder
     */
    private TextStyle(TextStyleBuilder builder) {
        this.fontSize = builder.fontSize;
        this.fontStyle = builder.fontStyle;
        this.color = builder.color;
        this.backgroundColor = builder.backgroundColor;
    }

    /**
     * EFFECTS: Gets the font size
     */
    public int getFontSize() {
        return fontSize;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the font size
     */
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    /**
     * EFFECTS: Gets the fonts style
     */
    public String getFontStyle() {
        return fontStyle;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the font style
     */
    public void setFontStyle(String fontStyle) {
        this.fontStyle = fontStyle;
    }

    /**
     * EFFECTS: Gets the color
     */
    public Color getColor() {
        return color;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Changes the color
     */
    public void setColor(Color color) {
        this.color = color;
    }

    /**
     * EFFECTS: Gets the background color
     */
    public Color getBackgroundColor() {
        return backgroundColor;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the background color
     */
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
