package org.geysermc.geyser.platform.spigot;

import com.viaversion.viaversion.api.Via;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.bukkit.Bukkit;
import org.bukkit.UnsafeValues;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.text.GeyserLocale;

public final class GeyserSpigotVersionChecker {
   private static final String VIAVERSION_DOWNLOAD_URL = "https://ci.viaversion.com/job/ViaVersion/";

   public static void checkForSupportedProtocol(GeyserLogger logger, boolean viaversion) {
      if (viaversion) {
         checkViaVersionSupportedVersions(logger);
      } else {
         try {
            UnsafeValues.class.getMethod("getProtocolVersion");
            if (Bukkit.getUnsafe().getProtocolVersion() != GameProtocol.getJavaProtocolVersion()) {
               sendOutdatedMessage(logger);
            }
         } catch (NoSuchMethodException var12) {
            Class<?> sharedConstants;
            try {
               sharedConstants = Class.forName("net.minecraft.SharedConstants");
            } catch (ClassNotFoundException var10) {
               String prefix = Bukkit.getServer().getClass().getPackage().getName().replace("org.bukkit.craftbukkit", "net.minecraft.server");

               try {
                  sharedConstants = Class.forName(prefix + ".SharedConstants");
               } catch (ClassNotFoundException var9) {
                  sendOutdatedMessage(logger);
                  return;
               }
            }

            for (Method method : sharedConstants.getMethods()) {
               if (method.getReturnType() == int.class && Modifier.isStatic(method.getModifiers())) {
                  int protocolVersion;
                  try {
                     protocolVersion = (Integer)method.invoke(null);
                  } catch (InvocationTargetException | IllegalAccessException var11) {
                     logger.warning("Could not determine server version! This is safe to ignore, but please report to the developers: " + var11.getMessage());
                     if (logger.isDebug()) {
                        var11.printStackTrace();
                     }

                     return;
                  }

                  if (protocolVersion != GameProtocol.getJavaProtocolVersion()) {
                     sendOutdatedMessage(logger);
                  }

                  return;
               }
            }

            sendOutdatedMessage(logger);
         }
      }
   }

   private static void checkViaVersionSupportedVersions(GeyserLogger logger) {
      Via.getPlatform().runSync(() -> {
         if (!Via.getAPI().getSupportedVersions().contains(Integer.valueOf(GameProtocol.getJavaProtocolVersion()))) {
            if (Via.getAPI().getFullSupportedVersions().contains(Integer.valueOf(GameProtocol.getJavaProtocolVersion()))) {
               logger.warning(GeyserLocale.getLocaleStringLog("geyser.bootstrap.viaversion.blocked", GameProtocol.getAllSupportedJavaVersions()));
            } else {
               sendOutdatedViaVersionMessage(logger);
            }
         }
      });
   }

   public static void sendOutdatedViaVersionMessage(GeyserLogger logger) {
      logger.warning(GeyserLocale.getLocaleStringLog("geyser.bootstrap.viaversion.too_old", "https://ci.viaversion.com/job/ViaVersion/"));
   }

   private static void sendOutdatedMessage(GeyserLogger logger) {
      logger.warning(
         GeyserLocale.getLocaleStringLog(
            "geyser.bootstrap.no_supported_protocol", GameProtocol.getAllSupportedJavaVersions(), "https://ci.viaversion.com/job/ViaVersion/"
         )
      );
   }

   private GeyserSpigotVersionChecker() {
   }
}
