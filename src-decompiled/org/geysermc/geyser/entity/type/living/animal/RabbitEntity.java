package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class RabbitEntity extends AnimalEntity {
   private boolean isKillerBunny;

   public RabbitEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setRabbitVariant(IntEntityMetadata entityMetadata) {
      int variant = entityMetadata.getPrimitiveValue();
      this.isKillerBunny = variant == 99;
      if (this.isKillerBunny) {
         variant = 1;
      }

      this.setFlag(EntityFlag.BRIBED, this.isKillerBunny);
      this.metadata.put(EntityDataTypes.VARIANT, variant);
   }

   @Override
   protected String standardDisplayName() {
      return this.isKillerBunny ? EntityUtils.translatedEntityName(Key.key("killer_bunny"), this.session) : super.standardDisplayName();
   }

   @Override
   protected float getAdultSize() {
      return 0.55F;
   }

   @Override
   protected float getBabySize() {
      return 0.35F;
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.RABBIT_FOOD;
   }
}
