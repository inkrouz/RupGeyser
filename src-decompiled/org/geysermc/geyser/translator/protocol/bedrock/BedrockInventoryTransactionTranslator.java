package org.geysermc.geyser.translator.protocol.bedrock;

import java.util.List;
import java.util.OptionalInt;
import org.cloudburstmc.math.vector.Vector3d;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryActionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.LegacySetItemSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventorySource.Flag;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventorySource.Type;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.FishingHookEntity;
import org.geysermc.geyser.entity.type.ItemFrameEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.PlayerInventory;
import org.geysermc.geyser.inventory.click.Click;
import org.geysermc.geyser.inventory.item.GeyserInstrument;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.hashing.DataComponentHashers;
import org.geysermc.geyser.item.type.BlockItem;
import org.geysermc.geyser.item.type.BoatItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.item.type.SpawnEggItem;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.ButtonBlock;
import org.geysermc.geyser.level.block.type.CauldronBlock;
import org.geysermc.geyser.level.block.type.DoorBlock;
import org.geysermc.geyser.level.block.type.FlowerPotBlock;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.FakeHeadProvider;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.geyser.util.CooldownUtils;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.SoundUtils;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.PlayerAction;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.data.game.item.HashedStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Instrument;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerClickPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundAttackPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundInteractPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundPlayerActionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundSpectatorActionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundSwingPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundUseItemOnPacket;

