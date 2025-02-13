package utils;

import java.awt.Color;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ColorToAnsiIndexTest {
    @Test
    public void testExactAnsiColor() {
        Color brightBlue = new Color(59, 142, 234);

        int brightBlueAnsiCode = ColorToAnsiIndex.closestAnsiCode(brightBlue);
        assertEquals(94, brightBlueAnsiCode, "Bright Blue should map to ANSI code 94");

        Color green = new Color(13, 188, 121);

        int greenAnsiCode = ColorToAnsiIndex.closestAnsiCode(green);
        assertEquals(32, greenAnsiCode, "Green should map to ANSI code 32");
    }

    @Test
    public void testNearbyAnsiColor() {
        int redAnsiCode = ColorToAnsiIndex.closestAnsiCode(Color.RED);
        assertEquals(31, redAnsiCode, "A colour near red should map to ANSI code 31");

        int blueAnsiCode = ColorToAnsiIndex.closestAnsiCode(Color.BLUE);
        assertEquals(34, blueAnsiCode, "A colour near blue should map to ANSI code 34");
    }
}
