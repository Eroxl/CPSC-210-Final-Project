package ui;

import java.awt.Color;

public class TextStyle {
    public static final int DEFAULT_FONT_SIZE = 12;
    public static final String DEFAULT_FONT_STYLE = "normal";
    public static final Color DEFAULT_COLOR = Color.decode("#ffffff");
    public static final Color DEFAULT_BACKGROUND_COLOR = new Color(0, 0, 0, 0);

    public static class TextStyleBuilder {
        int fontSize;
        String fontStyle;
        Color color;
        Color backgroundColor;

        public TextStyleBuilder() {
            this.fontSize = DEFAULT_FONT_SIZE;
            this.fontStyle = DEFAULT_FONT_STYLE;
            this.color = DEFAULT_COLOR;
            this.backgroundColor = DEFAULT_BACKGROUND_COLOR;
        }

        public TextStyleBuilder setFontSize(int fontSize) {
            this.fontSize = fontSize;

            return this;
        }

        public TextStyleBuilder setFontStyle(String fontStyle) {
            this.fontStyle = fontStyle;

            return this;
        }

        public TextStyleBuilder setColor(Color color) {
            this.color = color;

            return this;
        }

        public TextStyleBuilder setBackgroundColor(Color backgroundColor) {
            this.backgroundColor = backgroundColor;

            return this;
        }

        public TextStyle build() {
            return new TextStyle(this);
        }
    }

    int fontSize;
    String fontStyle;
    Color color;
    Color backgroundColor;

    private TextStyle(TextStyleBuilder builder) {
        this.fontSize = builder.fontSize;
        this.fontStyle = builder.fontStyle;
        this.color = builder.color;
        this.backgroundColor = builder.backgroundColor;
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public String getFontStyle() {
        return fontStyle;
    }

    public void setFontStyle(String fontStyle) {
        this.fontStyle = fontStyle;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
