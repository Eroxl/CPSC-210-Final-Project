package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import persistence.annotations.JsonDeserializable;

public class JsonDeserializerTest {
    private static final String VALID_FILE_PATH = "./blockSample.json";
    private static final String INVALID_FILE_PATH = "./nonexistent.json";
    private static final String INVALID_JSON_FILE_PATH = "./invalid.json";

    private static final String JSON_CONTENT = """
            {
                "username": "test_username",
                "followers": [
                    "Abby",
                    "Bob"
                ],
                "profile": {
                    "age": 25
                },
                "subclass": {
                    "value": "testValue"
                }
            }
            """;

    static class TestObjectSubClass {
        String exposedValue;

        public TestObjectSubClass() {
        }

        @JsonDeserializable(key = "value")
        public void setValue(String value) {
            this.exposedValue = value;
        }
    }

    static class TestObject {
        String username;
        ArrayList<String> followers;
        HashMap<String, Object> profile;
        TestObjectSubClass subclass;

        public TestObject() {
        }

        @JsonDeserializable(key = "username")
        public void setUsername(String username) {
            this.username = username;
        }

        @JsonDeserializable(key = "followers")
        public void setFollowers(ArrayList<String> followers) {
            this.followers = followers;
        }

        @JsonDeserializable(key = "profile")
        public void setProfile(HashMap<String, Object> profile) {
            this.profile = profile;
        }

        @JsonDeserializable(key = "subclass")
        public void setSubClass(TestObjectSubClass subclass) {
            this.subclass = subclass;
        }
    }

    @AfterEach
    public void tearDown() {
        try {
            Files.deleteIfExists(Paths.get(VALID_FILE_PATH));
            Files.deleteIfExists(Paths.get(INVALID_JSON_FILE_PATH));
        } catch (IOException e) {
            // ignore
        }
    }

    @BeforeEach
    public void setUp() throws IOException {
        FileWriter writer = new FileWriter(VALID_FILE_PATH);
        writer.write(JSON_CONTENT);
        writer.close();
    }

    @Test
    public void testReadSchemaFromFile() {
        JsonDeserializer<TestObject> deserializer = new JsonDeserializer<>(VALID_FILE_PATH, TestObject.class);
        TestObject sample = deserializer.readFromFile();

        assertNotNull(sample, "Deserialized object should not be null");
        assertEquals("test_username", sample.username, "Username should match");

        assertNotNull(sample.followers, "Followers list should not be null");
        assertEquals(2, sample.followers.size(), "Followers list should have 2 entries");
        assertEquals("Abby", sample.followers.get(0), "First follower should be Abby");
        assertEquals("Bob", sample.followers.get(1), "Second follower should be Bob");

        assertNotNull(sample.profile, "Profile map should not be null");
        assertEquals(1, sample.profile.size(), "Profile should contain 1 key");
        assertTrue(sample.profile.containsKey("age"), "Profile should contain key 'age'");
        assertEquals(25, ((Number) sample.profile.get("age")).intValue(), "Age should be 25");

        assertNotNull(sample.subclass, "Subclass object should not be null");
        assertEquals("testValue", sample.subclass.exposedValue, "Subclass value should match");
    }

    @Nested
    class InvalidSerializationThrowsTests {

        @Test
        public void testNonExistentFileThrowsException() {
            assertThrows(RuntimeException.class, () -> {
                new JsonDeserializer<>(INVALID_FILE_PATH, TestObject.class);
            });
        }

        @Test
        public void testInvalidJsonThrowsException() throws IOException {
            FileWriter writer = new FileWriter(INVALID_JSON_FILE_PATH);
            writer.write("This is not JSON!");
            writer.close();

            assertThrows(RuntimeException.class, () -> {
                new JsonDeserializer<>(INVALID_JSON_FILE_PATH, TestObject.class);
            });
        }

        static class BadTestObject {
            String username;

            public BadTestObject() {
            }

            @JsonDeserializable(key = "username")
            public void setUsername(String username, String extra) {
                this.username = username;
            }
        }

        @Test
        public void testSetterWithInvalidSignatureThrowsException() throws IOException {
            FileWriter writer = new FileWriter(VALID_FILE_PATH);
            writer.write("{\"username\":\"bad_test\"}");
            writer.close();

            JsonDeserializer<BadTestObject> deserializer = new JsonDeserializer<>(VALID_FILE_PATH, BadTestObject.class);
            assertThrows(RuntimeException.class, () -> {
                deserializer.readFromFile();
            });
        }

        static class BadTestWithSubObject {
            SubObject username;

            static class SubObject {
                public SubObject() {
                }

                @JsonDeserializable(key = "subUserName")
                public void setTest(String subUsername, String subExtra) {
                }

                public void nonSetterTest(String arg1, String arg2) {
                }
            }

            public BadTestWithSubObject() {
            }

            @JsonDeserializable(key = "username")
            public void setUsername(SubObject username) {
                this.username = username;
            }
        }

        @Test
        public void testSetterWithInvalidSubSignatureThrowsException() throws IOException {
            FileWriter writer = new FileWriter(VALID_FILE_PATH);
            writer.write("{\"username\":{ \"subUserName\": \"bad_test\" }}");
            writer.close();

            JsonDeserializer<BadTestWithSubObject> deserializer = new JsonDeserializer<>(VALID_FILE_PATH,
                    BadTestWithSubObject.class);

            Exception e = assertThrows(RuntimeException.class, () -> {
                deserializer.readFromFile();
            });

            assertTrue(e.getMessage().startsWith("Error invoking setter"));
        }

        static class NoDefaultConstructorObject {
            String value;

            public NoDefaultConstructorObject(String value) {
                this.value = value;
            }

            @JsonDeserializable(key = "value")
            public void setValue(String value) {
                this.value = value;
            }
        }

        @Test
        public void testNoDefaultConstructorThrowsException() throws IOException {
            FileWriter writer = new FileWriter(VALID_FILE_PATH);
            writer.write("{\"value\":\"anything\"}");
            writer.close();

            assertThrows(RuntimeException.class, () -> {
                new JsonDeserializer<>(VALID_FILE_PATH, NoDefaultConstructorObject.class);
            });
        }
    }
}
