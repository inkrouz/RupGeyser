package org.geysermc.geyser.platform.spigot;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.protocol.data.DefaultComponentSerializer;

public final class PaperAdventure {
   private static final MethodHandle NATIVE_GSON_COMPONENT_SERIALIZER_DESERIALIZE_METHOD_BOUND;
   private static final Method SEND_MESSAGE_COMPONENT;

   @Nullable
   public static Object toNativeComponent(final Component component) {
      if (NATIVE_GSON_COMPONENT_SERIALIZER_DESERIALIZE_METHOD_BOUND == null) {
         GeyserImpl.getInstance().getLogger().error("Illegal state where Component serialization was called when it wasn't available!");
         return null;
      } else {
         try {
            return (Object)NATIVE_GSON_COMPONENT_SERIALIZER_DESERIALIZE_METHOD_BOUND.invoke((String)DefaultComponentSerializer.get().serialize(component));
         } catch (Throwable var2) {
            GeyserImpl.getInstance().getLogger().error("Failed to create native Component message", var2);
            return null;
         }
      }
   }

   public static void sendMessage(final CommandSender sender, final Component component) {
      if (SEND_MESSAGE_COMPONENT == null) {
         GeyserImpl.getInstance().getLogger().error("Illegal state where Component sendMessage was called when it wasn't available!");
      } else {
         Object nativeComponent = toNativeComponent(component);
         if (nativeComponent != null) {
            try {
               SEND_MESSAGE_COMPONENT.invoke(sender, nativeComponent);
            } catch (IllegalAccessException | InvocationTargetException var4) {
               GeyserImpl.getInstance().getLogger().error("Failed to send native Component message", var4);
            }
         }
      }
   }

   public static boolean canSendMessageUsingComponent() {
      return SEND_MESSAGE_COMPONENT != null;
   }

   @Nullable
   private static Class<?> findClass(final String className) {
      try {
         return Class.forName(className);
      } catch (ClassNotFoundException var2) {
         return null;
      }
   }

   private PaperAdventure() {
   }

   static {
      Lookup lookup = MethodHandles.lookup();
      MethodHandle nativeGsonComponentSerializerDeserializeMethodBound = null;
      Class<?> nativeGsonComponentSerializerClass = findClass(
         String.join(".", "net", "kyori", "adventure", "text", "serializer", "gson", "GsonComponentSerializer")
      );
      Class<?> nativeGsonComponentSerializerImplClass = findClass(
         String.join(".", "net", "kyori", "adventure", "text", "serializer", "gson", "GsonComponentSerializerImpl")
      );
      if (nativeGsonComponentSerializerClass != null && nativeGsonComponentSerializerImplClass != null) {
         MethodHandle nativeGsonComponentSerializerGsonGetter = null;

         try {
            nativeGsonComponentSerializerGsonGetter = lookup.findStatic(
               nativeGsonComponentSerializerClass, "gson", MethodType.methodType(nativeGsonComponentSerializerClass)
            );
         } catch (IllegalAccessException | NoSuchMethodException var9) {
         }

         MethodHandle nativeGsonComponentSerializerDeserializeMethod = null;

         try {
            Method method = nativeGsonComponentSerializerImplClass.getDeclaredMethod("deserialize", String.class);
            method.setAccessible(true);
            nativeGsonComponentSerializerDeserializeMethod = lookup.unreflect(method);
         } catch (IllegalAccessException | NoSuchMethodException var8) {
         }

         if (nativeGsonComponentSerializerGsonGetter != null && nativeGsonComponentSerializerDeserializeMethod != null) {
            try {
               nativeGsonComponentSerializerDeserializeMethodBound = nativeGsonComponentSerializerDeserializeMethod.bindTo(
                  (Object)nativeGsonComponentSerializerGsonGetter.invoke()
               );
            } catch (Throwable var7) {
               GeyserImpl.getInstance().getLogger().error("Failed to access native GsonComponentSerializer", var7);
            }
         }
      }

      NATIVE_GSON_COMPONENT_SERIALIZER_DESERIALIZE_METHOD_BOUND = nativeGsonComponentSerializerDeserializeMethodBound;
      Method playerComponentSendMessage = null;
      Class<?> nativeComponentClass = findClass(String.join(".", "net", "kyori", "adventure", "text", "Component"));
      if (nativeComponentClass != null) {
         try {
            playerComponentSendMessage = CommandSender.class.getMethod("sendMessage", nativeComponentClass);
         } catch (NoSuchMethodException var10) {
            if (GeyserImpl.getInstance().getLogger().isDebug()) {
               var10.printStackTrace();
            }
         }
      }

      SEND_MESSAGE_COMPONENT = playerComponentSendMessage;
   }
}
