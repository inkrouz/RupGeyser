package org.geysermc.geyser.translator.level.event;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;

public record PlaySoundEventTranslator(String name, float volume, boolean pitchSub, float pitchMul, float pitchAdd, boolean relative)
   implements LevelEventTranslator {
   @Override
   public void translate(GeyserSession session, ClientboundLevelEventPacket packet) {
      Random rand = ThreadLocalRandom.current();
      PlaySoundPacket playSoundPacket = new PlaySoundPacket();
      playSoundPacket.setSound(this.name);
      playSoundPacket.setPosition(!this.relative ? session.getPlayerEntity().bedrockPosition() : packet.getPosition().toFloat().add(0.5F, 0.5F, 0.5F));
      playSoundPacket.setVolume(this.volume);
      playSoundPacket.setPitch((this.pitchSub ? rand.nextFloat() - rand.nextFloat() : rand.nextFloat()) * this.pitchMul + this.pitchAdd);
      session.sendUpstreamPacket(playSoundPacket);
   }
}
