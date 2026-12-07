package org.geysermc.geyser.translator.protocol.java.entity;

import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.SoundUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSoundEntityPacket;

@Translator(
   packet = ClientboundSoundEntityPacket.class
)
public class JavaSoundEntityTranslator extends PacketTranslator<ClientboundSoundEntityPacket> {
   public void translate(GeyserSession session, ClientboundSoundEntityPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         SoundUtils.playSound(session, packet.getSound(), entity.bedrockPosition(), packet.getVolume(), packet.getPitch());
      }
   }
}
