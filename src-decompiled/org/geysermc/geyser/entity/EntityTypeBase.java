package org.geysermc.geyser.entity;

import java.util.List;
import java.util.function.BiConsumer;
import lombok.Generated;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.translator.entity.EntityMetadataTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;

public class EntityTypeBase<T extends Entity> {
   protected final float width;
   protected final float height;
   protected final float offset;
   protected final List<EntityMetadataTranslator<? super T, ?, ?>> translators;

   public EntityTypeBase(float width, float height, float offset, List<EntityMetadataTranslator<? super T, ?, ?>> translators) {
      this.width = width;
      this.height = height;
      this.offset = offset;
      this.translators = translators;
   }

   public static <T extends Entity> EntityTypeBase.Builder<T> baseBuilder(Class<T> clazz) {
      return new EntityTypeBase.Builder<>(clazz);
   }

   public static <T extends Entity> EntityTypeBase.Builder<T> baseInherited(Class<T> clazz, EntityTypeBase<? super T> parent) {
      return new EntityTypeBase.Builder<>(parent.width, parent.height, parent.offset, new ObjectArrayList<>(parent.translators));
   }

   public <M> void translateMetadata(T entity, EntityMetadata<M, ? extends MetadataType<M>> metadata) {
      EntityMetadataTranslator<? super T, M, EntityMetadata<M, ? extends MetadataType<M>>> translator = (EntityMetadataTranslator<? super T, M, EntityMetadata<M, ? extends MetadataType<M>>>)this.translators
         .get(metadata.getId());
      if (translator != null) {
         if (translator.acceptedType() != metadata.getType()) {
            GeyserImpl.getInstance()
               .getLogger()
               .warning(
                  "Metadata ID "
                     + metadata.getId()
                     + " was received with type "
                     + metadata.getType()
                     + " but we expected "
                     + translator.acceptedType()
                     + " for "
                     + entity.getJavaDefinition().type()
               );
            if (GeyserImpl.getInstance().config().debugMode()) {
               GeyserImpl.getInstance().getLogger().debug(metadata.toString());
            }
         } else {
            translator.translate(entity, metadata);
         }
      }
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EntityTypeBase<?> other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (Float.compare(this.width(), other.width()) != 0) {
         return false;
      } else if (Float.compare(this.height(), other.height()) != 0) {
         return false;
      } else if (Float.compare(this.offset(), other.offset()) != 0) {
         return false;
      } else {
         Object this$translators = this.translators();
         Object other$translators = other.translators();
         return this$translators == null ? other$translators == null : this$translators.equals(other$translators);
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof EntityTypeBase;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.width());
      result = result * 59 + Float.floatToIntBits(this.height());
      result = result * 59 + Float.floatToIntBits(this.offset());
      Object $translators = this.translators();
      return result * 59 + ($translators == null ? 43 : $translators.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "EntityTypeBase(width=" + this.width() + ", height=" + this.height() + ", offset=" + this.offset() + ", translators=" + this.translators() + ")";
   }

   @Generated
   public float width() {
      return this.width;
   }

   @Generated
   public float height() {
      return this.height;
   }

   @Generated
   public float offset() {
      return this.offset;
   }

   @Generated
   public List<EntityMetadataTranslator<? super T, ?, ?>> translators() {
      return this.translators;
   }

   public static class Builder<T extends Entity> {
      protected float width;
      protected float height;
      protected float offset;
      protected final List<EntityMetadataTranslator<? super T, ?, ?>> translators;

      protected Builder() {
         this.translators = new ObjectArrayList<>();
      }

      protected Builder(Class<T> clazz) {
         this();
      }

      protected Builder(float width, float height, float offset, List<EntityMetadataTranslator<? super T, ?, ?>> translators) {
         this.width = width;
         this.height = height;
         this.offset = offset;
         this.translators = translators;
      }

      public EntityTypeBase.Builder<T> heightAndWidth(float value) {
         this.height = value;
         this.width = value;
         return this;
      }

      public EntityTypeBase.Builder<T> offset(float offset) {
         this.offset = offset;
         return this;
      }

      public <U, EM extends EntityMetadata<U, ? extends MetadataType<U>>> EntityTypeBase.Builder<T> addTranslator(
         MetadataType<U> type, BiConsumer<T, EM> translateFunction
      ) {
         this.translators.add(new EntityMetadataTranslator<>(type, translateFunction));
         return this;
      }

      public EntityTypeBase.Builder<T> addTranslator(EntityMetadataTranslator<T, ?, ?> translator) {
         this.translators.add(translator);
         return this;
      }

      public EntityTypeBase<T> build() {
         return new EntityTypeBase<>(this.width, this.height, this.offset, this.translators);
      }

      @Generated
      public EntityTypeBase.Builder<T> width(final float width) {
         this.width = width;
         return this;
      }

      @Generated
      public EntityTypeBase.Builder<T> height(final float height) {
         this.height = height;
         return this;
      }
   }
}
