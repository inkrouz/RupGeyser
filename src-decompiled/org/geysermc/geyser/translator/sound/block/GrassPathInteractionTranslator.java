package org.geysermc.geyser.translator.sound.block;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.sound.BlockSoundInteractionTranslator;
import org.geysermc.geyser.translator.sound.SoundTranslator;

@SoundTranslator(
   blocks = {"grass_path"},
   items = {"shovel"},
   ignoreSneakingWhileHolding = true
)
public class GrassPathInteractionTranslator implements BlockSoundInteractionTranslator {
   public void translate(GeyserSession session, Vector3f position, BlockState state) {
      LevelSoundEventPacket levelSoundEventPacket = new LevelSoundEventPacket();
      levelSoundEventPacket.setPosition(position);
      levelSoundEventPacket.setBabySound(false);
      levelSoundEventPacket.setRelativeVolumeDisabled(false);
      levelSoundEventPacket.setIdentifier(":");
      levelSoundEventPacket.setSound(SoundEvent.ITEM_USE_ON);
      levelSoundEventPacket.setExtraData(session.getBlockMappings().getBedrockBlockId(state.javaId()));
      session.sendUpstreamPacket(levelSoundEventPacket);
   }
}
