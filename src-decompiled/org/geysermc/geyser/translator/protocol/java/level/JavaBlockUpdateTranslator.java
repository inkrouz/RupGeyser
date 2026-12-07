package org.geysermc.geyser.translator.protocol.java.level;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.WorldManager;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.sound.BlockSoundInteractionTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundBlockUpdatePacket;

@Translator(
   packet = ClientboundBlockUpdatePacket.class
)
public class JavaBlockUpdateTranslator extends PacketTranslator<ClientboundBlockUpdatePacket> {
   public void translate(GeyserSession session, ClientboundBlockUpdatePacket packet) {
      Vector3i pos = packet.getEntry().getPosition();
      WorldManager worldManager = session.getGeyser().getWorldManager();
      boolean updatePlacement = !worldManager.hasOwnChunkCache()
         && !session.getErosionHandler().isActive()
         && worldManager.getBlockAt(session, pos) != packet.getEntry().getBlock();
      session.getWorldCache().updateServerCorrectBlockState(pos, packet.getEntry().getBlock());
      if (updatePlacement) {
         this.checkPlaceSound(session, packet);
      }

      this.checkInteract(session, packet);
   }

   private void checkPlaceSound(GeyserSession session, ClientboundBlockUpdatePacket packet) {
      Vector3i lastPlacePos = session.getLastBlockPlacePosition();
      if (lastPlacePos != null) {
         if (lastPlacePos.getX() == packet.getEntry().getPosition().getX()
            && lastPlacePos.getY() == packet.getEntry().getPosition().getY()
            && lastPlacePos.getZ() == packet.getEntry().getPosition().getZ()) {
            boolean contains = false;
            Item item = BlockState.of(packet.getEntry().getBlock()).block().asItem();
            if (item == session.getLastBlockPlaced()) {
               contains = true;
            }

            if (!contains) {
               session.setLastBlockPlacePosition(null);
               session.setLastBlockPlaced(null);
            } else {
               LevelSoundEventPacket placeBlockSoundPacket = new LevelSoundEventPacket();
               placeBlockSoundPacket.setSound(SoundEvent.PLACE);
               placeBlockSoundPacket.setPosition(lastPlacePos.toFloat());
               placeBlockSoundPacket.setBabySound(false);
               placeBlockSoundPacket.setExtraData(session.getBlockMappings().getBedrockBlockId(packet.getEntry().getBlock()));
               placeBlockSoundPacket.setIdentifier(":");
               session.sendUpstreamPacket(placeBlockSoundPacket);
               session.setLastBlockPlacePosition(null);
               session.setLastBlockPlaced(null);
            }
         }
      }
   }

   private void checkInteract(GeyserSession session, ClientboundBlockUpdatePacket packet) {
      Vector3i lastInteractPos = session.getLastInteractionBlockPosition();
      if (lastInteractPos != null && session.isInteracting()) {
         if (lastInteractPos.getX() == packet.getEntry().getPosition().getX()
            && lastInteractPos.getY() == packet.getEntry().getPosition().getY()
            && lastInteractPos.getZ() == packet.getEntry().getPosition().getZ()) {
            BlockState state = BlockState.of(packet.getEntry().getBlock());
            session.setInteracting(false);
            BlockSoundInteractionTranslator.handleBlockInteraction(session, lastInteractPos.toFloat(), state);
         }
      }
   }
}