@Translator(
   packet = InventoryTransactionPacket.class
)
public class BedrockInventoryTransactionTranslator extends PacketTranslator<InventoryTransactionPacket> {
   public void translate(GeyserSession session, InventoryTransactionPacket packet) {
      if (packet.getTransactionType() == InventoryTransactionType.NORMAL && packet.getActions().size() == 3) {
         InventoryActionData containerAction = packet.getActions().getFirst();
         if (containerAction.getSource().getType() == Type.CONTAINER
            && session.getPlayerInventory().getHeldItemSlot() == containerAction.getSlot()
            && containerAction.getFromItem().getDefinition() == session.getItemMappings().getStoredItems().writableBook().getBedrockDefinition()) {
            return;
         }
      }

      session.getBookEditCache().checkForSend();
      if (packet.getHotbarSlot() != session.getPlayerInventory().getHeldItemSlot()) {
         session.switchHeldSlot(packet.getHotbarSlot());
      }

      switch (packet.getTransactionType()) {
         case NORMAL:
            if (packet.getActions().size() == 2) {
               boolean newOrder = GameProtocol.is26_30orHigher(session.protocolVersion());
               InventoryActionData worldAction = newOrder ? packet.getActions().get(1) : packet.getActions().get(0);
               InventoryActionData containerAction = newOrder ? packet.getActions().get(0) : packet.getActions().get(1);
               if (worldAction.getSource().getType() == Type.WORLD_INTERACTION && worldAction.getSource().getFlag() == Flag.DROP_ITEM) {
                  boolean dropAll = worldAction.getToItem().getCount() > 1;
                  if (session.getPlayerInventory().getHeldItemSlot() != containerAction.getSlot()) {
                     PlayerInventory inventory = session.getPlayerInventory();
                     int hotbarSlot = inventory.getOffsetForHotbar(containerAction.getSlot());
                     Click clickType = dropAll ? Click.DROP_ALL : Click.DROP_ONE;
                     Int2ObjectMap<HashedStack> changedItem;
                     if (dropAll) {
                        inventory.setItem(hotbarSlot, GeyserItemStack.EMPTY, session);
                        changedItem = Int2ObjectMaps.singleton(hotbarSlot, null);
                     } else {
                        GeyserItemStack itemStack = inventory.getItem(hotbarSlot);
                        if (itemStack.isEmpty()) {
                           return;
                        }

                        itemStack.sub(1);
                        changedItem = Int2ObjectMaps.singleton(hotbarSlot, DataComponentHashers.hashStack(session, itemStack.getItemStack()));
                     }

                     ServerboundContainerClickPacket dropPacket = new ServerboundContainerClickPacket(
                        inventory.getJavaId(),
                        inventory.getStateId(),
                        hotbarSlot,
                        clickType.actionType,
                        clickType.action,
                        DataComponentHashers.hashStack(session, inventory.getCursor().getItemStack()),
                        changedItem
                     );
                     session.sendDownstreamGamePacket(dropPacket);
                     return;
                  }

                  if (session.getPlayerInventory().getItemInHand().isEmpty()) {
                     return;
                  }

                  ServerboundPlayerActionPacket dropPacket = new ServerboundPlayerActionPacket(
                     dropAll ? PlayerAction.DROP_ITEM_STACK : PlayerAction.DROP_ITEM, Vector3i.ZERO, Direction.DOWN.mcpl(), 0
                  );
                  session.sendDownstreamGamePacket(dropPacket);
                  if (dropAll) {
                     session.getPlayerInventory().setItemInHand(GeyserItemStack.EMPTY);
                  } else {
                     session.getPlayerInventory().getItemInHand().sub(1);
                  }
               }
            }
         case INVENTORY_MISMATCH:
         default:
            break;
         case ITEM_USE:
            FishingHookEntity fishingHook = session.getFishingHook();
            if (fishingHook != null
               && packet.getActionType() <= 1
               && packet.getItemInHand() != null
               && session.getItemMappings().getMapping(packet.getItemInHand()).getJavaItem() == Items.FISHING_ROD) {
               fishingHook.markRetrievedByClient();
            }

            switch (packet.getActionType()) {
               case 0:
                  Vector3i packetBlockPosition = packet.getBlockPosition();
                  Vector3i blockPos = BlockUtils.getBlockPosition(packetBlockPosition, Direction.getUntrusted(packet, InventoryTransactionPacket::getBlockFace));
                  if (session.getGeyser().config().gameplay().disableBedrockScaffolding()) {
                     float yaw = session.getPlayerEntity().getYaw();

                     boolean isGodBridging = switch (packet.getBlockFace()) {
                        case 2 -> {
                           if (!(yaw <= -135.0F) && !(yaw > 135.0F)) {
                              yield false;
                           }

                           yield true;
                        }
                        case 3 -> {
                           if (yaw <= 45.0F && yaw > -45.0F) {
                              yield true;
                           }

                           yield false;
                        }
                        case 4 -> {
                           if (yaw > 45.0F && yaw <= 135.0F) {
                              yield true;
                           }

                           yield false;
                        }
                        case 5 -> {
                           if (yaw <= -45.0F && yaw > -135.0F) {
                              yield true;
                           }

                           yield false;
                        }
                        default -> false;
                     };
                     if (isGodBridging) {
                        BlockUtils.restoreCorrectBlock(session, blockPos, packet.getHotbarSlot());
                        return;
                     }
                  }

                  boolean hasAlreadyClicked = (double)(System.currentTimeMillis() - session.getLastInteractionTime()) < 110.0
                     && (double)packetBlockPosition.distanceSquared(session.getLastInteractionBlockPosition()) < 1.0E-5
                     && packet.getBlockFace() == session.getLastInteractionBlockFace();
                  session.setLastInteractionBlockPosition(packetBlockPosition);
                  session.setLastInteractionPlayerPosition(session.getPlayerEntity().position());
                  session.setLastInteractionBlockFace(packet.getBlockFace());
                  if (hasAlreadyClicked) {
                     session.getPlayerInventoryHolder().updateSlot(session.getPlayerInventory().getOffsetForHotbar(packet.getHotbarSlot()));
                     return;
                  } else {
                     session.setLastInteractionTime(System.currentTimeMillis());
                     if (this.isIncorrectHeldItem(session, packet)) {
                        BlockUtils.restoreCorrectBlock(session, blockPos, packet.getHotbarSlot());
                        return;
                     }

                     if (session.getBlockMappings().isItemFrame(packet.getBlockDefinition())) {
                        Entity itemFrameEntity = ItemFrameEntity.getItemFrameEntity(session, packet.getBlockPosition());
                        if (itemFrameEntity != null) {
                           this.processEntityInteraction(session, packet, itemFrameEntity);
                           return;
                        }
                     }

                     if (!session.getWorldBorder().isInsideBorderBoundaries()) {
                        BlockUtils.restoreCorrectBlock(session, blockPos, packet.getHotbarSlot());
                        return;
                     }

                     Vector3f playerPosition = session.getPlayerEntity().position().up(session.getEyeHeight());
                     if (!canInteractWithBlock(session, playerPosition, packetBlockPosition)) {
                        BlockUtils.restoreCorrectBlock(session, blockPos, packet.getHotbarSlot());
                        return;
                     }

                     float cursorX = this.fixCursorValue(packet.getClickPosition().getX());
                     float cursorY = this.fixCursorValue(packet.getClickPosition().getY());
                     float cursorZ = this.fixCursorValue(packet.getClickPosition().getZ());
                     double clickPositionFullX = (double)packetBlockPosition.getX() + (double)cursorX;
                     double clickPositionFullY = (double)packetBlockPosition.getY() + (double)cursorY;
                     double clickPositionFullZ = (double)packetBlockPosition.getZ() + (double)cursorZ;
                     Vector3f blockCenter = Vector3f.from(
                        (float)packetBlockPosition.getX() + 0.5F, (float)packetBlockPosition.getY() + 0.5F, (float)packetBlockPosition.getZ() + 0.5F
                     );
                     double clickDistanceX = clickPositionFullX - (double)blockCenter.getX();
                     double clickDistanceY = clickPositionFullY - (double)blockCenter.getY();
                     double clickDistanceZ = clickPositionFullZ - (double)blockCenter.getZ();
                     if (!(Math.abs(clickDistanceX) < 1.0000001) || !(Math.abs(clickDistanceY) < 1.0000001) || !(Math.abs(clickDistanceZ) < 1.0000001)) {
                        BlockUtils.restoreCorrectBlock(session, blockPos, packet.getHotbarSlot());
                        return;
                     }

                     BlockState blockState = session.getGeyser().getWorldManager().blockAt(session, packet.getBlockPosition());
                     if (blockState.block() instanceof ButtonBlock && blockState.getValue(Properties.POWERED)) {
                        return;
                     }

                     if (blockState.block() instanceof DoorBlock) {
                        session.setLastLowerDoorPosition(null);
                     }

                     if (packet.getItemInHand() != null
                        && session.getItemMappings().getMapping(packet.getItemInHand()).getJavaItem() instanceof SpawnEggItem
                        && blockState.is(Blocks.WATER)
                        && blockState.getValue(Properties.LEVEL) == 0) {
                        this.useItem(session, packet, blockState.javaId(), false);
                     } else {
                        int sequence = session.getWorldCache().nextPredictionSequence();
                        session.getWorldCache().markPositionInSequence(blockPos);
                        ServerboundUseItemOnPacket blockPacket = new ServerboundUseItemOnPacket(
                           packet.getBlockPosition(),
                           Direction.getUntrusted(packet, InventoryTransactionPacket::getBlockFace).mcpl(),
                           Hand.MAIN_HAND,
                           cursorX,
                           cursorY,
                           cursorZ,
                           false,
                           false,
                           sequence
                        );
                        session.sendDownstreamGamePacket(blockPacket);
                        Item item = session.getPlayerInventory().getItemInHand().asItem();
                        if (packet.getItemInHand() != null) {
                           ItemDefinition definition = packet.getItemInHand().getDefinition();
                           if (item instanceof BoatItem || item == Items.LILY_PAD || item == Items.FROGSPAWN) {
                              this.useItem(session, packet, blockState.javaId(), true);
                           } else if (item == Items.GLASS_BOTTLE) {
                              Block block = blockState.block();
                              if (!session.isSneaking() && block instanceof CauldronBlock && block != Blocks.WATER_CAULDRON) {
                                 return;
                              }

                              this.useItem(session, packet, blockState.javaId(), true);
                           } else if (session.getItemMappings().getBuckets().contains(definition)) {
                              if (definition != session.getItemMappings().getStoredItems().powderSnowBucket().getBedrockDefinition()) {
                                 if (!session.isSneaking() && blockState.block() instanceof CauldronBlock) {
                                    return;
                                 }

                                 session.setPlacedBucket(this.useItem(session, packet, blockState.javaId(), true));
                              } else {
                                 session.setPlacedBucket(true);
                              }
                           }

                           if (blockState.block() instanceof FlowerPotBlock flowerPotBlock && flowerPotBlock.flower() != Blocks.AIR) {
                              Item mightStackHere = flowerPotBlock.flower().asItem();

                              for (int i = 0; i < 36; i++) {
                                 int slot = i;
                                 if (i < 9) {
                                    slot = session.getPlayerInventory().getOffsetForHotbar(i);
                                 }

                                 GeyserItemStack stack = session.getPlayerInventory().getItem(slot);
                                 if (stack.isEmpty() || stack.is(mightStackHere)) {
                                    session.getPlayerInventoryHolder().updateSlot(slot);
                                    break;
                                 }
                              }
                           }
                        }

                        if (packet.getActions().isEmpty() && session.getOpPermissionLevel() >= 2 && session.getGameMode() == GameMode.CREATIVE) {
                           if (session.getBlockMappings().getJigsawStates().contains(packet.getBlockDefinition())) {
                              ContainerOpenPacket openPacket = new ContainerOpenPacket();
                              openPacket.setBlockPosition(packet.getBlockPosition());
                              openPacket.setId((byte)1);
                              openPacket.setType(ContainerType.JIGSAW_EDITOR);
                              openPacket.setUniqueEntityId(-1L);
                              session.sendUpstreamPacket(openPacket);
                           } else if (session.getBlockMappings().getStructureBlockStates().containsValue(packet.getBlockDefinition())) {
                              ContainerOpenPacket openPacket = new ContainerOpenPacket();
                              openPacket.setBlockPosition(packet.getBlockPosition());
                              openPacket.setId((byte)1);
                              openPacket.setType(ContainerType.STRUCTURE_EDITOR);
                              openPacket.setUniqueEntityId(-1L);
                              session.sendUpstreamPacket(openPacket);
                           }
                        }

                        if (item instanceof BlockItem blockItem) {
                           session.setLastBlockPlacePosition(blockPos);
                           session.setLastBlockPlaced(blockItem);
                        }

                        session.setInteracting(true);
                     }

                     return;
                  }
               case 1:
                  if (this.isIncorrectHeldItem(session, packet)) {
                     session.getPlayerInventoryHolder().updateSlot(session.getPlayerInventory().getOffsetForHotbar(packet.getHotbarSlot()));
                  } else if (!session.getPlayerInventory().getItemInHand().is(Items.SHIELD)) {
                     if (packet.getItemInHand() != null) {
                        if (session.getItemMappings().getBuckets().contains(packet.getItemInHand().getDefinition())
                              && packet.getItemInHand().getDefinition() != session.getItemMappings().getStoredItems().milkBucket().getBedrockDefinition()
                           || session.getItemMappings().getMapping(packet.getItemInHand()).getJavaItem() instanceof SpawnEggItem
                           || packet.getItemInHand().getDefinition() == session.getItemMappings().getStoredItems().glassBottle().getBedrockDefinition()) {
                           return;
                        }

                        if (packet.getItemInHand().getDefinition() == session.getItemMappings().getStoredItems().writtenBook().getBedrockDefinition()) {
                           session.setCurrentBook(packet.getItemInHand());
                        } else if (session.getPlayerInventory().getItemInHand().is(Items.GOAT_HORN)
                           && !session.getWorldCache().hasCooldown(session.getPlayerInventory().getItemInHand())) {
                           Holder<Instrument> component = session.getPlayerInventory().getItemInHand().getComponent(DataComponentTypes.INSTRUMENT);
                           if (component != null) {
                              GeyserInstrument instrument = GeyserInstrument.fromComponent(session, component);
                              if (instrument.bedrockInstrument() != null) {
                                 LevelSoundEventPacket soundPacket = new LevelSoundEventPacket();
                                 soundPacket.setSound(SoundEvent.valueOf("GOAT_CALL_" + instrument.bedrockInstrument().ordinal()));
                                 soundPacket.setPosition(session.getPlayerEntity().bedrockPosition());
                                 soundPacket.setIdentifier("minecraft:player");
                                 soundPacket.setExtraData(-1);
                                 session.sendUpstreamPacket(soundPacket);
                              } else {
                                 PlaySoundPacket playSoundPacket = new PlaySoundPacket();
                                 playSoundPacket.setPosition(session.getPlayerEntity().bedrockPosition());
                                 playSoundPacket.setSound(SoundUtils.translatePlaySound(instrument.soundEvent()));
                                 playSoundPacket.setPitch(1.0F);
                                 playSoundPacket.setVolume(instrument.range() / 16.0F);
                                 session.sendUpstreamPacket(playSoundPacket);
                              }
                           }
                        }
                     }

                     session.useItem(Hand.MAIN_HAND);
                     session.getBundleCache().awaitRelease();
                     List<LegacySetItemSlotData> legacySlots = packet.getLegacySlots();
                     if (packet.getActions().size() == 1 && !legacySlots.isEmpty()) {
                        InventoryActionData actionData = packet.getActions().getFirst();
                        LegacySetItemSlotData slotData = legacySlots.getFirst();
                        if (slotData.getContainerId() == 6 && !actionData.getFromItem().isNull()) {
                           int bedrockHotbarSlot = packet.getHotbarSlot();
                           Click click = InventoryUtils.getClickForHotbarSwap(bedrockHotbarSlot);
                           if (click != null && slotData.getSlots().length != 0) {
                              Inventory playerInventory = session.getPlayerInventory();
                              int armorSlot = slotData.getSlots()[0] + 5;
                              if (armorSlot == 5) {
                                 GeyserItemStack armorSlotItem = playerInventory.getItem(armorSlot);
                                 if (armorSlotItem.is(Items.PLAYER_HEAD)) {
                                    FakeHeadProvider.restoreOriginalSkin(session, session.getPlayerEntity());
                                 }

                                 return;
                              }
                           }

                           return;
                        }
                     }

                     return;
                  }

                  return;
               case 2:
               default:
                  return;
               case 3:
                  if (session.getPlayerInventory().getItemInHand().getComponent(DataComponentTypes.PIERCING_WEAPON) != null
                     && session.getGameMode() != GameMode.SPECTATOR) {
                     session.sendDownstreamPacket(
                        new ServerboundPlayerActionPacket(
                           PlayerAction.STAB, Vector3i.ZERO, org.geysermc.mcprotocollib.protocol.data.game.entity.object.Direction.DOWN, 0
                        )
                     );
                     session.sendDownstreamPacket(new ServerboundSwingPacket(Hand.MAIN_HAND));
                     CooldownUtils.setCooldownHitTime(session);
                  }

                  return;
            }
         case ITEM_RELEASE:
            if (packet.getActionType() == 0) {
               session.getPlayerEntity().setFlag(EntityFlag.USING_ITEM, false);
               session.releaseItem();
               session.getBundleCache().markRelease();
            }
            break;
         case ITEM_USE_ON_ENTITY:
            if (session.getPlayerInventory().getItemInHand().getComponent(DataComponentTypes.PIERCING_WEAPON) != null
               && session.getGameMode() != GameMode.SPECTATOR) {
               return;
            }

            Entity entity = session.getEntityCache().getEntityByGeyserId(packet.getRuntimeEntityId());
            if (entity == null) {
               if (session.getGameMode() == GameMode.SPECTATOR) {
                  session.sendDownstreamGamePacket(new ServerboundSpectatorActionPacket(OptionalInt.empty()));
               }

               return;
            }

            if (session.getGameMode() == GameMode.SPECTATOR) {
               session.sendDownstreamGamePacket(new ServerboundSpectatorActionPacket(OptionalInt.of(entity.getEntityId())));
               return;
            }

            switch (packet.getActionType()) {
               case 0:
                  this.processEntityInteraction(session, packet, entity);
                  break;
               case 1:
                  if (session.isHandsBusy()) {
                     return;
                  }

                  int entityId;
                  if (entity.getJavaDefinition().is(EntityType.ENDER_DRAGON)) {
                     entityId = entity.getEntityId() + 3;
                  } else {
                     entityId = entity.getEntityId();
                  }

                  ServerboundAttackPacket attackPacket = new ServerboundAttackPacket(entityId);
                  session.sendDownstreamGamePacket(attackPacket);
                  session.sendDownstreamGamePacket(new ServerboundSwingPacket(Hand.MAIN_HAND));
                  CooldownUtils.setCooldownHitTime(session);
            }
      }
   }

