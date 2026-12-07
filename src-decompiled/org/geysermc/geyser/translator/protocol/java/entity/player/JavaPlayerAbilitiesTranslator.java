package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerAbilitiesPacket;

@Translator(
   packet = ClientboundPlayerAbilitiesPacket.class
)
public class JavaPlayerAbilitiesTranslator extends PacketTranslator<ClientboundPlayerAbilitiesPacket> {
   public void translate(GeyserSession session, ClientboundPlayerAbilitiesPacket packet) {
      session.setCanFly(packet.isCanFly());
      session.setFlying(packet.isFlying());
      session.setInstabuild(packet.isCreative());
      session.setFlySpeed(packet.getFlySpeed());
      session.setWalkSpeed(packet.getWalkSpeed());
      session.sendAdventureSettings();
   }
}
