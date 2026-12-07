package org.geysermc.geyser.platform.spigot;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.InetAddress;
import org.bukkit.Bukkit;
import org.bukkit.event.server.ServerListPingEvent;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class ReflectedNames {
   static boolean checkPaperPingEvent() {
      try {
         Class.forName("com.destroystokyo.paper.event.server.PaperServerListPingEvent");
         paperServerListPingEventConstructor();
         return true;
      } catch (Throwable var1) {
         return false;
      }
   }

   static boolean newSpigotPingConstructorExists() {
      return getConstructor(ServerListPingEvent.class, InetAddress.class, String.class, boolean.class, int.class, int.class) != null;
   }

   static Method motdGetter() {
      try {
         return Bukkit.class.getMethod("motd");
      } catch (Throwable var1) {
         throw new RuntimeException("Could not find component motd method! Please report this issue.", var1);
      }
   }

   static Constructor<PaperServerListPingEvent> paperServerListPingEventConstructor() {
      Constructor<?>[] constructors = PaperServerListPingEvent.class.getConstructors();

      for (Constructor<?> constructor : constructors) {
         if (constructor.getParameters()[1].getType() != String.class) {
            return (Constructor<PaperServerListPingEvent>)constructor;
         }
      }

      throw new IllegalStateException("Could not find component motd method!");
   }

   @Nullable
   private static <T> Constructor<T> getConstructor(Class<T> clazz, Class<?>... args) {
      try {
         return clazz.getConstructor(args);
      } catch (NoSuchMethodException var3) {
         return null;
      }
   }

   private ReflectedNames() {
   }
}
