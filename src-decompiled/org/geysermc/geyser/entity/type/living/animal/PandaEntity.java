package org.geysermc.geyser.entity.type.living.animal;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;

public class PandaEntity extends AnimalEntity {
   private PandaEntity.Gene mainGene = PandaEntity.Gene.NORMAL;
   private PandaEntity.Gene hiddenGene = PandaEntity.Gene.NORMAL;

   public PandaEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setEatingCounter(IntEntityMetadata entityMetadata) {
      int count = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.EATING, count > 0);
      this.metadata.put(EntityDataTypes.EATING_COUNTER, count);
      if (count != 0) {
         EntityEventPacket packet = new EntityEventPacket();
         packet.setRuntimeEntityId(this.geyserId);
         packet.setType(EntityEventType.EATING_ITEM);
         packet.setData(this.session.getItemMappings().getMapping(this.getMainHandItem()).getBedrockDefinition().getRuntimeId() << 16);
         this.session.sendUpstreamPacket(packet);
      }
   }

   public void setMainGene(ByteEntityMetadata entityMetadata) {
      this.mainGene = PandaEntity.Gene.fromId(entityMetadata.getPrimitiveValue());
      this.updateAppearance();
   }

   public void setHiddenGene(ByteEntityMetadata entityMetadata) {
      this.hiddenGene = PandaEntity.Gene.fromId(entityMetadata.getPrimitiveValue());
      this.updateAppearance();
   }

   public void setPandaFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.SNEEZING, (xd & 2) == 2);
      this.setFlag(EntityFlag.ROLLING, (xd & 4) == 4);
      this.setFlag(EntityFlag.SITTING, (xd & 8) == 8);
      this.metadata.put(EntityDataTypes.SITTING_AMOUNT, (xd & 8) == 8 ? 1.0F : 0.0F);
      this.metadata.put(EntityDataTypes.SITTING_AMOUNT_PREVIOUS, (xd & 8) == 8 ? 1.0F : 0.0F);
      this.setFlag(EntityFlag.LAYING_DOWN, (xd & 16) == 16);
   }

   @Nullable
   @Override
   protected Tag<Item> getFoodTag() {
      return ItemTag.PANDA_FOOD;
   }

   @NonNull
   @Override
   protected InteractiveTag testMobInteraction(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      return this.mainGene == PandaEntity.Gene.WORRIED && this.session.isThunder() ? InteractiveTag.NONE : super.testMobInteraction(hand, itemInHand);
   }

   @NonNull
   @Override
   protected InteractionResult mobInteract(@NonNull Hand hand, @NonNull GeyserItemStack itemInHand) {
      if (this.mainGene == PandaEntity.Gene.WORRIED && this.session.isThunder()) {
         return InteractionResult.PASS;
      } else if (this.getFlag(EntityFlag.LAYING_DOWN)) {
         return InteractionResult.SUCCESS;
      } else if (this.canEat(itemInHand)) {
         if (this.getFlag(EntityFlag.BABY)) {
            this.playEntityEvent(EntityEventType.BABY_ANIMAL_FEED);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   private void updateAppearance() {
      if (this.mainGene.isRecessive) {
         if (this.mainGene == this.hiddenGene) {
            this.metadata.put(EntityDataTypes.VARIANT, this.mainGene.ordinal());
         } else {
            this.metadata.put(EntityDataTypes.VARIANT, PandaEntity.Gene.NORMAL.ordinal());
         }
      } else {
         this.metadata.put(EntityDataTypes.VARIANT, this.mainGene.ordinal());
      }
   }

   static enum Gene {
      NORMAL(false),
      LAZY(false),
      WORRIED(false),
      PLAYFUL(false),
      BROWN(true),
      WEAK(true),
      AGGRESSIVE(false);

      private static final PandaEntity.Gene[] VALUES = values();
      private final boolean isRecessive;

      private Gene(boolean isRecessive) {
         this.isRecessive = isRecessive;
      }

      @Nullable
      private static PandaEntity.Gene fromId(int id) {
         return id >= 0 && id < VALUES.length ? VALUES[id] : NORMAL;
      }
   }
}
