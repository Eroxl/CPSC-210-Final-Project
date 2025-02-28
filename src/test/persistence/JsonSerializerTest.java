package persistence;

import java.io.Console;
import static org.junit.jupiter.api.Assertions.*;

import org.json.JSONObject;
import org.json.JSONArray;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import persistence.annotations.JsonSerializable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

class JsonSerializerTest {
    private JsonSerializer serializer;

    @BeforeEach
    void setUp() throws IOException {
        serializer = new JsonSerializer("./temp.json");
    }

    @AfterEach
    void tearDown() {
        try {
            serializer.close();
        } catch (Exception e) {
            // Ignore
        }

        try {
            Files.deleteIfExists(Paths.get("./temp.json"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete temp file");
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
    }

    @Test
    void testSerializeAnnotatedObject() throws IOException {
        TestObject testObject = new TestObject();
        serializer.writeToFile(testObject);
        serializer.close();

        String data = new String(Files.readAllBytes(Paths.get("./temp.json")));
        JSONObject jsonObject = new JSONObject(data.trim());
        assertEquals("test_user", jsonObject.getString("username"));
        
        JSONArray followers = jsonObject.getJSONArray("followers");
        assertEquals(2, followers.length());
        assertEquals("Alice", followers.getString(0));
        assertEquals("Bob", followers.getString(1));
        
        JSONObject profile = jsonObject.getJSONObject("profile");
        assertEquals(25, profile.getInt("age"));
    }
}
