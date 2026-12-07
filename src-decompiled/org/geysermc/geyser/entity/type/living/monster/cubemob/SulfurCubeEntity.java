package org.geysermc.geyser.entity.type.living.monster.cubemob;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.StringEnumProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class SulfurCubeEntity extends AbstractCubeEntity {
   private static final Map<Tag<Item>, String> ARCHETYPE_MAPPING = new HashMap<>();
   private static final List<String> BEDROCK_ARCHETYPES = new ArrayList<>();
   public static StringEnumProperty SULFUR_CUBE_ARCHETYPE_PROPERTY = new StringEnumProperty(
      Identifier.of("minecraft", "sulfur_cube_archetype"), BEDROCK_ARCHETYPES, 0
   );
   private int previousFuseTickTime = -1;
   private int fuseTickTime = -1;

   public SulfurCubeEntity(EntitySpawnContext context) {
      super(context);
   }

   @Override
   public void setBody(GeyserItemStack stack) {
      MobEquipmentPacket handPacket = new MobEquipmentPacket();
      handPacket.setRuntimeEntityId(this.geyserId);
      handPacket.setItem(ItemTranslator.translateToBedrock(this.session, stack));
      handPacket.setHotbarSlot(0);
      handPacket.setInventorySlot(0);
      handPacket.setContainerId(0);
      this.session.sendUpstreamPacket(handPacket);
      LevelSoundEventPacket levelSoundEventPacket = new LevelSoundEventPacket();
      if (stack.isEmpty()) {
         levelSoundEventPacket.setSound(SoundEvent.EJECT_BLOCK);
      } else {
         levelSoundEventPacket.setSound(SoundEvent.ABSORB_BLOCK);
      }

      levelSoundEventPacket.setPosition(this.bedrockPosition());
      levelSoundEventPacket.setExtraData(-1);
      levelSoundEventPacket.setIdentifier("minecraft:sulfur_cube");
      levelSoundEventPacket.setEntityUniqueId(this.geyserId());
      this.session.sendUpstreamPacket(levelSoundEventPacket);
      if (stack.isEmpty()) {
         this.updateProperty(SULFUR_CUBE_ARCHETYPE_PROPERTY, "none");
      } else {
         String archetype = null;

         for (Entry<Tag<Item>, String> entry : ARCHETYPE_MAPPING.entrySet()) {
            if (stack.is(this.session, entry.getKey())) {
               archetype = entry.getValue();
               break;
            }
         }

         if (archetype == null) {
            archetype = "regular";
         }

         this.updateProperty(SULFUR_CUBE_ARCHETYPE_PROPERTY, archetype);
      }
   }

   @Override
   public void setCubeScale(IntEntityMetadata entityMetadata) {
   }

   @Override
   public void tick() {
      super.tick();
      if (this.fuseTickTime > 0) {
         this.fuseTickTime--;
      }

      if (this.previousFuseTickTime != this.fuseTickTime) {
         this.metadata.put(EntityDataTypes.FUSE_TIME, this.fuseTickTime);
         this.updateBedrockMetadata();
         this.previousFuseTickTime = this.fuseTickTime;
      }
   }

   @Override
   protected float getBabySize() {
      return 1.0F;
   }

   public void setMaxFuse(IntEntityMetadata entityMetadata) {
      this.fuseTickTime = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.FUSE_TIME, this.fuseTickTime);
   }

   static {
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_BOUNCY, "bouncy");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_REGULAR, "regular");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY, "slow_bouncy");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_SLOW_FLAT, "slow_flat");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_FAST_FLAT, "fast_flat");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_LIGHT, "light");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_FAST_SLIDING, "fast_sliding");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_SLOW_SLIDING, "slow_sliding");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_STICKY, "sticky");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_HIGH_RESISTANCE, "high_resistance");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE, "explosive");
      ARCHETYPE_MAPPING.put(ItemTag.SULFUR_CUBE_ARCHETYPE_HOT, "hot");
      BEDROCK_ARCHETYPES.add("none");
      BEDROCK_ARCHETYPES.addAll(ARCHETYPE_MAPPING.values());
   }
}
