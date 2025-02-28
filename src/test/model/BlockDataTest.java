package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;

public class BlockDataTest {
    private BlockData block;

    @BeforeEach
    public void beforeEach() {
        block = new BlockData();
    }

    @Test
    public void testDefaultConstructor() {
        assertTrue(block.getProperties().isEmpty(), "Properties should be empty");
    }

    @Test
    public void testConstructorWithProperties() {
        HashMap<String, String> properties = new HashMap<>();
        properties.put("content", "Hello World!");

        BlockData testBlock = new BlockData(properties);

        assertEquals(properties, testBlock.getProperties(), "Properties should match what was provided");
    }

    @Test
    public void testInsertCharacters() {
        block.setContent("Hello World!");

        block.insertCharacters("Hello ".length(), "Middle ");
        assertEquals("Hello Middle World!", block.getContent(), "Content should include inserted characters");

        block.insertCharacters(0, "Start ");
        assertEquals("Start Hello Middle World!", block.getContent(),
                "Content should include insertion at the start");

        block.insertCharacters(block.getContent().length(), " End");
        assertEquals("Start Hello Middle World! End", block.getContent(),
                "Content should include insertion at the end");
    }

    @Test
    public void testRemoveCharacters() {
        block.setContent("Start Hello Middle World! End");

        block.removeCharacters("Start Hello Middle ".length(), "Middle ".length());
        assertEquals("Start Hello World! End", block.getContent(), "Should remove characters correctly");

        block.removeCharacters("Start ".length(), "Start ".length());
        assertEquals("Hello World! End", block.getContent(), "Should remove characters at the start");

        block.removeCharacters("Hello World! End".length(), " End".length());
        assertEquals("Hello World!", block.getContent(), "Should remove characters at the end");
    }

    @Nested
    class GetterAndSetterTests {
        @Test
        public void testGetSetContent() {
            block.setContent("Hello World!");
            assertEquals(block.getContent(), "Hello World!", "Content should be \"Hello World!\"");

            block.setContent("Goodbye World!");
            assertEquals(block.getContent(), "Goodbye World!", "Content should be \"Goodbye World!\"");
        }

        @Test
        public void testGetSetRendererType() {
            block.setRendererType("h1");
            assertEquals(block.getRendererType(), "h1", "Renderer type should be \"h1\"");

            block.setRendererType("h2");
            assertEquals(block.getRendererType(), "h2", "Renderer type should be \"h2\"");
        }

        @Test
        public void testGetSetProperties() {
            HashMap<String, String> propertiesOne = new HashMap<>();
            propertiesOne.put("content", "Hello World!");

            HashMap<String, String> propertiesTwo = new HashMap<>();
            propertiesTwo.put("content", "Goodbye World!");

            block.setProperties(propertiesOne);
            assertEquals(propertiesOne, block.getProperties(), "Should get current properties");

            block.setProperties(propertiesTwo);
            assertEquals(propertiesTwo, block.getProperties(), "Should get updated properties when changed");
        }
    }
}
