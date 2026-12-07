package org.geysermc.geyser.platform.spigot.shaded.marcono1234.gson.recordadapter;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializer;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.annotations.Since;
import com.google.gson.annotations.Until;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class RecordTypeAdapterFactory implements TypeAdapterFactory {
   private static final boolean DEFAULT_SERIALIZE_RUNTIME_COMPONENT_TYPES = false;
   private static final boolean DEFAULT_ALLOW_MISSING_COMPONENT_VALUES = false;
   private static final boolean DEFAULT_ALLOW_UNKNOWN_PROPERTIES = true;
   private static final boolean DEFAULT_ALLOW_DUPLICATE_COMPONENT_VALUES = false;
   private static final boolean DEFAULT_ALLOW_JSON_NULL_FOR_PRIMITIVES = false;
   private static final RecordComponentNamingStrategy DEFAULT_NAMING_STRATEGY = RecordComponentNamingStrategy.IDENTITY;
   private static final JsonAdapterCreator DEFAULT_JSON_ADAPTER_CREATOR = JsonAdapterCreator.DEFAULT_CONSTRUCTOR_INVOKER;
   private static final List<Class<? extends Annotation>> UNSUPPORTED_FIELD_ANNOTATIONS = List.of(Expose.class, Since.class, Until.class);
   public static final RecordTypeAdapterFactory DEFAULT = builder().create();
   private final boolean serializeRuntimeComponentTypes;
   private final boolean allowMissingComponentValues;
   private final boolean allowUnknownProperties;
   private final boolean allowDuplicateComponentValues;
   private final boolean allowJsonNullForPrimitives;
   private final RecordComponentNamingStrategy namingStrategy;
   private final List<JsonAdapterCreator> jsonAdapterCreators;
   private static final Byte DEFAULT_BYTE = (byte)0;
   private static final Short DEFAULT_SHORT = (short)0;
   private static final Integer DEFAULT_INT = 0;
   private static final Long DEFAULT_LONG = 0L;
   private static final Float DEFAULT_FLOAT = 0.0F;
   private static final Double DEFAULT_DOUBLE = 0.0;
   private static final Character DEFAULT_CHAR = '\u0000';

   @Deprecated
   public RecordTypeAdapterFactory() {
      this(false, false, true, false, false, DEFAULT_NAMING_STRATEGY, List.of(DEFAULT_JSON_ADAPTER_CREATOR));
   }

   public static RecordTypeAdapterFactory.Builder builder() {
      return new RecordTypeAdapterFactory.Builder();
   }

   private RecordTypeAdapterFactory(
      boolean serializeRuntimeComponentTypes,
      boolean allowMissingComponentValues,
      boolean allowUnknownProperties,
      boolean allowDuplicateComponentValues,
      boolean allowJsonNullForPrimitives,
      RecordComponentNamingStrategy namingStrategy,
      List<JsonAdapterCreator> jsonAdapterCreators
   ) {
      this.serializeRuntimeComponentTypes = serializeRuntimeComponentTypes;
      this.allowMissingComponentValues = allowMissingComponentValues;
      this.allowUnknownProperties = allowUnknownProperties;
      this.allowDuplicateComponentValues = allowDuplicateComponentValues;
      this.allowJsonNullForPrimitives = allowJsonNullForPrimitives;
      this.namingStrategy = namingStrategy;
      this.jsonAdapterCreators = jsonAdapterCreators;

      assert !jsonAdapterCreators.isEmpty();
   }

   private static Field getComponentField(RecordComponent component) throws RecordTypeAdapterException {
      try {
         return component.getDeclaringRecord().getDeclaredField(component.getName());
      } catch (NoSuchFieldException var2) {
         throw new RecordTypeAdapterException("Unexpected: Failed finding component field for " + component);
      }
   }

   private RecordTypeAdapterFactory.ComponentNames getComponentNames(RecordComponent component) throws RecordTypeAdapterException {
      SerializedName serializedName = getComponentField(component).getAnnotation(SerializedName.class);
      SerializedName accessorSerializedName = component.getAccessor().getAnnotation(SerializedName.class);
      if (serializedName == null) {
         if (accessorSerializedName != null) {
            throw new RecordTypeAdapterException("@SerializedName on accessor method is not supported; place it on the corresponding record component instead");
         } else {
            String name = Objects.requireNonNull(this.namingStrategy.translateName(component));
            return new RecordTypeAdapterFactory.ComponentNames(name, Set.of(name));
         }
      } else if (accessorSerializedName != null && !serializedName.equals(accessorSerializedName)) {
         throw new RecordTypeAdapterException("Using different @SerializedName on accessor than on corresponding record component is not supported");
      } else {
         String name = serializedName.value();
         String[] alternates = serializedName.alternate();
         if (alternates.length == 0) {
            return new RecordTypeAdapterFactory.ComponentNames(name, Set.of(name));
         } else {
            Set<String> deserializationNames = new LinkedHashSet<>();
            deserializationNames.add(name);

            for (String alternate : alternates) {
               if (!deserializationNames.add(alternate)) {
                  throw new RecordTypeAdapterException("Duplicate property name '" + alternate + "' for " + getComponentDisplayString(component));
               }
            }

            return new RecordTypeAdapterFactory.ComponentNames(name, deserializationNames);
         }
      }
   }

   private static boolean needsRuntimeTypeTypeAdapter(Type type) {
      if (!(type instanceof Class<?> c)) {
         if (type instanceof ParameterizedType parameterizedType) {
            return needsRuntimeTypeTypeAdapter(parameterizedType.getRawType());
         } else {
            return type instanceof GenericArrayType arrayType ? needsRuntimeTypeTypeAdapter(arrayType.getGenericComponentType()) : true;
         }
      } else {
         return !c.isPrimitive() && !Modifier.isFinal(c.getModifiers());
      }
   }

   private TypeAdapter<?> getAdapter(RecordComponent component, Type componentType, Gson gson) throws RecordTypeAdapterException {
      TypeToken<?> componentTypeToken = TypeToken.get(componentType);
      Field componentField = getComponentField(component);
      List<Class<? extends Annotation>> unsupportedFieldAnnotations = UNSUPPORTED_FIELD_ANNOTATIONS.stream()
         .filter(componentField::isAnnotationPresent)
         .toList();
      if (!unsupportedFieldAnnotations.isEmpty()) {
         String annotationsList = unsupportedFieldAnnotations.stream().map(c -> "@" + c.getSimpleName()).collect(Collectors.joining(", "));
         throw new RecordTypeAdapterException("Unsupported annotations on component " + getComponentDisplayString(component) + ": " + annotationsList);
      } else {
         JsonAdapter jsonAdapterAnnotation = componentField.getAnnotation(JsonAdapter.class);
         if (jsonAdapterAnnotation == null) {
            TypeAdapter<?> adapter = gson.getAdapter(componentTypeToken);
            return (TypeAdapter<?>)(this.serializeRuntimeComponentTypes && needsRuntimeTypeTypeAdapter(componentType)
               ? new RuntimeTypeTypeAdapter(gson, adapter)
               : adapter);
         } else {
            Class<?> adapterType = jsonAdapterAnnotation.value();
            JsonAdapterCreator usedAdapterCreator = null;
            Object adapter = null;

            for (JsonAdapterCreator adapterCreator : this.jsonAdapterCreators) {
               Optional<Object> optAdapter;
               try {
                  optAdapter = adapterCreator.create(adapterType);
               } catch (JsonAdapterCreator.AdapterCreationException var16) {
                  throw new RecordTypeAdapterException(
                     "Creator " + adapterCreator + " failed creating instance of adapter " + adapterType + " for " + getComponentDisplayString(component),
                     var16
                  );
               }

               if (optAdapter.isPresent()) {
                  adapter = optAdapter.get();
                  usedAdapterCreator = adapterCreator;
                  break;
               }
            }

            if (usedAdapterCreator == null) {
               String creatorsString = this.jsonAdapterCreators.stream().map(Object::toString).collect(Collectors.joining(", "));
               throw new RecordTypeAdapterException(
                  "None of the creators can create an instance of adapter "
                     + adapterType
                     + " for "
                     + getComponentDisplayString(component)
                     + "; registered creators: "
                     + creatorsString
               );
            } else {
               if (!(adapter instanceof TypeAdapter<?> typeAdapter)) {
                  if (adapter instanceof TypeAdapterFactory factory) {
                     typeAdapter = factory.create(gson, componentTypeToken);
                     if (typeAdapter == null) {
                        throw new RecordTypeAdapterException(
                           "Factory "
                              + factory
                              + " of type "
                              + factory.getClass().getName()
                              + " does not support type "
                              + componentTypeToken
                              + " of component "
                              + getComponentDisplayString(component)
                        );
                     }
                  } else {
                     if (!(adapter instanceof JsonSerializer) && !(adapter instanceof JsonDeserializer)) {
                        throw new RecordTypeAdapterException(
                           "Adapter "
                              + adapter
                              + " of type "
                              + adapter.getClass().getName()
                              + " created by "
                              + usedAdapterCreator
                              + " for "
                              + getComponentDisplayString(component)
                              + " is not supported"
                        );
                     }

                     JsonSerializer<Object> serializer = adapter instanceof JsonSerializer ? (JsonSerializer)adapter : null;
                     JsonDeserializer<Object> deserializer = adapter instanceof JsonDeserializer ? (JsonDeserializer)adapter : null;
                     TypeAdapter<?> r = new TreeTypeAdapter(serializer, deserializer, gson, componentTypeToken);
                     typeAdapter = r;
                  }
               }

               return jsonAdapterAnnotation.nullSafe() ? typeAdapter.nullSafe() : typeAdapter;
            }
         }
      }
   }

   private static String getComponentDisplayString(RecordComponent component) {
      return component.getDeclaringRecord().getName() + "." + component.getName();
   }

   public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) throws RecordTypeAdapterException {
      final Class<?> rawType = type.getRawType();
      if (!rawType.isRecord()) {
         return null;
      } else {
         final RecordComponent[] components = rawType.getRecordComponents();
         final Constructor<?> constructor = getCanonicalConstructor(rawType, components);
         Type[] componentTypes = new Type[components.length];
         final Method[] accessors = new Method[components.length];
         final String[] componentSerializationNames = new String[components.length];
         final Map<String, Integer> componentDeserializationNames = new HashMap<>();
         final TypeAdapter<?>[] componentAdapters = new TypeAdapter[components.length];

         for (int i = 0; i < components.length; i++) {
            RecordComponent component = components[i];
            componentTypes[i] = component.getGenericType();
            Method accessor = component.getAccessor();

            try {
               accessor.setAccessible(true);
            } catch (InaccessibleObjectException var18) {
               throw new RecordTypeAdapterException(
                  "Cannot access accessor method for "
                     + getComponentDisplayString(component)
                     + "; either change the visibility of the record class to `public` or open it to this library",
                  var18
               );
            }

            accessors[i] = accessor;
            RecordTypeAdapterFactory.ComponentNames componentNames = this.getComponentNames(component);
            String serializationName = componentNames.serializationName;

            for (int j = 0; j < i; j++) {
               if (componentSerializationNames[j].equals(serializationName)) {
                  throw new RecordTypeAdapterException(
                     "Property name '" + serializationName + "' for " + getComponentDisplayString(component) + " clashes with name of other component"
                  );
               }
            }

            componentSerializationNames[i] = serializationName;

            for (String deserializeName : componentNames.deserializationNames) {
               if (componentDeserializationNames.put(deserializeName, i) != null) {
                  throw new RecordTypeAdapterException(
                     "Property name '" + deserializeName + "' for " + getComponentDisplayString(component) + " clashes with name of other component"
                  );
               }
            }
         }

         componentTypes = ComponentTypeHelper.resolveComponentTypes(type, componentTypes);

         for (int i = 0; i < components.length; i++) {
            componentAdapters[i] = this.getAdapter(components[i], componentTypes[i], gson);
         }

         return new TypeAdapter<T>() {
            public void write(JsonWriter out, T value) throws IOException {
               if (value == null) {
                  out.nullValue();
               } else {
                  out.beginObject();

                  for (int i = 0; i < accessors.length; i++) {
                     Object componentValue;
                     try {
                        componentValue = accessors[i].invoke(value);
                     } catch (IllegalArgumentException | NullPointerException | IllegalAccessException var6) {
                        throw new JsonParseException("Failed getting component value", var6);
                     } catch (InvocationTargetException var7) {
                        throw new JsonParseException("Failed getting component value", var7.getCause());
                     }

                     out.name(componentSerializationNames[i]);
                     TypeAdapter<Object> adapter = (TypeAdapter<Object>)componentAdapters[i];
                     adapter.write(out, componentValue);
                  }

                  out.endObject();
               }
            }

            public T read(JsonReader in) throws IOException {
               if (in.peek() == JsonToken.NULL) {
                  in.skipValue();
                  return null;
               } else {
                  Object[] values = new Object[components.length];
                  boolean[] hasValue = new boolean[values.length];
                  in.beginObject();

                  while (in.hasNext()) {
                     String name = in.nextName();
                     Integer i = componentDeserializationNames.get(name);
                     if (i == null) {
                        if (!RecordTypeAdapterFactory.this.allowUnknownProperties) {
                           throw new JsonParseException("Unknown property '" + name + "' for " + rawType + " at JSON path " + in.getPath());
                        }

                        in.skipValue();
                     } else {
                        RecordComponent component = components[i];
                        if (!RecordTypeAdapterFactory.this.allowDuplicateComponentValues && hasValue[i]) {
                           throw new JsonParseException(
                              "Duplicate value for "
                                 + RecordTypeAdapterFactory.getComponentDisplayString(component)
                                 + " provided by property '"
                                 + name
                                 + "' at JSON path "
                                 + in.getPath()
                           );
                        }

                        Class<?> componentType = component.getType();
                        boolean isPrimitive = componentType.isPrimitive();
                        if (!RecordTypeAdapterFactory.this.allowJsonNullForPrimitives && isPrimitive && in.peek() == JsonToken.NULL) {
                           throw new JsonParseException(
                              "JSON null is not allowed for primitive "
                                 + RecordTypeAdapterFactory.getComponentDisplayString(component)
                                 + " provided by property '"
                                 + name
                                 + "' at JSON path "
                                 + in.getPath()
                           );
                        }

                        Object value = componentAdapters[i].read(in);
                        if (isPrimitive && value == null) {
                           value = RecordTypeAdapterFactory.getPrimitiveDefaultValue(componentType);
                        }

                        values[i] = value;
                        hasValue[i] = true;
                     }
                  }

                  for (int i = 0; i < components.length; i++) {
                     if (!hasValue[i]) {
                        if (!RecordTypeAdapterFactory.this.allowMissingComponentValues) {
                           throw new JsonParseException(
                              "Missing value for "
                                 + RecordTypeAdapterFactory.getComponentDisplayString(components[i])
                                 + "; last property is at JSON path "
                                 + in.getPath()
                           );
                        }

                        Class<?> componentTypex = components[i].getType();
                        if (componentTypex.isPrimitive()) {
                           values[i] = RecordTypeAdapterFactory.getPrimitiveDefaultValue(componentTypex);
                        }
                     }
                  }

                  in.endObject();

                  try {
                     return (T)constructor.newInstance(values);
                  } catch (IllegalAccessException | IllegalArgumentException | InstantiationException var10) {
                     throw new JsonParseException("Failed creating record instance for " + rawType, var10);
                  } catch (InvocationTargetException var11) {
                     throw new JsonParseException("Failed creating record instance for " + rawType, var11.getCause());
                  }
               }
            }
         };
      }
   }

   private static Constructor<?> getCanonicalConstructor(Class<?> recordType, RecordComponent[] components) throws RecordTypeAdapterException {
      Class<?>[] types = new Class[components.length];

      for (int i = 0; i < components.length; i++) {
         types[i] = components[i].getType();
      }

      Constructor<?> constructor;
      try {
         constructor = recordType.getDeclaredConstructor(types);
      } catch (NoSuchMethodException var6) {
         throw new RecordTypeAdapterException("Unexpected: Failed finding canonical constructor for " + recordType, var6);
      }

      try {
         constructor.setAccessible(true);
         return constructor;
      } catch (InaccessibleObjectException var5) {
         throw new RecordTypeAdapterException(
            "Cannot access canonical constructor of "
               + recordType
               + "; either change the visibility of the record class to `public` or open it to this library",
            var5
         );
      }
   }

   private static Object getPrimitiveDefaultValue(Class<?> c) {
      if (c == byte.class) {
         return DEFAULT_BYTE;
      } else if (c == short.class) {
         return DEFAULT_SHORT;
      } else if (c == int.class) {
         return DEFAULT_INT;
      } else if (c == long.class) {
         return DEFAULT_LONG;
      } else if (c == float.class) {
         return DEFAULT_FLOAT;
      } else if (c == double.class) {
         return DEFAULT_DOUBLE;
      } else if (c == boolean.class) {
         return Boolean.FALSE;
      } else if (c == char.class) {
         return DEFAULT_CHAR;
      } else {
         throw new AssertionError("Not primitive: " + c);
      }
   }

   public static class Builder {
      private boolean serializeRuntimeComponentTypes = false;
      private boolean allowMissingComponentValues = false;
      private boolean allowUnknownProperties = true;
      private boolean allowDuplicateComponentValues = false;
      private boolean allowJsonNullForPrimitives = false;
      private RecordComponentNamingStrategy namingStrategy = RecordTypeAdapterFactory.DEFAULT_NAMING_STRATEGY;
      private final List<JsonAdapterCreator> jsonAdapterCreators = new ArrayList<>();

      private Builder() {
         this.jsonAdapterCreators.add(RecordTypeAdapterFactory.DEFAULT_JSON_ADAPTER_CREATOR);
      }

      public RecordTypeAdapterFactory.Builder serializeRuntimeComponentTypes() {
         this.serializeRuntimeComponentTypes = true;
         return this;
      }

      public RecordTypeAdapterFactory.Builder allowMissingComponentValues() {
         this.allowMissingComponentValues = true;
         return this;
      }

      public RecordTypeAdapterFactory.Builder disallowUnknownProperties() {
         this.allowUnknownProperties = false;
         return this;
      }

      public RecordTypeAdapterFactory.Builder allowDuplicateComponentValues() {
         this.allowDuplicateComponentValues = true;
         return this;
      }

      public RecordTypeAdapterFactory.Builder allowJsonNullForPrimitiveComponents() {
         this.allowJsonNullForPrimitives = true;
         return this;
      }

      public RecordTypeAdapterFactory.Builder withComponentNamingStrategy(RecordComponentNamingStrategy namingStrategy) {
         this.namingStrategy = Objects.requireNonNull(namingStrategy);
         return this;
      }

      public RecordTypeAdapterFactory.Builder registerJsonAdapterCreator(JsonAdapterCreator jsonAdapterCreator) {
         this.jsonAdapterCreators.add(Objects.requireNonNull(jsonAdapterCreator));
         return this;
      }

      public RecordTypeAdapterFactory create() {
         List<JsonAdapterCreator> jsonAdapterCreators = new ArrayList<>(this.jsonAdapterCreators);
         Collections.reverse(jsonAdapterCreators);
         return new RecordTypeAdapterFactory(
            this.serializeRuntimeComponentTypes,
            this.allowMissingComponentValues,
            this.allowUnknownProperties,
            this.allowDuplicateComponentValues,
            this.allowJsonNullForPrimitives,
            this.namingStrategy,
            jsonAdapterCreators
         );
      }
   }

   private static record ComponentNames(String serializationName, Set<String> deserializationNames) {
   }
}
