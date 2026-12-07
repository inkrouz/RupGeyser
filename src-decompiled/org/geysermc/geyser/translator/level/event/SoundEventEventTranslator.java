package org.geysermc.geyser.translator.level.event;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;

public record SoundEventEventTranslator(SoundEvent soundEvent, String identifier, int extraData) implements LevelEventTranslator {
   @Override
   public void translate(GeyserSession session, ClientboundLevelEventPacket packet) {
      LevelSoundEventPacket levelSoundEvent = new LevelSoundEventPacket();
      levelSoundEvent.setSound(this.soundEvent);
      levelSoundEvent.setIdentifier(this.identifier);
      levelSoundEvent.setExtraData(this.extraData);
      levelSoundEvent.setRelativeVolumeDisabled(packet.isBroadcast());
      levelSoundEvent.setPosition(
         Vector3f.from((float)packet.getPosition().getX() + 0.5F, (float)packet.getPosition().getY() + 0.5F, (float)packet.getPosition().getZ() + 0.5F)
      );
      levelSoundEvent.setBabySound(false);
      session.sendUpstreamPacket(levelSoundEvent);
   }
}