   private void processEntityInteraction(GeyserSession session, InventoryTransactionPacket packet, Entity entity) {
      Vector3f entityPosition = entity.position();
      if (session.getWorldBorder().isInsideBorderBoundaries(entityPosition)) {
         Vector3f clickPosition = packet.getClickPosition().sub(entity.bedrockPosition());
         boolean isSpectator = session.getGameMode() == GameMode.SPECTATOR;

         for (Hand hand : EntityUtils.HANDS) {
            session.sendDownstreamGamePacket(
               new ServerboundInteractPacket(
                  entity.getEntityId(), hand, Vector3d.from(clickPosition.getX(), clickPosition.getY(), clickPosition.getZ()), session.isSneaking()
               )
            );
            if (!isSpectator) {
               InteractionResult result = entity.interactAt(hand);
               if (!result.consumesAction()) {
                  result = entity.interact(hand);
               }

               if (result.consumesAction()) {
                  if (result.shouldSwing() && hand == Hand.OFF_HAND) {
                     session.sendDownstreamGamePacket(new ServerboundSwingPacket(hand));
                  }

                  return;
               }
            }
         }
      }
   }

   public static boolean canInteractWithBlock(GeyserSession session, Vector3f playerPosition, Vector3i packetBlockPosition) {
      double blockInteractionRange = session.getPlayerEntity().getBlockInteractionRange();
      double additionalRangeCheck = blockInteractionRange + 1.0;
      float minX = (float)packetBlockPosition.getX();
      float minY = (float)packetBlockPosition.getY();
      float minZ = (float)packetBlockPosition.getZ();
      float maxX = (float)(packetBlockPosition.getX() + 1);
      float maxY = (float)(packetBlockPosition.getY() + 1);
      float maxZ = (float)(packetBlockPosition.getZ() + 1);
      float diffX = Math.max(Math.max(minX - playerPosition.getX(), playerPosition.getX() - maxX), 0.0F);
      float diffY = Math.max(Math.max(minY - playerPosition.getY(), playerPosition.getY() - maxY), 0.0F);
      float diffZ = Math.max(Math.max(minZ - playerPosition.getZ(), playerPosition.getZ() - maxZ), 0.0F);
      return (double)(diffX * diffX + diffY * diffY + diffZ * diffZ) < additionalRangeCheck * additionalRangeCheck;
   }

