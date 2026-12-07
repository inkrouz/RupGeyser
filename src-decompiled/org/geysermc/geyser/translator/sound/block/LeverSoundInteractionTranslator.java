package org.geysermc.geyser.translator.sound.block;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.sound.BlockSoundInteractionTranslator;
import org.geysermc.geyser.translator.sound.SoundTranslator;

@SoundTranslator(
   blocks = {"lever"}
)
public class LeverSoundInteractionTranslator implements BlockSoundInteractionTranslator {
   public void translate(GeyserSession session, Vector3f position, BlockState state) {
      LevelEventPacket levelEventPacket = new LevelEventPacket();
      levelEventPacket.setPosition(position);
      levelEventPacket.setType(LevelEvent.SOUND_CLICK);
      levelEventPacket.setData(state.getValue(Properties.POWERED) ? 600 : 500);
      session.sendUpstreamPacket(levelEventPacket);
   }
}
