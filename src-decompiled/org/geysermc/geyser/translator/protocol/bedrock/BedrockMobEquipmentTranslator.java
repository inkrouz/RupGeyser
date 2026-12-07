package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;

@Translator(
   packet = MobEquipmentPacket.class
)
public class BedrockMobEquipmentTranslator extends PacketTranslator<MobEquipmentPacket> {
   public void translate(GeyserSession session, MobEquipmentPacket packet) {
      if (packet.getContainerId() == 0) {
         session.switchHeldSlot(packet.getHotbarSlot());
      }
   }
}
