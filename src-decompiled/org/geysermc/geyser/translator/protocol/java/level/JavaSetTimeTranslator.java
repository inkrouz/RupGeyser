package org.geysermc.geyser.translator.protocol.java.level;

import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistry;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.level.ClockNetworkState;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSetTimePacket;

@Translator(
   packet = ClientboundSetTimePacket.class
)
public class JavaSetTimeTranslator extends PacketTranslator<ClientboundSetTimePacket> {
   public void translate(GeyserSession session, ClientboundSetTimePacket packet) {
      session.setGameTicks(packet.getGameTime());
      ClockNetworkState defaultClockState = packet.getClockUpdates().get(defaultClockId(session));
      if (defaultClockState != null) {
         session.setTimeTicks(defaultClockState.totalTicks(), defaultClockState.partialTick());
         session.setClockRate(defaultClockState.rate());
      }
   }

   private static int defaultClockId(GeyserSession session) {
      Key defaultClock = session.getDimensionType().defaultClock();
      if (defaultClock != null) {
         return JavaRegistries.WORLD_CLOCK.networkId(session, defaultClock);
      } else {
         JavaRegistry<?> clockRegistry = session.getRegistryCache().registry(JavaRegistries.WORLD_CLOCK);
         return clockRegistry.entries().size() == 1 ? clockRegistry.entries().getFirst().id() : -1;
      }
   }
}
