package org.geysermc.geyser.entity;

import java.util.List;
import java.util.function.BiConsumer;
import lombok.Generated;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.factory.EntityFactory;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.impl.IdentifierImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.translator.entity.EntityMetadataTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public class VanillaEntityType<T extends Entity> extends EntityTypeDefinition<T> {
   private final GeyserEntityType entityType;

   public VanillaEntityType(
      EntityFactory<T> factory,
      GeyserEntityType entityType,
      float width,
      float height,
      float offset,
      BedrockEntityDefinition bedrockDefinition,
      List<EntityMetadataTranslator<? super T, ?, ?>> translators
   ) {
      super(factory, entityType, width, height, offset, bedrockDefinition, translators);
      this.entityType = entityType;
   }

   @Override
   public boolean is(EntityType builtin) {
      return this.entityType.is(builtin);
   }

   public static <T extends Entity> VanillaEntityType.Builder<T> builder(EntityFactory<T> factory) {
      return new VanillaEntityType.Builder<>(factory);
   }

   public static <T extends Entity> VanillaEntityType.Builder<T> inherited(EntityFactory<T> factory, EntityTypeBase<? super T> parent) {
      return new VanillaEntityType.Builder<>(factory, parent.width, parent.height, parent.offset, new ObjectArrayList<>(parent.translators));
   }

   @Generated
   public GeyserEntityType entityType() {
      return this.entityType;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof VanillaEntityType<?> other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (!super.equals(o)) {
         return false;
      } else {
         Object this$entityType = this.entityType();
         Object other$entityType = other.entityType();
         return this$entityType == null ? other$entityType == null : this$entityType.equals(other$entityType);
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof VanillaEntityType;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      Object $entityType = this.entityType();
      return result * 59 + ($entityType == null ? 43 : $entityType.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "VanillaEntityType(super=" + super.toString() + ", entityType=" + this.entityType() + ")";
   }

   public static class Builder<T extends Entity> extends EntityTypeDefinition.Builder<T> {
      protected GeyserEntityType type;
      protected BedrockEntityDefinition bedrockDefinition;

      protected Builder(EntityFactory<T> factory) {
         super(factory);
      }

      protected Builder(EntityFactory<T> factory, float width, float height, float offset, List<EntityMetadataTranslator<? super T, ?, ?>> translators) {
         super(factory, width, height, offset, translators);
      }

      public VanillaEntityType.Builder<T> type(EntityType type) {
         this.type = GeyserEntityType.ofVanilla(type);
         this.bedrockIdentifier = null;
         return this;
      }

      public VanillaEntityType.Builder<T> bedrockIdentifier(String bedrockIdentifier) {
         return (VanillaEntityType.Builder<T>)super.bedrockIdentifier(bedrockIdentifier);
      }

      public VanillaEntityType.Builder<T> width(float width) {
         return (VanillaEntityType.Builder<T>)super.width(width);
      }

      public VanillaEntityType.Builder<T> height(float height) {
         return (VanillaEntityType.Builder<T>)super.height(height);
      }

      public VanillaEntityType.Builder<T> heightAndWidth(float value) {
         return (VanillaEntityType.Builder<T>)super.heightAndWidth(value);
      }

      public VanillaEntityType.Builder<T> offset(float offset) {
         return (VanillaEntityType.Builder<T>)super.offset(offset);
      }

      public VanillaEntityType.Builder<T> property(PropertyType<?, ?> propertyType) {
         return (VanillaEntityType.Builder<T>)super.property(propertyType);
      }

      public <U, EM extends EntityMetadata<U, ? extends MetadataType<U>>> VanillaEntityType.Builder<T> addTranslator(
         MetadataType<U> type, BiConsumer<T, EM> translateFunction
      ) {
         return (VanillaEntityType.Builder<T>)super.addTranslator(type, translateFunction);
      }

      public VanillaEntityType.Builder<T> addTranslator(EntityMetadataTranslator<T, ?, ?> translator) {
         return (VanillaEntityType.Builder<T>)super.addTranslator(translator);
      }

      public VanillaEntityType.Builder<T> bedrockDefinition(BedrockEntityDefinition bedrockDefinition) {
         this.bedrockDefinition = bedrockDefinition;
         return this;
      }

      public VanillaEntityType<T> build() {
         return this.build(true);
      }

      public VanillaEntityType<T> build(boolean register) {
         if (register) {
            if (this.type == null) {
               throw new IllegalStateException("Missing entity type!");
            }

            if (this.bedrockDefinition == null) {
               Identifier identifier = (Identifier)(this.bedrockIdentifier == null ? this.type.identifier() : IdentifierImpl.parse(this.bedrockIdentifier));
               if (Registries.BEDROCK_ENTITY_DEFINITIONS.get().containsKey(identifier)) {
                  throw new IllegalStateException("Duplicate bedrock identifier: " + this.bedrockIdentifier);
               }

               this.bedrockDefinition = BedrockEntityDefinition.builder().properties(this.propertiesBuilder).identifier(identifier).build();
               Registries.BEDROCK_ENTITY_DEFINITIONS.register(identifier, this.bedrockDefinition);
            }
         }

         VanillaEntityType<T> definition = new VanillaEntityType<>(
            this.factory, this.type, this.width, this.height, this.offset, this.bedrockDefinition, this.translators
         );
         if (register && this.type != null) {
            Registries.JAVA_ENTITY_TYPES.get().putIfAbsent(definition.entityType(), definition);
            Registries.JAVA_ENTITY_IDENTIFIERS.get().putIfAbsent(this.type.identifier().toString(), definition);
         }

         return definition;
      }
   }
}
