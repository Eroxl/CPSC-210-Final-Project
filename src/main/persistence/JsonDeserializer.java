package persistence;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.annotations.JsonDeserializable;

/**
 * Handles deserializing an annotated class from a JSON file
 */
public class JsonDeserializer<T> {
    JSONObject jsonObject;
    Class<T> type;
    T deserializedObject;

    /**
     * REQUIRES: schema to have an empty public default constructor
     * EFFECTS: Instantiates a new given schema.
     */
    private static <U> U instantiateClass(Class<U> schema) {
        try {
            return schema.getConstructor().newInstance();
        } catch (InstantiationException | NoSuchMethodException | IllegalAccessException
                | InvocationTargetException e) {
            throw new RuntimeException("Attempted to serialize a non-empty constructor of type " + schema.getName()
                    + e.getClass().getName());
        }
    }

    /**
     * REQUIRES: source to be a valid and readable file
     * EFFECTS: Produces all the text from a given file
     */
    private static String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    /**
     * REQUIRES: schema to have a default empty constructor
     * EFFECTS: Constructs a new json deserializer with a given schema and an empty
     * object
     */
    public JsonDeserializer(String file, Class<T> schema) {
        this(file, schema, instantiateClass(schema));
    }

    /**
     * REQUIRES: schema to have a default empty constructor
     * EFFECTS: Constructs a new json deserializer with a given schema and an
     * initial object
     */
    public JsonDeserializer(String file, Class<T> schema, T initialObject) {
        this.type = schema;
        this.deserializedObject = initialObject;

        try {
            jsonObject = new JSONObject(readFile(file));
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File at path " + file + " does not exist.");
        } catch (IOException e) {
            throw new RuntimeException("Unable to load data at path " + file);
        }
    }

    /**
     * EFFECTS: Deserialize a JSONArray to an array of type schema
     */
    ArrayList<?> deserializeToArray(JSONArray data, Class<?> schema) {
        ArrayList<Object> list = new ArrayList<>();

        for (int i = 0; i < data.length(); i++) {
            Object element = data.get(i);
            Object deserializedElement = deserializeObject(element, schema);

            list.add(deserializedElement);
        }

        return list;
    }

    /**
     * REQUIRES: JSONObject's keys to be strings
     * EFFECTS: Deserialize a JSONObject to a hashmap
     */
    Object deserializeHashMap(JSONObject data) {
        HashMap<String, Object> map = new HashMap<>();

        for (String key : data.keySet()) {
            Object value = data.get(key);

            // NOTE: This will only support basic types ie. string, or number
            // otherwise we would have to do the same workaround as the arraylist
            // which is too much work for this scope.
            Object deserializedValue = deserializeObject(value, value.getClass());

            map.put(key, deserializedValue);
        }

        return map;
    }

    /**
     * REQUIRES: schema to have a valid empty constructor
     * EFFFECTS: Deserialize a JSONObject to a given schema
     */
    Object deserializeToClass(JSONObject data, Class<?> schema) {
        if (HashMap.class.isAssignableFrom(schema)) {
            return deserializeHashMap(data);
        }

        Object newInstance = instantiateClass(schema);
        Method[] methods = schema.getMethods();

        for (Method method : methods) {
            JsonDeserializable annotation = method.getAnnotation(JsonDeserializable.class);
            if (annotation == null || !method.getName().startsWith("set")) {
                continue;
            }

            String key = annotation.key();
            Class<?> parameterType = method.getParameterTypes()[0];
            Object value = deserializeObject(data.get(key), parameterType);

            try {
                method.invoke(newInstance, value);
            } catch (IllegalAccessException
                    | IllegalArgumentException
                    | InvocationTargetException
                    | ExceptionInInitializerError e) {
                throw new RuntimeException("Error invoking setter " + method.getName(), e);
            }
        }

        return newInstance;
    }

    /**
     * REQUIRES: schema to have a valid empty constructor
     * EFFFECTS: Deserialize a JSONObject to a given schema
     */
    Object deserializeObject(Object data, Class<?> schema) {
        if (data instanceof JSONObject) {
            JSONObject object = (JSONObject) data;

            return deserializeToClass(object, schema);
        } else if (data instanceof JSONArray) {
            JSONArray array = (JSONArray) data;

            return deserializeToArray(array, schema);
        }

        return data;
    }

    /**
     * REQUIRES: The name of setter to be set[field] where [field] is some public
     * variable of the schema passed to the constructor
     * EFFECTS: Reads a single array from a file
     *
     * NOTE: This whole function is a workaround because we can't directly get the
     * generic type of ArrayList<?> so we need to get the type from the field with
     * the corresponding name
     *
     * FIXME: This wont work for sub-classes so this should be re-worked to take a
     * parent class as a variable and then get the field from that
     */
    public void readArrayFromFile(Method setter, String key) {
        try {
            String fieldName = Character.toLowerCase(setter.getName().charAt(3))
                    + setter.getName().substring(4);

            Field field = type.getDeclaredField(fieldName);
            ParameterizedType listType = (ParameterizedType) field.getGenericType();
            Class<?> elementClass = (Class<?>) listType.getActualTypeArguments()[0];

            Object data = jsonObject.get(key);
            Object parsedData = deserializeObject(data, elementClass);

            try {
                setter.invoke(deserializedObject, parsedData);
            } catch (Exception e) {
                throw new RuntimeException("Failed to invoke setter");
            }
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(
                    "Deserializable setter " + setter.getName() + " must have a matching member name");
        }

    }

    /**
     * MODIFIES: deserializedObject
     * REQUIRES: Any annotation to be on a valid setter that only accepts one
     * parameter
     * EFFECTS: Deserialize a JSON file into an object
     */
    public T readFromFile() {
        Method[] methods = type.getMethods();

        for (Method method : methods) {
            JsonDeserializable annotation = method.getAnnotation(JsonDeserializable.class);

            if (annotation == null) {
                continue;
            }

            String key = annotation.key();
            Class<?> paramType = method.getParameterTypes()[0];

            if (ArrayList.class.isAssignableFrom(paramType)) {
                // NOTE: This is a workaround for generics
                // this is genuinely the only way to get their encompassed types
                readArrayFromFile(method, key);
            } else {
                Object data = jsonObject.get(key);
                Object parsedData = deserializeObject(data, paramType);

                try {
                    method.invoke(deserializedObject, parsedData);
                } catch (Exception e) {
                    throw new RuntimeException(
                            "Failed to invoke setter");
                }

            }
        }

        return deserializedObject;
    }
}
