package org.geysermc.geyser.platform.spigot;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.destroystokyo.paper.network.StatusClient;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import org.bukkit.Bukkit;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.ping.GeyserPingInfo;
import org.geysermc.geyser.ping.IGeyserPingPassthrough;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class GeyserPaperPingPassthrough implements IGeyserPingPassthrough {
   private static final Constructor<PaperServerListPingEvent> EVENT_CONSTRUCTOR = ReflectedNames.paperServerListPingEventConstructor();
   private static final boolean CHAT_PREVIEWS = EVENT_CONSTRUCTOR.getParameters()[2].getType() == boolean.class;
   private static final Method MOTD_COMPONENT_GETTER = ReflectedNames.motdGetter();
   private final GeyserSpigotLogger logger;

   public GeyserPaperPingPassthrough(GeyserSpigotLogger logger) {
      this.logger = logger;
   }

   @Nullable
   @Override
   public GeyserPingInfo getPingInformation(InetSocketAddress inetSocketAddress) {
      try {
         PaperServerListPingEvent event;
         if (CHAT_PREVIEWS) {
            event = EVENT_CONSTRUCTOR.newInstance(
               new GeyserPaperPingPassthrough.GeyserStatusClient(inetSocketAddress),
               MOTD_COMPONENT_GETTER.invoke(null),
               false,
               Bukkit.getOnlinePlayers().size(),
               Bukkit.getMaxPlayers(),
               Bukkit.getVersion(),
               GameProtocol.getJavaProtocolVersion(),
               null
            );
         } else {
            event = EVENT_CONSTRUCTOR.newInstance(
               new GeyserPaperPingPassthrough.GeyserStatusClient(inetSocketAddress),
               MOTD_COMPONENT_GETTER.invoke(null),
               Bukkit.getOnlinePlayers().size(),
               Bukkit.getMaxPlayers(),
               Bukkit.getVersion(),
               GameProtocol.getJavaProtocolVersion(),
               null
            );
         }

         Bukkit.getPluginManager().callEvent(event);
         if (event.isCancelled()) {
            return null;
         } else {
            GeyserPingInfo.Players players;
            if (event.shouldHidePlayers()) {
               players = new GeyserPingInfo.Players(1, 0);
            } else {
               players = new GeyserPingInfo.Players(event.getMaxPlayers(), event.getNumPlayers());
            }

            return new GeyserPingInfo(GsonComponentSerializer.gson().serialize(LegacyComponentSerializer.legacySection().deserialize(event.getMotd())), players);
         }
      } catch (LinkageError | Exception var4) {
         this.logger.debug("Error while getting Paper ping passthrough: " + var4);
         return null;
      }
   }

   private static record GeyserStatusClient(InetSocketAddress address) implements StatusClient {
      @NonNull
      public InetSocketAddress getAddress() {
         return this.address;
      }

      public int getProtocolVersion() {
         return GameProtocol.getJavaProtocolVersion();
      }

      @Nullable
      public InetSocketAddress getVirtualHost() {
         return null;
      }
   }
}
