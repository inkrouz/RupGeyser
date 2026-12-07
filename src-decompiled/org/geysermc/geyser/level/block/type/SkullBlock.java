package org.geysermc.geyser.level.block.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.SkullCache;

public class SkullBlock extends Block {
   private final SkullBlock.Type type;

   public SkullBlock(String javaIdentifier, SkullBlock.Type type, Block.Builder builder) {
      super(javaIdentifier, builder);
      this.type = type;
   }

   @Override
   protected void sendBlockUpdatePacket(GeyserSession session, BlockState state, BlockDefinition definition, Vector3i position) {
      if (this.type == SkullBlock.Type.PLAYER) {
         SkullCache.Skull skull = session.getSkullCache().updateSkull(position, state);
         if (skull != null && skull.getBlockDefinition() != null) {
            definition = skull.getBlockDefinition();
         }
      }

      super.sendBlockUpdatePacket(session, state, definition, position);
   }

   @Override
   protected void checkForEmptySkull(GeyserSession session, BlockState state, Vector3i position) {
   }

   public SkullBlock.Type skullType() {
      return this.type;
   }

   public static enum Type {
      SKELETON(0),
      WITHER_SKELETON(1),
      PLAYER(3),
      ZOMBIE(2),
      CREEPER(4),
      PIGLIN(6),
      DRAGON(5);

      private final int bedrockId;

      private Type(int bedrockId) {
         this.bedrockId = bedrockId;
      }

      public int bedrockId() {
         return this.bedrockId;
      }
   }
}
