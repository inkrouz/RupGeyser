package org.geysermc.geyser.translator.protocol.bedrock.world;

import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.CooldownUtils;

@Translator(
   packet = LevelSoundEventPacket.class
)
public class BedrockLevelSoundEventTranslator extends PacketTranslator<LevelSoundEventPacket> {
   public void translate(GeyserSession session, LevelSoundEventPacket packet) {
      session.sendUpstreamPacket(packet);
      if (packet.getSound() == SoundEvent.ATTACK_NODAMAGE || packet.getSound() == SoundEvent.ATTACK || packet.getSound() == SoundEvent.ATTACK_STRONG) {
         CooldownUtils.setCooldownHitTime(session);
      }
   }
}
