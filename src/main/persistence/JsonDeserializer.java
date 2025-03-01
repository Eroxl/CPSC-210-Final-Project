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

public class JsonDeserializer<T> {
    JSONObject jsonObject;
    Class<T> type;
    T deserializedObject;

    private static <U> U instantiateClass(Class<U> schema) {
        try {
            return schema.getConstructor().newInstance();
        } catch (InstantiationException | NoSuchMethodException | IllegalAccessException
                | InvocationTargetException e) {
            throw new RuntimeException("Attempted to serialize a non-empty constructor of type " + schema.getName()
                    + e.getClass().getName());
        }
    }

    private static String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    public JsonDeserializer(String file, Class<T> schema) {
        this(file, schema, instantiateClass(schema));
    }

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

    ArrayList<?> deserializeToArray(JSONArray data, Class<?> schema) {
        ArrayList<Object> list = new ArrayList<>();

        for (int i = 0; i < data.length(); i++) {
            Object element = data.get(i);
            Object deserializedElement = deserializeObject(element, schema);

            list.add(deserializedElement);
        }

        return list;
    }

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
            if (!data.has(key)) {
                continue;
            }

            Class<?> parameterType = method.getParameterTypes()[0];
            Object value = deserializeObject(data.get(key), parameterType);

            try {
                method.invoke(newInstance, value);
            } catch (
            IllegalAccessException
                | IllegalArgumentException
                | InvocationTargetException
                | ExceptionInInitializerError e) {
                throw new RuntimeException("Error invoking setter " + method.getName(), e);
            }
        }

        return newInstance;
    }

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
