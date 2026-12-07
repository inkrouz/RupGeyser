package org.geysermc.geyser.translator.protocol.java.level;

import java.util.BitSet;
import java.util.Objects;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.BlockChangeEntry.MessageType;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.UpdateSubChunkBlocksPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket.Flag;
import org.geysermc.geyser.entity.type.ItemFrameEntity;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockChangeEntry;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSectionBlocksUpdatePacket;

@Translator(
   packet = ClientboundSectionBlocksUpdatePacket.class
)
public class JavaSectionBlocksUpdateTranslator extends PacketTranslator<ClientboundSectionBlocksUpdatePacket> {
   private static final int FLAG_ALL = 1 << Flag.NEIGHBORS.ordinal() | 1 << Flag.NETWORK.ordinal();

   public void translate(GeyserSession session, ClientboundSectionBlocksUpdatePacket packet) {
      DataPalette palette = null;
      if (session.getChunkCache().isCache()) {
         palette = session.getChunkCache().getChunkSection(packet.getChunkX(), packet.getChunkY(), packet.getChunkZ(), true);
         if (palette == null) {
            return;
         }
      }

      Vector3i clientBreakPos = session.getBlockBreakHandler().getCurrentBlockPos();
      BitSet waterlogged = BlockRegistries.WATERLOGGED.get();
      UpdateSubChunkBlocksPacket updateSubChunkBlocksPacket = new UpdateSubChunkBlocksPacket();
      updateSubChunkBlocksPacket.setPosition(Vector3i.from(packet.getChunkX() << 4, packet.getChunkY() << 4, packet.getChunkZ() << 4));

      for (BlockChangeEntry entry : packet.getEntries()) {
         session.getWorldCache().removePrediction(entry.getPosition());
         if (clientBreakPos != null && Objects.equals(clientBreakPos, entry.getPosition())) {
            session.getBlockBreakHandler().setUpdatedServerBlockStateId(entry.getBlock());
         }

         int oldBlock;
         if (palette != null) {
            oldBlock = palette.get(entry.getPosition().getX() & 15, entry.getPosition().getY() & 15, entry.getPosition().getZ() & 15);
            if (entry.getBlock() == oldBlock) {
               continue;
            }

            palette.set(entry.getPosition().getX() & 15, entry.getPosition().getY() & 15, entry.getPosition().getZ() & 15, entry.getBlock());
         } else {
            oldBlock = -1;
         }

         BlockState blockState = BlockState.of(entry.getBlock());
         if (blockState.is(Blocks.AIR)) {
            ItemFrameEntity itemFrameEntity = ItemFrameEntity.getItemFrameEntity(session, entry.getPosition());
            if (itemFrameEntity != null) {
               itemFrameEntity.updateBlock(true);
               continue;
            }
         }

         if (!blockState.block().getClass().equals(Block.class)) {
            blockState.block().updateBlock(session, blockState, entry.getPosition());
         } else {
            session.getSkullCache().removeSkull(entry.getPosition());
            updateSubChunkBlocksPacket.getStandardBlocks()
               .add(
                  new org.cloudburstmc.protocol.bedrock.data.BlockChangeEntry(
                     entry.getPosition(), session.getBlockMappings().getBedrockBlock(blockState), FLAG_ALL, -1L, MessageType.NONE
                  )
               );
            boolean isWaterlogged = waterlogged.get(entry.getBlock());
            if (palette == null || waterlogged.get(oldBlock) != isWaterlogged) {
               updateSubChunkBlocksPacket.getExtraBlocks()
                  .add(
                     new org.cloudburstmc.protocol.bedrock.data.BlockChangeEntry(
                        entry.getPosition(),
                        (BlockDefinition)(isWaterlogged ? session.getBlockMappings().getBedrockWater() : session.getBlockMappings().getBedrockAir()),
                        0,
                        -1L,
                        MessageType.NONE
                     )
                  );
            }
         }
      }

      if (!updateSubChunkBlocksPacket.getStandardBlocks().isEmpty()) {
         session.sendUpstreamPacket(updateSubChunkBlocksPacket);
      }
   }
}
