package org.geysermc.geyser.translator.protocol.java.entity.player;

import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket.State;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;

@Translator(
   packet = ClientboundSetHealthPacket.class
)
public class JavaSetHealthTranslator extends PacketTranslator<ClientboundSetHealthPacket> {
   public void translate(GeyserSession session, ClientboundSetHealthPacket packet) {
      SessionPlayerEntity entity = session.getPlayerEntity();
      float oldHealth = entity.getHealth();
      if (oldHealth <= 0.0F && Math.ceil((double)packet.getHealth()) > 0.0) {
         RespawnPacket respawnPacket = new RespawnPacket();
         respawnPacket.setRuntimeEntityId(0L);
         respawnPacket.setPosition(entity.bedrockPosition());
         respawnPacket.setState(State.SERVER_READY);
         session.sendUpstreamPacket(respawnPacket);
      }

      entity.setHealth(packet.getHealth());
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      List<AttributeData> attributes = attributesPacket.getAttributes();
      AttributeData healthAttribute = entity.createHealthAttribute();
      entity.getAttributes().put(GeyserAttributeType.HEALTH, healthAttribute);
      attributes.add(healthAttribute);
      AttributeData hungerAttribute = GeyserAttributeType.HUNGER.getAttribute((float)packet.getFood());
      entity.getAttributes().put(GeyserAttributeType.HUNGER, hungerAttribute);
      attributes.add(hungerAttribute);
      AttributeData saturationAttribute = GeyserAttributeType.SATURATION.getAttribute(packet.getSaturation());
      entity.getAttributes().put(GeyserAttributeType.SATURATION, saturationAttribute);
      attributes.add(saturationAttribute);
      attributesPacket.setRuntimeEntityId(entity.geyserId());
      session.sendUpstreamPacket(attributesPacket);
   }
}
