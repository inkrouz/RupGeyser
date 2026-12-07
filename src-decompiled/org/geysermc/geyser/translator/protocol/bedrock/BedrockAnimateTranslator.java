package org.geysermc.geyser.translator.protocol.bedrock;

import java.util.concurrent.TimeUnit;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket.Action;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundSwingPacket;

@Translator(
   packet = AnimatePacket.class
)
public class BedrockAnimateTranslator extends PacketTranslator<AnimatePacket> {
   public void translate(GeyserSession session, AnimatePacket packet) {
      if (session.isSpawned()) {
         if (packet.getAction() == Action.SWING_ARM) {
            if (session.getTicks() - session.getLastAirHitTick() < 3) {
               return;
            }

            session.scheduleInEventLoop(() -> {
               if (session.getArmAnimationTicks() != 0 && session.getTicks() - session.getLastAirHitTick() > 2 && session.getGameMode() != GameMode.SPECTATOR) {
                  session.sendDownstreamGamePacket(new ServerboundSwingPacket(Hand.MAIN_HAND));
                  session.activateArmAnimationTicking();
               }
            }, (long)((double)session.getMillisecondsPerTick() * 0.5), TimeUnit.MILLISECONDS);
         }
      }
   }
}
