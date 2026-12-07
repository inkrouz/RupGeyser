package org.geysermc.geyser.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Type;
import java.net.InetAddress;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Processor;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.serialize.SerializationException;

public class AsteriskSerializer implements JsonSerializer<String> {
   public static final String[] NON_SENSITIVE_ADDRESSES = new String[]{"", "0.0.0.0", "localhost", "127.0.0.1", "auto", "unknown"};
   public static boolean showSensitive = false;
   public static Processor.Factory<AsteriskSerializer.Asterisk, String> CONFIGURATE_SERIALIZER = (data, fieldType) -> (value, destination) -> {
         if (!showSensitive && isSensitiveIp(value)) {
            try {
               destination.set("***");
            } catch (SerializationException var3) {
               throw new RuntimeException("Unable to censor IP address", var3);
            }
         }
      };
   public static Processor.Factory<AsteriskSerializer.Secret, String> CONFIGURATE_SECRET = (data, fieldType) -> (value, destination) -> {
         if (value != null && !value.isEmpty()) {
            try {
               destination.set("***");
            } catch (SerializationException var3) {
               throw new RuntimeException("Unable to censor a secret", var3);
            }
         }
      };

   public JsonElement serialize(String src, Type typeOfSrc, JsonSerializationContext context) {
      return !showSensitive && isSensitiveIp(src) ? new JsonPrimitive("***") : new JsonPrimitive(src);
   }

   private static boolean isSensitiveIp(String ip) {
      for (String address : NON_SENSITIVE_ADDRESSES) {
         if (address.equalsIgnoreCase(ip)) {
            return false;
         }
      }

      try {
         InetAddress addressx = InetAddress.getByName(ip);
         if (addressx.isSiteLocalAddress() || addressx.isLoopbackAddress()) {
            return false;
         }
      } catch (Exception var5) {
      }

      return true;
   }

   @Target({ElementType.FIELD, ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface Asterisk {
   }

   @Target({ElementType.FIELD, ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface Secret {
   }
}
