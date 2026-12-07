package org.geysermc.geyser.translator.inventory;

import java.util.OptionalInt;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.BeaconPaymentAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestActionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.packet.BlockEntityDataPacket;
import org.geysermc.geyser.inventory.BeaconContainer;
import org.geysermc.geyser.inventory.BedrockContainerSlot;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.holder.BlockInventoryHolder;
import org.geysermc.geyser.inventory.updater.UIInventoryUpdater;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSets;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundSetBeaconPacket;

public class BeaconInventoryTranslator extends AbstractBlockInventoryTranslator<BeaconContainer> {
   private static final Int2IntMap EFFECT_LEVELS = new Int2IntOpenHashMap();

   public BeaconInventoryTranslator() {
      super(1, new BlockInventoryHolder(Blocks.BEACON, ContainerType.BEACON) {
         @Override
         protected boolean checkInteractionPosition(GeyserSession session) {
            return true;
         }

         @Override
         public boolean prepareInventory(GeyserSession session, Container container) {
            return super.canUseRealBlock(session, container);
         }
      }, UIInventoryUpdater.INSTANCE);
   }

   public void updateProperty(GeyserSession session, BeaconContainer container, int key, int value) {
      switch (key) {
         case 0:
            container.setLevels(value);
            break;
         case 1:
            container.setPrimaryId(value == -1 ? 0 : value);
            break;
         case 2:
            container.setSecondaryId(value == -1 ? 0 : value);
      }

      Vector3i position = container.getHolderPosition();
      NbtMapBuilder builder = BlockEntityTranslator.getConstantBedrockTag("Beacon", position)
         .putString("CustomName", container.getTitle())
         .putInt("primary", container.getPrimaryId())
         .putInt("secondary", container.getSecondaryId());
      BlockEntityDataPacket packet = new BlockEntityDataPacket();
      packet.setBlockPosition(position);
      packet.setData(builder.build());
      session.sendUpstreamPacket(packet);
   }

   protected boolean shouldHandleRequestFirst(ItemStackRequestAction action, BeaconContainer container) {
      return action.getType() == ItemStackRequestActionType.BEACON_PAYMENT;
   }

   public ItemStackResponse translateSpecialRequest(GeyserSession session, BeaconContainer container, ItemStackRequest request) {
      BeaconPaymentAction beaconPayment = (BeaconPaymentAction)request.getActions()[0];
      OptionalInt primary = this.toJava(beaconPayment.getPrimaryEffect());
      OptionalInt secondary = this.toJava(beaconPayment.getSecondaryEffect());
      if (!validEffects(primary, secondary, container.getLevels())) {
         return rejectRequest(request, false);
      } else {
         ServerboundSetBeaconPacket packet = new ServerboundSetBeaconPacket(primary, secondary);
         session.sendDownstreamGamePacket(packet);
         return acceptRequest(request, this.makeContainerEntries(session, container, IntSets.emptySet()));
      }
   }

   private OptionalInt toJava(int effectChoice) {
      return effectChoice == 0 ? OptionalInt.empty() : OptionalInt.of(effectChoice - 1);
   }

   private static int requiredLevels(OptionalInt effect) {
      return effect.isEmpty() ? 0 : EFFECT_LEVELS.get(effect.getAsInt());
   }

   private static boolean validEffects(OptionalInt primary, OptionalInt secondary, int levels) {
      if (secondary.isPresent() && levels < 4) {
         return false;
      } else {
         int primaryLevels = requiredLevels(primary);
         int secondaryLevels = requiredLevels(secondary);
         if (primaryLevels > levels || secondaryLevels > levels) {
            return false;
         } else {
            return primaryLevels >= 4 ? false : secondaryLevels == 0 || secondaryLevels >= 4 || primary.equals(secondary);
         }
      }
   }

   @Override
   public int bedrockSlotToJava(ItemStackRequestSlotData slotInfoData) {
      return slotInfoData.getContainerName().getContainer() == ContainerSlotType.BEACON_PAYMENT ? 0 : super.bedrockSlotToJava(slotInfoData);
   }

   public BedrockContainerSlot javaSlotToBedrockContainer(int slot, BeaconContainer container) {
      return slot == 0 ? new BedrockContainerSlot(ContainerSlotType.BEACON_PAYMENT, 27) : super.javaSlotToBedrockContainer(slot, container);
   }

   @Override
   public int javaSlotToBedrock(int slot) {
      return slot == 0 ? 27 : super.javaSlotToBedrock(slot);
   }

   public BeaconContainer createInventory(
      GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType
   ) {
      return new BeaconContainer(session, name, windowId, this.size, containerType);
   }

   public ContainerType closeContainerType(BeaconContainer container) {
      return null;
   }

   static {
      EFFECT_LEVELS.defaultReturnValue(Integer.MAX_VALUE);
      EFFECT_LEVELS.put(Effect.SPEED.ordinal(), 1);
      EFFECT_LEVELS.put(Effect.HASTE.ordinal(), 1);
      EFFECT_LEVELS.put(Effect.RESISTANCE.ordinal(), 2);
      EFFECT_LEVELS.put(Effect.JUMP_BOOST.ordinal(), 2);
      EFFECT_LEVELS.put(Effect.STRENGTH.ordinal(), 3);
      EFFECT_LEVELS.put(Effect.REGENERATION.ordinal(), 4);
   }
}
