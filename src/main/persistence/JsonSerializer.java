package persistence;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.json.JSONWriter;

import persistence.annotations.JsonSerializable;

/**
 * Handles serializing an annotated class to a JSON file
 */
public class JsonSerializer {
    FileWriter fileWriter;
    JSONWriter writer;

    /**
     * REQUIRES: `file` to be the path to a writeable file or a non-existant file
     * EFFECTS: Creates a new json serializer for a given file
     */
    public JsonSerializer(String file) {
        try {
            fileWriter = new FileWriter(file, false);
            writer = new JSONWriter(fileWriter);
        } catch (IOException e) {
            throw new RuntimeException("Couldn't open file at path " + file);
        }
    }

    /**
     * EFFECTS: Produces the raw `JSONWriter` object being used
     */
    public JSONWriter getRawWriter() {
        return writer;
    }

    /**
     * REQUIRES: HashMap to contain only string keys
     * MODIFIES: writer
     * EFFECTS: Serialize a single hashmap to JSON
     */
    private void serializeHashMap(HashMap<?, ?> hashMap) {
        Iterator<?> keysIterator = hashMap.keySet().iterator();

        writer.object();

        while (keysIterator.hasNext()) {
            Object key = keysIterator.next();

            if (!(key instanceof String)) {
                throw new RuntimeException("Attempted to parse non string, keyed hashmap");
            }

            writer.key((String) key);
            serializeObject(hashMap.get(key));
        }

        writer.endObject();
    }

    /**
     * MODIFIES: writer
     * EFFECTS: Serialize a single list to JSON
     */
    private void serializeList(List<?> list) {
        Iterator<?> listIterator = list.iterator();

        writer.array();

        while (listIterator.hasNext()) {
            Object value = listIterator.next();

            serializeObject(value);
        }

        writer.endArray();
    }

    /**
     * REQUIRES: object to be either HashMap, String, Number or an object with an
     * empty constructor
     * MODIFIES: writer
     * EFFECTS: Serialize an object to JSON
     */
    private void serializeObject(Object object) {
        switch (object) {
            case HashMap<?, ?> hashMap -> serializeHashMap(hashMap);
            case String string -> writer.value(string);
            case Number number -> writer.value(number);
            case List<?> list -> serializeList(list);
            default -> writeToFile(object);
        }
    }

    /**
     * REQUIRES: The objects getters to be annotated with @JsonSerializable
     * and the objects class to have a default empty constructor
     * MODIFIES: writer fileWriter
     * EFFECTS: Write an object to JSON
     */
    public void writeToFile(Object object) {
        Method[] methods = object.getClass().getMethods();

        writer.object();

        for (Method method : methods) {
            JsonSerializable annotation = method.getAnnotation(JsonSerializable.class);

            if (annotation == null) {
                continue;
            }

            try {
                Object result = method.invoke(object);

                writer.key(annotation.key());

                serializeObject(result);
            } catch (Exception e) {
                throw new RuntimeException("Attempted to serialize invalid getter " + method.getName() + "() on "
                        + object.getClass().getName());
            }
        }

        writer.endObject();
    }

    /**
     * REQUIRES: the file writers to not be closed yet
     * EFFECTS: Closes the file writers
     */
    public void close() {
        try {
            fileWriter.flush();
            fileWriter.close();
        } catch (IOException e) {
            throw new RuntimeException("Couldn't save file");
        }
    }
}
