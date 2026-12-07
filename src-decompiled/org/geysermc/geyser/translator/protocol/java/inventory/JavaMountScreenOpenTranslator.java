package org.geysermc.geyser.translator.protocol.java.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.UpdateEquipPacket;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.living.animal.horse.CamelEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.ChestedHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.LlamaEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.SkeletonHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.nautilus.NautilusEntity;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.inventory.InventoryHolder;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.inventory.InventoryTranslator;
import org.geysermc.geyser.translator.inventory.horse.DonkeyInventoryTranslator;
import org.geysermc.geyser.translator.inventory.horse.LlamaInventoryTranslator;
import org.geysermc.geyser.translator.inventory.horse.MountInventoryTranslator;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundMountScreenOpenPacket;

@Translator(
   packet = ClientboundMountScreenOpenPacket.class
)
public class JavaMountScreenOpenTranslator extends PacketTranslator<ClientboundMountScreenOpenPacket> {
   private static final String[] ACCEPTED_HORSE_ARMORS = new String[]{
      "minecraft:horsearmorleather",
      "minecraft:horsearmoriron",
      "minecraft:horsearmorgold",
      "minecraft:horsearmordiamond",
      "minecraft:copper_horse_armor",
      "minecraft:netherite_horse_armor"
   };
   private static final String[] ACCEPTED_NAUTILUS_ARMORS = new String[]{
      "minecraft:copper_nautilus_armor",
      "minecraft:iron_nautilus_armor",
      "minecraft:golden_nautilus_armor",
      "minecraft:diamond_nautilus_armor",
      "minecraft:netherite_nautilus_armor"
   };
   private static final NbtMap SADDLE_SLOT;
   private static final NbtMap CARPET_SLOT;
   private static final NbtMap HORSE_ARMOR_SLOT = buildAcceptedArmorSlot(ACCEPTED_HORSE_ARMORS, "minecraft:horsearmoriron");
   private static final NbtMap NAUTILUS_ARMOR_SLOT = buildAcceptedArmorSlot(ACCEPTED_NAUTILUS_ARMORS, "minecraft:nautilusarmor");

   private static NbtMap buildAcceptedArmorSlot(String[] accepted, String name) {
      NbtMapBuilder armorBuilder = NbtMap.builder();
      List<NbtMap> acceptedArmors = new ArrayList<>(4);

      for (String identifier : accepted) {
         NbtMapBuilder acceptedItemBuilder = NbtMap.builder().putShort("Aux", (short)32767).putString("Name", identifier);
         acceptedArmors.add(NbtMap.builder().putCompound("slotItem", acceptedItemBuilder.build()).build());
      }

      armorBuilder.putList("acceptedItems", NbtType.COMPOUND, acceptedArmors);
      NbtMapBuilder armorItem = NbtMap.builder().putShort("Aux", (short)32767).putString("Name", name);
      armorBuilder.putCompound("item", armorItem.build());
      armorBuilder.putInt("slotNumber", 1);
      return armorBuilder.build();
   }

   public void translate(GeyserSession session, ClientboundMountScreenOpenPacket packet) {
      Entity entity = session.getEntityCache().getEntityByJavaId(packet.getEntityId());
      if (entity != null) {
         UpdateEquipPacket updateEquipPacket = new UpdateEquipPacket();
         updateEquipPacket.setWindowId((short)packet.getContainerId());
         updateEquipPacket.setWindowType((short)ContainerType.HORSE.getId());
         updateEquipPacket.setUniqueEntityId(entity.geyserId());
         NbtMapBuilder builder = NbtMap.builder();
         List<NbtMap> slots = new ArrayList<>();
         int slotCount = 2;
         Objects.requireNonNull(entity);
         InventoryTranslator<Container> inventoryTranslator;
         switch (entity) {
            case LlamaEntity llamaEntity:
               if (entity.getFlag(EntityFlag.CHESTED)) {
                  slotCount += llamaEntity.getStrength() * 3;
               }

               inventoryTranslator = new LlamaInventoryTranslator(slotCount);
               slots.add(CARPET_SLOT);
               break;
            case ChestedHorseEntity ignored:
               if (entity.getFlag(EntityFlag.CHESTED)) {
                  slotCount += 15;
               }

               inventoryTranslator = new DonkeyInventoryTranslator(slotCount);
               slots.add(SADDLE_SLOT);
               break;
            case CamelEntity ignoredx:
               if (entity.getFlag(EntityFlag.CHESTED)) {
                  slotCount += 15;
               }

               inventoryTranslator = new DonkeyInventoryTranslator(slotCount);
               slots.add(SADDLE_SLOT);
               break;
            default:
               inventoryTranslator = new MountInventoryTranslator(slotCount);
               slots.add(SADDLE_SLOT);
               if (entity instanceof NautilusEntity) {
                  slots.add(NAUTILUS_ARMOR_SLOT);
               } else if (!(entity instanceof SkeletonHorseEntity)) {
                  slots.add(HORSE_ARMOR_SLOT);
               }
         }

         builder.putList("slots", NbtType.COMPOUND, slots);
         updateEquipPacket.setTag(builder.build());
         session.sendUpstreamPacket(updateEquipPacket);
         Container container = new Container(session, entity.getNametag(), packet.getContainerId(), slotCount, null);
         InventoryUtils.openInventory(new InventoryHolder(session, container, inventoryTranslator));
      }
   }

   static {
      NbtMapBuilder carpetBuilder = NbtMap.builder();
      NbtMapBuilder carpetItem = NbtMap.builder().putShort("Aux", (short)32767).putString("Name", "minecraft:carpet");
      List<NbtMap> acceptedCarpet = Collections.singletonList(NbtMap.builder().putCompound("slotItem", carpetItem.build()).build());
      carpetBuilder.putList("acceptedItems", NbtType.COMPOUND, acceptedCarpet);
      carpetBuilder.putCompound("item", carpetItem.build());
      carpetBuilder.putInt("slotNumber", 1);
      CARPET_SLOT = carpetBuilder.build();
      NbtMapBuilder saddleBuilder = NbtMap.builder();
      NbtMapBuilder acceptedSaddle = NbtMap.builder().putShort("Aux", (short)32767).putString("Name", "minecraft:saddle");
      List<NbtMap> acceptedItem = Collections.singletonList(NbtMap.builder().putCompound("slotItem", acceptedSaddle.build()).build());
      saddleBuilder.putList("acceptedItems", NbtType.COMPOUND, acceptedItem);
      saddleBuilder.putCompound("item", acceptedSaddle.build());
      saddleBuilder.putInt("slotNumber", 0);
      SADDLE_SLOT = saddleBuilder.build();
   }
}
