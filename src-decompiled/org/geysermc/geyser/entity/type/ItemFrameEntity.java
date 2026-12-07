package org.geysermc.geyser.entity.type;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket.Flag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

public class ItemFrameEntity extends HangingEntity {
   private final Vector3i bedrockPosition;
   private BlockDefinition blockDefinition;
   private float rotation = 0.0F;
   private NbtMap cachedTag;
   private ItemStack heldItem = null;
   private boolean changed = true;

   public ItemFrameEntity(EntitySpawnContext context) {
      super(context);
      this.blockDefinition = this.buildBlockDefinition(Direction.SOUTH);
      this.bedrockPosition = this.position().toInt();
      this.session.getItemFrameCache().put(this.bedrockPosition, this);
   }

   @Override
   protected void initializeMetadata() {
   }

   @Override
   public void spawnEntity() {
      this.updateBlock(true);
      this.session.getGeyser().getLogger().debug("Spawned item frame at location " + this.bedrockPosition + " with java id " + this.entityId);
      this.valid = true;
   }

   @Override
   public void setDirection(Direction direction) {
      this.blockDefinition = this.buildBlockDefinition(direction);
      this.changed = true;
   }

   public void setItemInFrame(EntityMetadata<ItemStack, ?> entityMetadata) {
      if (entityMetadata.getValue() != null) {
         this.heldItem = entityMetadata.getValue();
         ItemData itemData = ItemTranslator.translateToBedrock(this.session, this.heldItem);
         String customIdentifier = this.session.getItemMappings().getCustomIdMappings().get(itemData.getDefinition().getRuntimeId());
         NbtMapBuilder builder = NbtMap.builder();
         builder.putByte("Count", (byte)itemData.getCount());
         NbtMap itemDataTag = itemData.getTag();
         if (itemDataTag != null) {
            String customName = ItemTranslator.getCustomName(
               this.session, this.heldItem.getDataComponentsPatch(), this.session.getItemMappings().getMapping(this.heldItem), 'f', true, false
            );
            if (customName == null) {
               NbtMapBuilder copy = itemDataTag.toBuilder();
               copy.remove("display");
               itemDataTag = copy.build();
            }

            builder.put("tag", itemDataTag);
         }

         builder.putShort("Damage", (short)itemData.getDamage());
         builder.putString(
            "Name", customIdentifier != null ? customIdentifier : this.session.getItemMappings().getMapping(entityMetadata.getValue()).getBedrockIdentifier()
         );
         NbtMapBuilder tag = this.getDefaultTag().toBuilder();
         tag.put("Item", builder.build());
         tag.putFloat("ItemDropChance", 1.0F);
         tag.putFloat("ItemRotation", this.rotation);
         this.cachedTag = tag.build();
         this.changed = true;
      } else if (this.cachedTag != null) {
         this.cachedTag = this.getDefaultTag();
         this.changed = true;
      }
   }

   public void setItemRotation(IntEntityMetadata entityMetadata) {
      this.rotation = (float)(entityMetadata.getPrimitiveValue() * 45);
      if (this.cachedTag != null) {
         NbtMapBuilder builder = this.cachedTag.toBuilder();
         builder.putFloat("ItemRotation", this.rotation);
         this.cachedTag = builder.build();
         this.changed = true;
      }
   }

   @Override
   public void despawnEntity() {
      UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
      updateBlockPacket.setDataLayer(0);
      updateBlockPacket.setBlockPosition(this.bedrockPosition);
      updateBlockPacket.setDefinition(this.session.getBlockMappings().getBedrockAir());
      updateBlockPacket.getFlags().add(Flag.PRIORITY);
      updateBlockPacket.getFlags().add(Flag.NETWORK);
      updateBlockPacket.getFlags().add(Flag.NEIGHBORS);
      this.session.sendUpstreamPacket(updateBlockPacket);
      this.session.getItemFrameCache().remove(this.bedrockPosition, this);
      this.valid = false;
   }

   private NbtMap getDefaultTag() {
      NbtMapBuilder builder = NbtMap.builder();
      builder.putInt("x", this.bedrockPosition.getX());
      builder.putInt("y", this.bedrockPosition.getY());
      builder.putInt("z", this.bedrockPosition.getZ());
      builder.putByte("isMovable", (byte)1);
      builder.putString("id", this.javaDefinition.is(EntityType.GLOW_ITEM_FRAME) ? "GlowItemFrame" : "ItemFrame");
      return builder.build();
   }

   @Override
   public void updateBedrockMetadata() {
      this.updateBlock(false);
   }

   public void updateBlock(boolean force) {
      if (this.changed || force) {
         UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
         updateBlockPacket.setDataLayer(0);
         updateBlockPacket.setBlockPosition(this.bedrockPosition);
         updateBlockPacket.setDefinition(this.blockDefinition);
         updateBlockPacket.getFlags().add(Flag.PRIORITY);
         updateBlockPacket.getFlags().add(Flag.NETWORK);
         updateBlockPacket.getFlags().add(Flag.NEIGHBORS);
         this.session.sendUpstreamPacket(updateBlockPacket);
         BlockEntityDataPacket blockEntityDataPacket = new BlockEntityDataPacket();
         blockEntityDataPacket.setBlockPosition(this.bedrockPosition);
         if (this.cachedTag != null) {
            blockEntityDataPacket.setData(this.cachedTag);
         } else {
            blockEntityDataPacket.setData(this.getDefaultTag());
         }

         this.session.sendUpstreamPacket(blockEntityDataPacket);
         this.changed = false;
      }
   }

   @Override
   public InteractionResult interact(Hand hand) {
      return InventoryUtils.isEmpty(this.heldItem) && this.session.getPlayerInventory().getItemInHand(hand).isEmpty()
         ? InteractionResult.PASS
         : InteractionResult.SUCCESS;
   }

   private BlockDefinition buildBlockDefinition(Direction direction) {
      NbtMapBuilder blockBuilder = NbtMap.builder()
         .putString("name", this.javaDefinition.is(EntityType.GLOW_ITEM_FRAME) ? "minecraft:glow_frame" : "minecraft:frame");
      NbtMapBuilder statesBuilder = NbtMap.builder()
         .putInt("facing_direction", direction.ordinal())
         .putByte("item_frame_map_bit", (byte)0)
         .putByte("item_frame_photo_bit", (byte)0);
      blockBuilder.put("states", statesBuilder.build());
      return this.session.getBlockMappings().getItemFrame(blockBuilder.build());
   }

   public static ItemFrameEntity getItemFrameEntity(GeyserSession session, Vector3i position) {
      return session.getItemFrameCache().get(position);
   }

   @Generated
   public ItemStack getHeldItem() {
      return this.heldItem;
   }
}
