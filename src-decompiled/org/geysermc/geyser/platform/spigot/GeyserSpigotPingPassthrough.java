package org.geysermc.geyser.platform.spigot;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.Iterator;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.util.CachedServerIcon;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.ping.GeyserPingInfo;
import org.geysermc.geyser.ping.IGeyserPingPassthrough;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class GeyserSpigotPingPassthrough implements IGeyserPingPassthrough {
   private final GeyserSpigotLogger logger;

   @Nullable
   @Override
   public GeyserPingInfo getPingInformation(InetSocketAddress inetSocketAddress) {
      try {
         ServerListPingEvent event = new GeyserSpigotPingPassthrough.GeyserPingEvent(
            inetSocketAddress.getAddress(), Bukkit.getMotd(), Bukkit.getOnlinePlayers().size(), Bukkit.getMaxPlayers()
         );
         Bukkit.getPluginManager().callEvent(event);
         return new GeyserPingInfo(
            GsonComponentSerializer.gson().serialize(LegacyComponentSerializer.legacySection().deserialize(event.getMotd())),
            event.getMaxPlayers(),
            event.getNumPlayers()
         );
      } catch (LinkageError | Exception var3) {
         this.logger.debug("Error while getting Bukkit ping passthrough: " + var3);
         return null;
      }
   }

   @Generated
   public GeyserSpigotPingPassthrough(final GeyserSpigotLogger logger) {
      this.logger = logger;
   }

   private static class GeyserPingEvent extends ServerListPingEvent {
      public GeyserPingEvent(InetAddress address, String motd, int numPlayers, int maxPlayers) {
         super("", address, motd, numPlayers, maxPlayers);
      }

      public void setServerIcon(CachedServerIcon icon) throws IllegalArgumentException, UnsupportedOperationException {
      }

      @NonNull
      public Iterator<Player> iterator() throws UnsupportedOperationException {
         return Collections.emptyIterator();
      }
   }
}
