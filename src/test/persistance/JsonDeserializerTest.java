package persistance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.BlockData;

import static org.junit.jupiter.api.Assertions.*;

import persistence.JsonDeserializer;
import ui.GlobalPageConfig;
import ui.Page;
import ui.input.TerminalInputHandler;
import ui.TerminalRenderer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class JsonDeserializerTest {
    private JsonDeserializer<BlockData> blockDeserializer;
    private static final String BLOCK_FILE_PATH = "./blockSample.json";
    private static final String BLOCK_JSON_CONTENT = """
            {
              "renderer": "text",
                "properties": {
                  "content": "Hello World!"
                }
            }
            """;

    private JsonDeserializer<Page> pageDeserializer;
    private static final String PAGE_FILE_PATH = "./pageSample.json";
    private static final String PAGE_JSON_CONTENT = """
            {
              "blocks": [
                {
                  "data": {
                    "renderer": "title",
                    "properties": {
                      "content": "Testing Page"
                    }
                  }
                },
                {
                  "data": {
                    "renderer": "h1",
                    "properties": {
                      "content": "Heading 1"
                    }
                  }
                }
              ],
              "selection": {
                "row": 0,
                "column": 12
              }
            }
            """;

    @BeforeEach
    public void beforeEach() {
        try {
            FileWriter blockWriter = new FileWriter(BLOCK_FILE_PATH);
            blockWriter.write(BLOCK_JSON_CONTENT);
            blockWriter.close();

            FileWriter pageWriter = new FileWriter(PAGE_FILE_PATH);
            pageWriter.write(PAGE_JSON_CONTENT);
            pageWriter.close();
        } catch (IOException e) {
            fail("Failed to set up test JSON files: " + e.getMessage());
        }

        blockDeserializer = new JsonDeserializer<>(BLOCK_FILE_PATH, BlockData.class);

        GlobalPageConfig.getInstance()
                .setRenderer(new TerminalRenderer())
                .setInputHandler(new TerminalInputHandler());

        pageDeserializer = new JsonDeserializer<>(PAGE_FILE_PATH, Page.class);
    }

    @AfterEach
    public void afterEach() {
        try {
            Files.deleteIfExists(new File(BLOCK_FILE_PATH).toPath());
        } catch (IOException e) {
            System.err.println("Failed to delete test file: " + e.getMessage());
        }
    }

    @Test
    public void testReadSimpleSchemaFromFile() {
        BlockData sample = blockDeserializer.readFromFile();

        assertEquals(sample.getContent(), "Hello World!", "Hashmap shoul've been loaded");
        assertEquals(sample.getRendererType(), "text", "String should've been loaded");
    }

    @Test
    public void testReadComplexSchemaFromFile() {
        Page sample = pageDeserializer.readFromFile();

        assertEquals(12, sample.getSelection().getColumn());
        assertEquals(0, sample.getSelection().getRow());

        assertEquals(sample.getBlocks().getFirst().getData().getContent(), "Testing Page");
        assertEquals(
                sample.getBlocks().getFirst().getData().getRendererType(),
                "title");

        assertEquals(sample.getBlocks().getLast().getData().getContent(), "Heading 1");
        assertEquals(sample.getBlocks().getLast().getData().getRendererType(), "h1");
    }

}