   private boolean isIncorrectHeldItem(GeyserSession session, InventoryTransactionPacket packet) {
      int javaSlot = session.getPlayerInventory().getOffsetForHotbar(packet.getHotbarSlot());
      ItemDefinition expectedItem = ItemTranslator.getBedrockItemDefinition(session, session.getPlayerInventory().getItem(javaSlot));
      ItemDefinition heldItemId = packet.getItemInHand() == null ? ItemData.AIR.getDefinition() : packet.getItemInHand().getDefinition();
      if (!expectedItem.equals(heldItemId)) {
         session.getGeyser().getLogger().debug(session.bedrockUsername() + "'s held item has desynced! Expected: " + expectedItem + " Received: " + heldItemId);
         session.getGeyser().getLogger().debug("Packet: " + packet);
         return true;
      } else {
         return false;
      }
   }

   private boolean useItem(GeyserSession session, InventoryTransactionPacket packet, int blockState, boolean useTouchRotation) {
      PlayerInventory playerInventory = session.getPlayerInventory();
      int heldItemSlot = playerInventory.getOffsetForHotbar(packet.getHotbarSlot());
      session.getPlayerInventoryHolder().updateSlot(heldItemSlot);
      GeyserItemStack itemStack = playerInventory.getItem(heldItemSlot);
      if (itemStack.getAmount() > 1 && (itemStack.is(Items.BUCKET) || itemStack.is(Items.GLASS_BOTTLE))) {
         for (int i = 0; i < 36; i++) {
            int slot = i;
            if (i < 9) {
               slot = playerInventory.getOffsetForHotbar(i);
            }

            if (playerInventory.getItem(slot).isEmpty()) {
               session.getPlayerInventoryHolder().updateSlot(slot);
               break;
            }
         }
      }

      if (!session.isSneaking()) {
         if (BlockRegistries.INTERACTIVE.get().get(blockState)) {
            return false;
         }

         boolean mayBuild = session.getGameMode() == GameMode.SURVIVAL || session.getGameMode() == GameMode.CREATIVE;
         if (mayBuild && BlockRegistries.INTERACTIVE_MAY_BUILD.get().get(blockState)) {
            return false;
         }
      }

      session.useItem(Hand.MAIN_HAND, useTouchRotation);
      return true;
   }

   private float fixCursorValue(float value) {
      if (value <= -0.5F) {
         return -0.25F;
      } else {
         return value >= 2.0F ? 1.25F : value;
      }
   }
}
