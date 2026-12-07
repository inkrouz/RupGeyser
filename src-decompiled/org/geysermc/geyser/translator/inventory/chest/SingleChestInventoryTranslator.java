package org.geysermc.geyser.translator.inventory.chest;

import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.Generic9X3Container;
import org.geysermc.geyser.inventory.holder.BlockInventoryHolder;
import org.geysermc.geyser.inventory.holder.InventoryHolder;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.ChestType;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.ChestBlock;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;

public class SingleChestInventoryTranslator extends ChestInventoryTranslator<Generic9X3Container> {
   private final InventoryHolder holder = new BlockInventoryHolder(
      Blocks.CHEST.defaultBlockState().withValue(Properties.CHEST_TYPE, ChestType.SINGLE),
      ChestBlock.class,
      ContainerType.CONTAINER,
      Blocks.ENDER_CHEST,
      Blocks.BARREL
   ) {
      @Override
      protected boolean isValidBlock(GeyserSession session, Vector3i position, BlockState blockState) {
         if (blockState.is(Blocks.ENDER_CHEST) || blockState.is(Blocks.BARREL)) {
            return true;
         } else if (!super.isValidBlock(session, position, blockState)) {
            return false;
         } else if (blockState.getValue(Properties.CHEST_TYPE) != ChestType.SINGLE) {
            return false;
         } else if (GameProtocol.is1_21_110orHigher(session)) {
            Direction facing = blockState.getValue(Properties.HORIZONTAL_FACING);
            Vector3i left = position.add((facing.getAxis() == Axis.X ? Direction.SOUTH : Direction.WEST).getUnitVector());
            Vector3i right = position.add((facing.getAxis() == Axis.X ? Direction.NORTH : Direction.EAST).getUnitVector());
            BlockState leftState = BlockState.of(GeyserImpl.getInstance().getWorldManager().getBlockAt(session, left));
            BlockState rightState = BlockState.of(GeyserImpl.getInstance().getWorldManager().getBlockAt(session, right));
            return (!leftState.is(blockState.block()) || leftState.getValue(Properties.HORIZONTAL_FACING) != facing)
               && (!rightState.is(blockState.block()) || rightState.getValue(Properties.HORIZONTAL_FACING) != facing);
         } else {
            return true;
         }
      }
   };

   public SingleChestInventoryTranslator(int size) {
      super(size, 27);
   }

   public boolean prepareInventory(GeyserSession session, Generic9X3Container container) {
      return this.holder.prepareInventory(session, container);
   }

   public void openInventory(GeyserSession session, Generic9X3Container container) {
      this.holder.openInventory(session, container);
   }

   public void closeInventory(GeyserSession session, Generic9X3Container container, boolean force) {
      this.holder.closeInventory(session, container, ContainerType.CONTAINER);
   }

   public Generic9X3Container createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new Generic9X3Container(session, name, windowId, this.size, containerType);
   }

   protected ContainerSlotType slotType(Generic9X3Container generic9X3Container) {
      return generic9X3Container.isBarrel() ? ContainerSlotType.BARREL : super.slotType(generic9X3Container);
   }
}
