package org.geysermc.geyser.session;

import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.event.type.SessionDisconnectEventImpl;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TextComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslatableComponent;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;

public final class SessionDisconnectListener {
   private SessionDisconnectListener() {
   }

   public static void onSessionDisconnect(SessionDisconnectEventImpl event) {
      Component disconnectReason = event.getReasonComponent();
      GeyserSession session = (GeyserSession)event.connection();
      String serverDisconnectMessage = MessageTranslator.convertMessage(disconnectReason, session.locale());
      if (testForOutdatedServer(disconnectReason)) {
         String locale = session.locale();
         PlatformType platform = session.getGeyser().platformType();
         String outdatedType = platform != PlatformType.BUNGEECORD && platform != PlatformType.VELOCITY && platform != PlatformType.VIAPROXY
            ? "geyser.network.remote.outdated.server"
            : "geyser.network.remote.outdated.proxy";
         event.disconnectReason(
            GeyserLocale.getPlayerLocaleString(outdatedType, locale, GameProtocol.getJavaVersions().getFirst())
               + "\n"
               + GeyserLocale.getPlayerLocaleString("geyser.network.remote.original_disconnect_message", locale, serverDisconnectMessage)
         );
      } else if (testForMissingProfilePublicKey(disconnectReason)) {
         event.disconnectReason(
            "Please set `enforce-secure-profile` to `false` in server.properties for Bedrock players to be able to connect.\n"
               + GeyserLocale.getPlayerLocaleString("geyser.network.remote.original_disconnect_message", session.locale(), serverDisconnectMessage)
         );
      }
   }

   private static boolean testForOutdatedServer(Component disconnectReason) {
      if (disconnectReason instanceof TranslatableComponent component) {
         String key = component.key();
         return "multiplayer.disconnect.incompatible".equals(key)
            || "multiplayer.disconnect.outdated_client".equals(key)
            || "multiplayer.disconnect.outdated_server".equals(key)
            || key.startsWith("Outdated server!");
      } else {
         if (disconnectReason instanceof TextComponent component) {
            if (component.content().startsWith("Outdated server!")) {
               return true;
            }

            for (Component value : component.children()) {
               if (value instanceof TextComponent child && child.content().startsWith("Outdated server!")) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static boolean testForMissingProfilePublicKey(Component disconnectReason) {
      if (disconnectReason instanceof TranslatableComponent component && "multiplayer.disconnect.missing_public_key".equals(component.key())) {
         return true;
      }

      return false;
   }
}
