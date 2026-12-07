package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.cloudburstmc.protocol.bedrock.packet.PlayerHotbarPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHeldSlotPacket;

@Translator(
   packet = ClientboundSetHeldSlotPacket.class
)
public class JavaSetHeldSlotTranslator extends PacketTranslator<ClientboundSetHeldSlotPacket> {
   public void translate(GeyserSession session, ClientboundSetHeldSlotPacket packet) {
      PlayerHotbarPacket hotbarPacket = new PlayerHotbarPacket();
      hotbarPacket.setContainerId(0);
      hotbarPacket.setSelectedHotbarSlot(packet.getSlot());
      hotbarPacket.setSelectHotbarSlot(true);
      session.sendUpstreamPacket(hotbarPacket);
      session.getPlayerInventory().setHeldItemSlot(packet.getSlot());
   }
}
