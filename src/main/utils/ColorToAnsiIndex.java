package utils;

import java.awt.Color;

/**
 * Helper class for converting between colors and ansi codes
 */
public class ColorToAnsiIndex {
    // NOTE: Assumed the program is being run in the VSCode terminal
    private static final Color[] ANSI_COLORS = {
            new Color(0, 0, 0), // Black
            new Color(205, 49, 49), // Red
            new Color(13, 188, 121), // Green
            new Color(229, 229, 16), // Yellow
            new Color(36, 114, 200), // Blue
            new Color(188, 63, 188), // Magenta
            new Color(17, 168, 205), // Cyan
            new Color(229, 229, 229), // White

            // ~ Bright Colours
            new Color(102, 102, 102),
            new Color(241, 76, 76),
            new Color(35, 209, 139),
            new Color(245, 245, 67),
            new Color(59, 142, 234),
            new Color(214, 112, 214),
            new Color(41, 184, 219),
            new Color(229, 229, 229), // Same as normal white
    };

    /**
     * EFFECTS: Gets the nearest ansi color code to the input color
     */
    public static int closestAnsiCode(Color color) {
        int closestIndex = 0;
        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < ANSI_COLORS.length; i++) {
            Color ansi = ANSI_COLORS[i];
            double distance = colorDistance(color, ansi);

            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }

        // Non-Bright Variant (30-37)
        if (closestIndex <= 7) {
            return closestIndex + 30;
        }

        // Bright Variant (90-97)
        return closestIndex - 8 + 90;
    }

    // SOURCE: https://en.wikipedia.org/wiki/Color_difference
    /**
     * EFFECTS: Gets the euclidian distance between two colors in RGB space
     */
    private static double colorDistance(Color c1, Color c2) {
        double redDistance = Math.pow(c1.getRed() - c2.getRed(), 2);
        double greenDistance = Math.pow(c1.getGreen() - c2.getGreen(), 2);
        double blueDistance = Math.pow(c1.getBlue() - c2.getBlue(), 2);

        return Math.sqrt(redDistance + greenDistance + blueDistance);
    }
}
