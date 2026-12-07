package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.Locale;
import java.util.Properties;
import java.util.StringJoiner;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.GenericTypeReflector;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.TypeSerializer;

final class InterfaceTypeSerializer implements TypeSerializer<Object> {
   public static final InterfaceTypeSerializer INSTANCE = new InterfaceTypeSerializer();
   private final Properties interfaceMappings = new Properties();

   public static boolean applicable(final AnnotatedType type) {
      return type.isAnnotationPresent(ConfigSerializable.class) && GenericTypeReflector.erase(type.getType()).isInterface();
   }

   private InterfaceTypeSerializer() {
      URL mappingsUrl = this.getClass()
         .getClassLoader()
         .getResource("org/geysermc/geyser/platform/spigot/shaded/org/spongepowered/configurate/interfaces/interface_mappings.properties");
      if (mappingsUrl != null) {
         try {
            InputStream stream = mappingsUrl.openStream();

            try {
               this.interfaceMappings.load(stream);
            } catch (Throwable var6) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (IOException var7) {
            throw new RuntimeException("Could not load interface mappings!", var7);
         }
      }
   }

   @Override
   public Object deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
      String canonicalName = GenericTypeReflector.erase(type).getTypeName();
      String typeImpl = this.interfaceMappings.getProperty(canonicalName);
      if (typeImpl == null) {
         throw new SerializationException(
            String.format(Locale.ROOT, "No mapping found for type %s. Available mappings: %s", canonicalName, this.availableMappings())
         );
      } else {
         Class<?> implClass;
         try {
            implClass = Class.forName(typeImpl, true, GenericTypeReflector.erase(type).getClassLoader());
         } catch (ClassNotFoundException var7) {
            throw new SerializationException(String.format(Locale.ROOT, "Could not find implementation class %s for type %s!", typeImpl, canonicalName));
         }

         TypeSerializer<?> serializer = node.options().serializers().get(implClass);
         if (serializer == null) {
            throw new SerializationException("No serializer found for implementation class " + implClass);
         } else {
            return serializer.deserialize(implClass, node);
         }
      }
   }

   @Override
   public void serialize(final Type type, final Object obj, final ConfigurationNode node) throws SerializationException {
      if (obj == null) {
         node.set(null);
      } else {
         TypeSerializer serializer = node.options().serializers().get(obj.getClass());
         if (serializer == null) {
            throw new SerializationException("No serializer found for implementation class " + obj.getClass());
         } else {
            serializer.serialize(obj.getClass(), obj, node);
         }
      }
   }

   private String availableMappings() {
      StringJoiner joiner = new StringJoiner(", ");
      this.interfaceMappings.keySet().forEach(key -> joiner.add((CharSequence)key));
      return joiner.toString();
   }
}
