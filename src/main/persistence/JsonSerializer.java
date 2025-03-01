package persistence;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.json.JSONWriter;

import persistence.annotations.JsonSerializable;

public class JsonSerializer {
    FileWriter fileWriter;
    JSONWriter writer;

    public JsonSerializer(String file) {
        try {
            fileWriter = new FileWriter(file, false);
            writer = new JSONWriter(fileWriter);
        } catch (IOException e) {
            throw new RuntimeException("Couldn't open file at path " + file);
        }
    }

    public JSONWriter getRawWriter() {
        return writer;
    }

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

    private void serializeList(List<?> list) {
        Iterator<?> listIterator = list.iterator();

        writer.array();

        while (listIterator.hasNext()) {
            Object value = listIterator.next();

            serializeObject(value);
        }

        writer.endArray();
    }

    private void serializeObject(Object object) {
        switch (object) {
            case HashMap<?, ?> hashMap -> serializeHashMap(hashMap);
            case String string -> writer.value(string);
            case Number number -> writer.value(number);
            case List<?> list -> serializeList(list);
            default -> writeToFile(object);
        }
    }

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

    public void close() {
        try {
            fileWriter.flush();
            fileWriter.close();
        } catch (IOException e) {
            throw new RuntimeException("Couldn't save file");
        }
    }
}
