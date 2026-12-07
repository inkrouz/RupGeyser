package org.geysermc.geyser.translator.protocol.java.entity.player;

import org.cloudburstmc.protocol.bedrock.packet.DeathInfoPacket;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerCombatKillPacket;

@Translator(
   packet = ClientboundPlayerCombatKillPacket.class
)
public class JavaPlayerCombatKillTranslator extends PacketTranslator<ClientboundPlayerCombatKillPacket> {
   public void translate(GeyserSession session, ClientboundPlayerCombatKillPacket packet) {
      if (packet.getPlayerId() == session.getPlayerEntity().getEntityId()) {
         Component deathMessage = packet.getMessage();
         DeathInfoPacket deathInfoPacket = new DeathInfoPacket();
         deathInfoPacket.setCauseAttackName(MessageTranslator.convertMessage(deathMessage, session.locale()).replace("%", "%%"));
         session.sendUpstreamPacket(deathInfoPacket);
      }
   }
}
