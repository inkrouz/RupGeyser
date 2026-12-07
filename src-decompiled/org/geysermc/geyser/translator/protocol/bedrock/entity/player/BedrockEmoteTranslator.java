package org.geysermc.geyser.translator.protocol.bedrock.entity.player;

import org.cloudburstmc.protocol.bedrock.data.EmoteFlag;
import org.cloudburstmc.protocol.bedrock.packet.EmotePacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.bedrock.ClientEmoteEvent;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;

@Translator(
   packet = EmotePacket.class
)
public class BedrockEmoteTranslator extends PacketTranslator<EmotePacket> {
   public void translate(GeyserSession session, EmotePacket packet) {
      ClientEmoteEvent event = new ClientEmoteEvent(session, packet.getEmoteId());
      if (!GeyserImpl.getInstance().config().gameplay().emotesEnabled()) {
         event.setCancelled(true);
      }

      session.getGeyser().eventBus().fire(event);
      if (!event.isCancelled()) {
         int javaId = session.getPlayerEntity().getEntityId();
         String xuid = session.getAuthData().xuid();
         String emote = packet.getEmoteId();

         for (GeyserSession otherSession : session.getGeyser().getSessionManager().getSessions().values()) {
            if (otherSession != session && !otherSession.isClosed()) {
               otherSession.ensureInEventLoop(() -> playEmote(otherSession, javaId, xuid, emote, event.silent()));
            }
         }
      }
   }

   private static void playEmote(GeyserSession session, int emoterJavaId, String emoterXuid, String emoteId, boolean silent) {
      Entity emoter = session.getEntityCache().getEntityByJavaId(emoterJavaId);
      if (emoter instanceof PlayerEntity) {
         EmotePacket packet = new EmotePacket();
         packet.setRuntimeEntityId(emoter.geyserId());
         packet.setXuid(emoterXuid);
         packet.setPlatformId("");
         packet.setEmoteId(emoteId);
         packet.getFlags().add(EmoteFlag.SERVER_SIDE);
         if (silent) {
            packet.getFlags().add(EmoteFlag.MUTE_EMOTE_CHAT);
         }

         session.sendUpstreamPacket(packet);
      }
   }
}
