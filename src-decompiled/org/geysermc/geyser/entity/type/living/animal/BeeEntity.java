package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.type.BooleanProperty;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.LongEntityMetadata;

public class BeeEntity extends AnimalEntity {
   public static final BooleanProperty NECTAR_PROPERTY = new BooleanProperty(Identifier.of("has_nectar"), false);

   public BeeEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setBeeFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      if ((xd & 2) == 2) {
         EntityEventPacket packet = new EntityEventPacket();
         packet.setRuntimeEntityId(this.geyserId);
         packet.setType(EntityEventType.ATTACK_START);
         packet.setData(0);
         this.session.sendUpstreamPacket(packet);
      }

      this.metadata.put(EntityDataTypes.MARK_VARIANT, (xd & 4) == 4 ? 1 : 0);
      NECTAR_PROPERTY.apply(this.propertyManager, Boolean.valueOf((xd & 8) == 8));
      this.updateBedrockEntityProperties();
   }

   public void setAngerTime(LongEntityMetadata entityMetadata) {
      long time = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.ANGRY, time > 0L && time - this.session.getGameTicks() > 0L);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.BEE_FOOD;
   }
}
