package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.ToggleCrafterSlotRequestPacket;
import org.geysermc.geyser.inventory.CrafterContainer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerSlotStateChangedPacket;

@Translator(
   packet = ToggleCrafterSlotRequestPacket.class
)
public class BedrockToggleCrafterSlotRequestTranslator extends PacketTranslator<ToggleCrafterSlotRequestPacket> {
   public void translate(GeyserSession session, ToggleCrafterSlotRequestPacket packet) {
      if (session.getOpenInventory() instanceof CrafterContainer container) {
         session.sendDownstreamGamePacket(new ServerboundContainerSlotStateChangedPacket(packet.getSlot(), container.getJavaId(), !packet.isDisabled()));
      }
   }
}
