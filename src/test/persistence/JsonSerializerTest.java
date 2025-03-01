package persistence;

import static org.junit.jupiter.api.Assertions.*;

import org.json.JSONObject;
import org.json.JSONWriter;
import org.json.JSONArray;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import persistence.annotations.JsonSerializable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

class JsonSerializerTest {
    private JsonSerializer serializer;

    @BeforeEach
    void beforeEach() {
        serializer = new JsonSerializer("./temp.json");
    }

    @AfterEach
    void afterEach() throws Exception {
        try {
            serializer.close();
        } catch (Exception e) {
            // Ignore incase we already closed the file
        }

        Files.deleteIfExists(Paths.get("./temp.json"));
    }

    static class TestObjectSubClass {
        @JsonSerializable(key = "class")
        public String getSubUsername() {
            return "class";
        }
    }

    static class TestObject {
        ArrayList<String> followers;

        @JsonSerializable(key = "username")
        public String getUsername() {
            return "test_user";
        }

        @JsonSerializable(key = "followers")
        public ArrayList<String> getFollowers() {
            ArrayList<String> followers = new ArrayList<>();
            followers.add("Alice");
            followers.add("Bob");

            return followers;
        }

        @JsonSerializable(key = "profile")
        public HashMap<String, Object> getProfile() {
            HashMap<String, Object> profile = new HashMap<>();
            profile.put("age", 25);
            return profile;
        }

        @JsonSerializable(key = "class")
        public TestObjectSubClass getSubClass() {
            return new TestObjectSubClass();
        }
    }

    @Test
    void testSerializeAnnotatedObject() throws IOException {
        TestObject testObject = new TestObject();
        serializer.writeToFile(testObject);
        serializer.close();

        String data = new String(Files.readAllBytes(Paths.get("./temp.json")));
        JSONObject jsonObject = new JSONObject(data.trim());
        assertEquals("test_user", jsonObject.getString("username"), "Username should match expected value");

        JSONArray followers = jsonObject.getJSONArray("followers");
        assertEquals(2, followers.length(), "Followers array should have exactly 2 elements");
        assertEquals("Alice", followers.getString(0), "First follower should be 'Alice'");
        assertEquals("Bob", followers.getString(1), "Second follower should be 'Bob'");

        JSONObject profile = jsonObject.getJSONObject("profile");
        assertEquals(25, profile.getInt("age"), "Profile age should be 25");

        JSONObject subClass = jsonObject.getJSONObject("class");
        String subUsername = subClass.getString("class");
        assertEquals("class", subUsername, "SubClass username should be 'class'");
    }

    @Nested
    class InvalidSerializationThrowsTests {
        static class TestObjectWithInvalidHashmap {

            @JsonSerializable(key = "invalid")
            public HashMap<Integer, String> getUsername() {
                HashMap<Integer, String> invalidHashMap = new HashMap<>();
                invalidHashMap.put(1, "test");

                return invalidHashMap;
            }
        }

        @Test
        void testSerializeObjectWithInvalidHashMap() {
            TestObjectWithInvalidHashmap testObject = new TestObjectWithInvalidHashmap();

            assertThrows(RuntimeException.class, () -> {
                serializer.writeToFile(testObject);
            }, "Serializing a HashMap with non-String keys should throw an exception");
        }

        static class TestObjectWithInvalidGetter {

            @JsonSerializable(key = "invalid")
            public String getUsername(String invalidParam) {
                return invalidParam;
            }
        }

        @Test
        void testSerializeObjectWithInvalidGetter() {
            TestObjectWithInvalidGetter testObject = new TestObjectWithInvalidGetter();

            assertThrows(RuntimeException.class, () -> {
                serializer.writeToFile(testObject);
            }, "Serializing an object with an invalid getter signature should throw an exception");
        }

        @Nested
        class UnwritableFileTests {
            private static final String FILE_PATH = "./readonly.json";

            @BeforeEach
            void beforeEach() throws IOException {
                Files.createFile(Paths.get(FILE_PATH));
                Files.setPosixFilePermissions(Paths.get(FILE_PATH), Set.of());
            }

            @Test
            void openInvalidFile() {
                assertThrows(RuntimeException.class, () -> {
                    new JsonSerializer("./readonly.json");
                }, "Opening a read-only file should throw an exception");
            }

            @AfterEach
            void afterEach() throws Exception {
                Files.deleteIfExists(Paths.get(FILE_PATH));
            }
        }
    }

    @Nested
    class GetterAndSetterTests {

        @Test
        void testGetRawWriter() {
            JSONWriter rawWriter = serializer.getRawWriter();

            rawWriter.object();
            rawWriter.key("testKey").value("testValue");
            rawWriter.endObject();

            serializer.close();

            try {
                String data = new String(Files.readAllBytes(Paths.get("./temp.json")));
                JSONObject jsonObject = new JSONObject(data.trim());

                assertEquals("testValue", jsonObject.getString("testKey"),
                        "Raw writer should correctly write 'testKey' with value 'testValue'");
            } catch (IOException e) {
                fail("Failed to read from temp file");
            }
        }
    }
}
