package org.geysermc.geyser.registry.mappings.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;

public class MappingsUtil {
   private static final String OBJECT_ERROR = "element was not an object";
   private static final String REQUIRED_ERROR = "key is required but was not present";
   private static final String PRIMITIVE_ERROR = "key must be a primitive";
   private static final String ARRAY_ERROR = "key must be an array";

   public static <T> T readOrThrowKey(String key, NodeReader<T> converter, String... context) throws InvalidCustomMappingsFileException {
      return converter.read(new JsonPrimitive(key), formatTask(key), context);
   }

   public static <T> T readOrThrow(JsonElement object, String name, NodeReader<T> converter, String... context) throws InvalidCustomMappingsFileException {
      JsonElement element = getRequiredJsonElement(object, name, context);
      if (!element.isJsonPrimitive()) {
         throw new InvalidCustomMappingsFileException(formatTask(name), "key must be a primitive", context);
      } else {
         return converter.read((JsonPrimitive)element, formatTask(name), context);
      }
   }

   public static <T> T readOrDefault(JsonElement object, String name, NodeReader<T> converter, T defaultValue, String... context) throws InvalidCustomMappingsFileException {
      JsonElement element = getJsonElement(object, name, context);
      if (element == null) {
         return defaultValue;
      } else if (!element.isJsonPrimitive()) {
         throw new InvalidCustomMappingsFileException(formatTask(name), "key must be a primitive", context);
      } else {
         return converter.read((JsonPrimitive)element, formatTask(name), context);
      }
   }

   public static <T> List<T> readArrayOrThrow(JsonElement object, String name, NodeReader<T> converter, String... context) throws InvalidCustomMappingsFileException {
      JsonElement element = getRequiredJsonElement(object, name, context);
      if (!element.isJsonArray()) {
         throw new InvalidCustomMappingsFileException(formatTask(name), "key must be an array", context);
      } else {
         JsonArray array = element.getAsJsonArray();
         List<T> objects = new ArrayList<>();

         for (int i = 0; i < array.size(); i++) {
            JsonElement item = array.get(i);
            String task = "reading object " + i + " in key \"" + name + "\"";
            if (!item.isJsonPrimitive()) {
               throw new InvalidCustomMappingsFileException(task, "key must be a primitive", context);
            }

            objects.add(converter.read((JsonPrimitive)item, task, context));
         }

         return objects;
      }
   }

   public static <T> void readIfPresent(JsonElement object, String name, Consumer<T> consumer, NodeReader<T> converter, String... context) throws InvalidCustomMappingsFileException {
      JsonElement element = getJsonElement(object, name, context);
      if (element != null) {
         if (!element.isJsonPrimitive()) {
            throw new InvalidCustomMappingsFileException(formatTask(name), "key must be a primitive", context);
         }

         consumer.accept(converter.read((JsonPrimitive)element, formatTask(name), context));
      }
   }

   public static <T> void readArrayIfPresent(JsonElement object, String name, Consumer<List<T>> consumer, NodeReader<T> converter, String... context) throws InvalidCustomMappingsFileException {
      JsonElement element = getJsonElement(object, name, context);
      if (element != null) {
         if (!element.isJsonArray()) {
            throw new InvalidCustomMappingsFileException(formatTask(name), "key must be an array", context);
         }

         JsonArray array = element.getAsJsonArray();
         List<T> objects = new ArrayList<>();

         for (int i = 0; i < array.size(); i++) {
            JsonElement item = array.get(i);
            String task = "reading object " + i + " in key \"" + name + "\"";
            if (!item.isJsonPrimitive()) {
               throw new InvalidCustomMappingsFileException(task, "key must be a primitive", context);
            }

            objects.add(converter.read((JsonPrimitive)item, task, context));
         }

         consumer.accept(objects);
      }
   }

   @Nullable
   private static JsonElement getJsonElement(JsonElement element, String name, String... context) throws InvalidCustomMappingsFileException {
      if (!element.isJsonObject()) {
         throw new InvalidCustomMappingsFileException(formatTask(name), "element was not an object", context);
      } else {
         return element.getAsJsonObject().get(name);
      }
   }

   @NonNull
   private static JsonElement getRequiredJsonElement(JsonElement object, String name, String... context) throws InvalidCustomMappingsFileException {
      if (!object.isJsonObject()) {
         throw new InvalidCustomMappingsFileException(formatTask(name), "element was not an object", context);
      } else {
         JsonElement element = object.getAsJsonObject().get(name);
         if (element == null) {
            throw new InvalidCustomMappingsFileException(formatTask(name), "key is required but was not present", context);
         } else {
            return element;
         }
      }
   }

   private static String formatTask(String name) {
      return "reading key \"" + name + "\"";
   }
}
