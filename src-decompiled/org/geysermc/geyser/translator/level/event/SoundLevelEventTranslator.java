package org.geysermc.geyser.translator.level.event;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEventType;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;

public record SoundLevelEventTranslator(LevelEventType levelEventType, int data) implements LevelEventTranslator {
   @Override
   public void translate(GeyserSession session, ClientboundLevelEventPacket packet) {
      LevelEventPacket eventPacket = new LevelEventPacket();
      eventPacket.setType(this.levelEventType);
      eventPacket.setData(this.data);
      eventPacket.setPosition(
         Vector3f.from((float)packet.getPosition().getX(), (float)packet.getPosition().getY(), (float)packet.getPosition().getZ()).add(0.5F, 0.5F, 0.5F)
      );
      session.sendUpstreamPacket(eventPacket);
   }
}
