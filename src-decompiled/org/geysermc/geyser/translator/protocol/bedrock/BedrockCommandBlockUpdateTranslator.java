package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.protocol.bedrock.packet.CommandBlockUpdatePacket;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.CommandBlockMode;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSetCommandBlockPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSetCommandMinecartPacket;

@Translator(
   packet = CommandBlockUpdatePacket.class
)
public class BedrockCommandBlockUpdateTranslator extends PacketTranslator<CommandBlockUpdatePacket> {
   public void translate(GeyserSession session, CommandBlockUpdatePacket packet) {
      String command = packet.getCommand();
      boolean outputTracked = packet.isOutputTracked();
      if (packet.isBlock()) {
         CommandBlockMode mode = switch (packet.getMode()) {
            case CHAIN -> CommandBlockMode.SEQUENCE;
            case REPEATING -> CommandBlockMode.AUTO;
            default -> CommandBlockMode.REDSTONE;
         };
         boolean isConditional = packet.isConditional();
         boolean automatic = !packet.isRedstoneMode();
         ServerboundSetCommandBlockPacket commandBlockPacket = new ServerboundSetCommandBlockPacket(
            packet.getBlockPosition(), command, mode, outputTracked, isConditional, automatic
         );
         session.sendDownstreamGamePacket(commandBlockPacket);
      } else {
         ServerboundSetCommandMinecartPacket commandMinecartPacket = new ServerboundSetCommandMinecartPacket(
            session.getEntityCache().getEntityByGeyserId(packet.getMinecartRuntimeEntityId()).getEntityId(), command, outputTracked
         );
         session.sendDownstreamGamePacket(commandMinecartPacket);
      }
   }
}
