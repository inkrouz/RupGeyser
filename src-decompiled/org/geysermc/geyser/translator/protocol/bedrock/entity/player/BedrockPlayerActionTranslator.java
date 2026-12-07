package org.geysermc.geyser.translator.protocol.bedrock.entity.player;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerActionPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket.Status;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PlayerState;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundPlayerCommandPacket;

@Translator(
   packet = PlayerActionPacket.class
)
public class BedrockPlayerActionTranslator extends PacketTranslator<PlayerActionPacket> {
   public void translate(GeyserSession session, PlayerActionPacket packet) {
      switch (packet.getAction()) {
         case RESPAWN: {
            SessionPlayerEntity entity = session.getPlayerEntity();
            EntityEventPacket eventPacket = new EntityEventPacket();
            eventPacket.setRuntimeEntityId(entity.geyserId());
            eventPacket.setType(EntityEventType.RESPAWN);
            eventPacket.setData(0);
            session.sendUpstreamPacket(eventPacket);
            UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
            attributesPacket.setRuntimeEntityId(entity.geyserId());
            attributesPacket.getAttributes().addAll(entity.getAttributes().values());
            session.sendUpstreamPacket(attributesPacket);
            entity.updateBoundingBox();
            session.getEntityCache().updateBossBars();
            break;
         }
         case STOP_SLEEP:
            ServerboundPlayerCommandPacket stopSleepingPacket = new ServerboundPlayerCommandPacket(
               session.getPlayerEntity().getEntityId(), PlayerState.LEAVE_BED
            );
            session.sendDownstreamGamePacket(stopSleepingPacket);
            break;
         case DIMENSION_CHANGE_SUCCESS: {
            SessionPlayerEntity entity = session.getPlayerEntity();
            PlayStatusPacket spawnPacket = new PlayStatusPacket();
            spawnPacket.setStatus(Status.PLAYER_SPAWN);
            session.sendUpstreamPacket(spawnPacket);
            UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
            attributesPacket.setRuntimeEntityId(entity.geyserId());
            attributesPacket.getAttributes().addAll(entity.getAttributes().values());
            session.sendUpstreamPacket(attributesPacket);
         }
      }
   }
}
