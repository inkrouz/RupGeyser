package org.geysermc.geyser.entity;

import java.util.List;
import java.util.function.BiConsumer;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperty;
import org.geysermc.geyser.entity.factory.EntityFactory;
import org.geysermc.geyser.entity.properties.GeyserEntityProperties;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.translator.entity.EntityMetadataTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public abstract class EntityTypeDefinition<T extends Entity> extends EntityTypeBase<T> {
   private final EntityFactory<T> factory;
   private final GeyserEntityType type;
   private final BedrockEntityDefinition defaultBedrockDefinition;

   public EntityTypeDefinition(
      EntityFactory<T> factory,
      GeyserEntityType type,
      float width,
      float height,
      float offset,
      BedrockEntityDefinition defaultBedrockDefinition,
      List<EntityMetadataTranslator<? super T, ?, ?>> translators
   ) {
      super(width, height, offset, translators);
      this.type = type;
      this.factory = factory;
      this.defaultBedrockDefinition = defaultBedrockDefinition;
   }

   public abstract boolean is(EntityType EntityType);

   @Generated
   public EntityFactory<T> factory() {
      return this.factory;
   }

   @Generated
   public GeyserEntityType type() {
      return this.type;
   }

   @Generated
   public BedrockEntityDefinition defaultBedrockDefinition() {
      return this.defaultBedrockDefinition;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EntityTypeDefinition<?> other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (!super.equals(o)) {
         return false;
      } else {
         Object this$factory = this.factory();
         Object other$factory = other.factory();
         if (this$factory == null ? other$factory == null : this$factory.equals(other$factory)) {
            Object this$type = this.type();
            Object other$type = other.type();
            if (this$type == null ? other$type == null : this$type.equals(other$type)) {
               Object this$defaultBedrockDefinition = this.defaultBedrockDefinition();
               Object other$defaultBedrockDefinition = other.defaultBedrockDefinition();
               return this$defaultBedrockDefinition == null
                  ? other$defaultBedrockDefinition == null
                  : this$defaultBedrockDefinition.equals(other$defaultBedrockDefinition);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof EntityTypeDefinition;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      Object $factory = this.factory();
      result = result * 59 + ($factory == null ? 43 : $factory.hashCode());
      Object $type = this.type();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $defaultBedrockDefinition = this.defaultBedrockDefinition();
      return result * 59 + ($defaultBedrockDefinition == null ? 43 : $defaultBedrockDefinition.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "EntityTypeDefinition(super="
         + super.toString()
         + ", factory="
         + this.factory()
         + ", type="
         + this.type()
         + ", defaultBedrockDefinition="
         + this.defaultBedrockDefinition()
         + ")";
   }

   public abstract static class Builder<T extends Entity> extends EntityTypeBase.Builder<T> {
      protected final EntityFactory<T> factory;
      protected String bedrockIdentifier;
      protected GeyserEntityProperties.Builder propertiesBuilder;

      protected Builder(EntityFactory<T> factory) {
         this.factory = factory;
      }

      protected Builder(EntityFactory<T> factory, float width, float height, float offset, List<EntityMetadataTranslator<? super T, ?, ?>> translators) {
         super(width, height, offset, translators);
         this.factory = factory;
      }

      public EntityTypeDefinition.Builder<T> width(float width) {
         return (EntityTypeDefinition.Builder<T>)super.width(width);
      }

      public EntityTypeDefinition.Builder<T> height(float height) {
         return (EntityTypeDefinition.Builder<T>)super.height(height);
      }

      public EntityTypeDefinition.Builder<T> heightAndWidth(float value) {
         return (EntityTypeDefinition.Builder<T>)super.heightAndWidth(value);
      }

      public EntityTypeDefinition.Builder<T> offset(float offset) {
         return (EntityTypeDefinition.Builder<T>)super.offset(offset);
      }

      public <U, EM extends EntityMetadata<U, ? extends MetadataType<U>>> EntityTypeDefinition.Builder<T> addTranslator(
         MetadataType<U> type, BiConsumer<T, EM> translateFunction
      ) {
         return (EntityTypeDefinition.Builder<T>)super.addTranslator(type, translateFunction);
      }

      public EntityTypeDefinition.Builder<T> addTranslator(EntityMetadataTranslator<T, ?, ?> translator) {
         return (EntityTypeDefinition.Builder<T>)super.addTranslator(translator);
      }

      public EntityTypeDefinition.Builder<T> property(PropertyType<?, ?> propertyType) {
         if (this.propertiesBuilder == null) {
            this.propertiesBuilder = new GeyserEntityProperties.Builder(this.bedrockIdentifier);
         }

         this.propertiesBuilder.add((PropertyType<?, ? extends EntityProperty>)propertyType);
         return this;
      }

      @Generated
      public EntityTypeDefinition.Builder<T> bedrockIdentifier(final String bedrockIdentifier) {
         this.bedrockIdentifier = bedrockIdentifier;
         return this;
      }
   }
}
