package org.geysermc.geyser.translator.protocol.bedrock.entity;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.geysermc.geyser.inventory.MerchantContainer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSelectTradePacket;

@Translator(
   packet = EntityEventPacket.class
)
public class BedrockEntityEventTranslator extends PacketTranslator<EntityEventPacket> {
   public void translate(GeyserSession session, EntityEventPacket packet) {
      switch (packet.getType()) {
         case EATING_ITEM:
            session.sendUpstreamPacket(packet);
            return;
         case COMPLETE_TRADE:
            ServerboundSelectTradePacket selectTradePacket = new ServerboundSelectTradePacket(packet.getData());
            session.sendDownstreamGamePacket(selectTradePacket);
            session.scheduleInEventLoop(() -> {
               if (session.getOpenInventory() instanceof MerchantContainer merchantInventory) {
                  merchantInventory.onTradeSelected(session, packet.getData());
               }
            }, 100L, TimeUnit.MILLISECONDS);
            return;
         default:
            session.getGeyser().getLogger().debug("Did not translate incoming EntityEventPacket: " + packet);
      }
   }
}
