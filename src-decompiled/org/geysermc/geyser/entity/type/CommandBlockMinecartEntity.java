package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class CommandBlockMinecartEntity extends DefaultBlockMinecartEntity {
   public CommandBlockMinecartEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.CONTAINER_TYPE, (byte)16);
      this.metadata.put(EntityDataTypes.CONTAINER_SIZE, 1);
      this.metadata.put(EntityDataTypes.COMMAND_BLOCK_ENABLED, true);
   }

   @Override
   public void updateDefaultBlockMetadata() {
      this.metadata.put(EntityDataTypes.DISPLAY_BLOCK_STATE, this.session.getBlockMappings().getCommandBlock());
      this.metadata.put(EntityDataTypes.DISPLAY_OFFSET, 6);
   }

   @Override
   protected InteractiveTag testInteraction(Hand hand) {
      return this.session.canUseCommandBlocks() ? InteractiveTag.OPEN_CONTAINER : InteractiveTag.NONE;
   }

   @Override
   public InteractionResult interact(Hand hand) {
      if (this.session.canUseCommandBlocks()) {
         ContainerOpenPacket openPacket = new ContainerOpenPacket();
         openPacket.setBlockPosition(Vector3i.ZERO);
         openPacket.setId((byte)1);
         openPacket.setType(ContainerType.COMMAND_BLOCK);
         openPacket.setUniqueEntityId(this.geyserId);
         this.session.sendUpstreamPacket(openPacket);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}
