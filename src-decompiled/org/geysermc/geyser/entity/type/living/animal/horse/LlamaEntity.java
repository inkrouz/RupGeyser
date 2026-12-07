package org.geysermc.geyser.entity.type.living.animal.horse;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class LlamaEntity extends ChestedHorseEntity {
   private int strength = 1;

   public LlamaEntity(EntitySpawnContext context) {
      super(context);
      this.metadata.put(EntityDataTypes.CONTAINER_STRENGTH_MODIFIER, 3);
   }

   public void setStrength(IntEntityMetadata entityMetadata) {
      this.strength = MathUtils.constrain(entityMetadata.getPrimitiveValue(), 1, 5);
      this.metadata.put(EntityDataTypes.STRENGTH, this.strength);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.LLAMA_FOOD;
   }

   @Override
   protected boolean canUseSlot(EquipmentSlot slot) {
      return true;
   }

   @Generated
   public int getStrength() {
      return this.strength;
   }
}
