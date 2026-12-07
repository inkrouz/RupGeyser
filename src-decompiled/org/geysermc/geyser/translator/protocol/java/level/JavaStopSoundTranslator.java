package org.geysermc.geyser.translator.protocol.java.level;

import org.cloudburstmc.protocol.bedrock.packet.StopSoundPacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.SoundUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundStopSoundPacket;

@Translator(
   packet = ClientboundStopSoundPacket.class
)
public class JavaStopSoundTranslator extends PacketTranslator<ClientboundStopSoundPacket> {
   public void translate(GeyserSession session, ClientboundStopSoundPacket packet) {
      if (packet.getSound() == null) {
         StopSoundPacket stopPacket = new StopSoundPacket();
         stopPacket.setStoppingAllSound(true);
         stopPacket.setSoundName("");
         session.sendUpstreamPacket(stopPacket);
      } else {
         StopSoundPacket stopSoundPacket = new StopSoundPacket();
         stopSoundPacket.setSoundName(SoundUtils.translatePlaySound(packet.getSound().asString()));
         stopSoundPacket.setStoppingAllSound(false);
         session.sendUpstreamPacket(stopSoundPacket);
         session.getGeyser().getLogger().debug("[StopSound] Stopped " + packet.getSound() + " -> " + stopSoundPacket.getSoundName());
      }
   }
}
