package org.geysermc.geyser.item.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.item.custom.CustomRenderOffsets;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponentMap;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GeyserProvided;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.impl.GeyserCoreProvided;
import org.geysermc.geyser.item.custom.impl.ItemDataComponentImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.geysermc.geyser.util.AnnotationUtils;

public class GeyserCustomItemDefinition implements CustomItemDefinition {
   @NonNull
   private final Identifier bedrockIdentifier;
   @NonNull
   private final String displayName;
   @NonNull
   private final Identifier model;
   @NonNull
   private final String icon;
   @NonNull
   private final List<MinecraftPredicate<? super ItemPredicateContext>> predicates;
   private final PredicateStrategy predicateStrategy;
   private final int priority;
   @NonNull
   private final CustomItemBedrockOptions bedrockOptions;
   @NonNull
   private final ItemDataComponentMap components;
   @NonNull
   private final List<Identifier> removedComponents;
   private final CustomRenderOffsets renderOffsets;
   private final boolean isOldConvertedItem;
   private final int textureSize;

   public GeyserCustomItemDefinition(GeyserCustomItemDefinition.Builder builder) {
      this.bedrockIdentifier = builder.bedrockIdentifier;
      this.displayName = builder.displayName;
      this.model = builder.model;
      String setIcon = builder.bedrockOptions.icon();
      this.icon = setIcon == null ? this.bedrockIdentifier().toString().replaceAll(":", ".").replaceAll("/", "_") : setIcon;
      this.predicates = List.copyOf(builder.predicates);
      this.predicateStrategy = builder.predicateStrategy;
      this.priority = builder.priority;
      this.bedrockOptions = builder.bedrockOptions;
      this.components = new GeyserCustomItemDefinition.ComponentMapItem(builder.components);
      this.removedComponents = builder.removedComponents;
      this.renderOffsets = builder.renderOffsets;
      this.textureSize = builder.textureSize;
      this.isOldConvertedItem = builder.isOldConvertedItem;
   }

   @NonNull
   @Override
   public Identifier bedrockIdentifier() {
      return this.bedrockIdentifier;
   }

   @NonNull
   @Override
   public String displayName() {
      return this.displayName;
   }

   @NonNull
   @Override
   public Identifier model() {
      return this.model;
   }

   @NonNull
   @Override
   public String icon() {
      return this.icon;
   }

   @NonNull
   @Override
   public List<MinecraftPredicate<? super ItemPredicateContext>> predicates() {
      return this.predicates;
   }

   @NonNull
   @Override
   public PredicateStrategy predicateStrategy() {
      return this.predicateStrategy;
   }

   @Override
   public int priority() {
      return this.priority;
   }

   @NonNull
   @Override
   public CustomItemBedrockOptions bedrockOptions() {
      return this.bedrockOptions;
   }

   @NonNull
   @Override
   public ItemDataComponentMap components() {
      return this.components;
   }

   @NonNull
   @Override
   public List<Identifier> removedComponents() {
      return this.removedComponents;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserCustomItemDefinition other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.priority != other.priority) {
         return false;
      } else if (this.isOldConvertedItem() != other.isOldConvertedItem()) {
         return false;
      } else if (this.getTextureSize() != other.getTextureSize()) {
         return false;
      } else {
         Object this$bedrockIdentifier = this.bedrockIdentifier;
         Object other$bedrockIdentifier = other.bedrockIdentifier;
         if (this$bedrockIdentifier == null ? other$bedrockIdentifier == null : this$bedrockIdentifier.equals(other$bedrockIdentifier)) {
            Object this$displayName = this.displayName;
            Object other$displayName = other.displayName;
            if (this$displayName == null ? other$displayName == null : this$displayName.equals(other$displayName)) {
               Object this$model = this.model;
               Object other$model = other.model;
               if (this$model == null ? other$model == null : this$model.equals(other$model)) {
                  Object this$icon = this.icon;
                  Object other$icon = other.icon;
                  if (this$icon == null ? other$icon == null : this$icon.equals(other$icon)) {
                     Object this$predicates = this.predicates;
                     Object other$predicates = other.predicates;
                     if (this$predicates == null ? other$predicates == null : this$predicates.equals(other$predicates)) {
                        Object this$predicateStrategy = this.predicateStrategy;
                        Object other$predicateStrategy = other.predicateStrategy;
                        if (this$predicateStrategy == null ? other$predicateStrategy == null : this$predicateStrategy.equals(other$predicateStrategy)) {
                           Object this$bedrockOptions = this.bedrockOptions;
                           Object other$bedrockOptions = other.bedrockOptions;
                           if (this$bedrockOptions == null ? other$bedrockOptions == null : this$bedrockOptions.equals(other$bedrockOptions)) {
                              Object this$components = this.components;
                              Object other$components = other.components;
                              if (this$components == null ? other$components == null : this$components.equals(other$components)) {
                                 Object this$removedComponents = this.removedComponents;
                                 Object other$removedComponents = other.removedComponents;
                                 if (this$removedComponents == null ? other$removedComponents == null : this$removedComponents.equals(other$removedComponents)) {
                                    Object this$renderOffsets = this.getRenderOffsets();
                                    Object other$renderOffsets = other.getRenderOffsets();
                                    return this$renderOffsets == null ? other$renderOffsets == null : this$renderOffsets.equals(other$renderOffsets);
                                 } else {
                                    return false;
                                 }
                              } else {
                                 return false;
                              }
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserCustomItemDefinition;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.priority;
      result = result * 59 + (this.isOldConvertedItem() ? 79 : 97);
      result = result * 59 + this.getTextureSize();
      Object $bedrockIdentifier = this.bedrockIdentifier;
      result = result * 59 + ($bedrockIdentifier == null ? 43 : $bedrockIdentifier.hashCode());
      Object $displayName = this.displayName;
      result = result * 59 + ($displayName == null ? 43 : $displayName.hashCode());
      Object $model = this.model;
      result = result * 59 + ($model == null ? 43 : $model.hashCode());
      Object $icon = this.icon;
      result = result * 59 + ($icon == null ? 43 : $icon.hashCode());
      Object $predicates = this.predicates;
      result = result * 59 + ($predicates == null ? 43 : $predicates.hashCode());
      Object $predicateStrategy = this.predicateStrategy;
      result = result * 59 + ($predicateStrategy == null ? 43 : $predicateStrategy.hashCode());
      Object $bedrockOptions = this.bedrockOptions;
      result = result * 59 + ($bedrockOptions == null ? 43 : $bedrockOptions.hashCode());
      Object $components = this.components;
      result = result * 59 + ($components == null ? 43 : $components.hashCode());
      Object $removedComponents = this.removedComponents;
      result = result * 59 + ($removedComponents == null ? 43 : $removedComponents.hashCode());
      Object $renderOffsets = this.getRenderOffsets();
      return result * 59 + ($renderOffsets == null ? 43 : $renderOffsets.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserCustomItemDefinition(bedrockIdentifier="
         + this.bedrockIdentifier
         + ", displayName="
         + this.displayName
         + ", model="
         + this.model
         + ", icon="
         + this.icon
         + ", predicates="
         + this.predicates
         + ", predicateStrategy="
         + this.predicateStrategy
         + ", priority="
         + this.priority
         + ", bedrockOptions="
         + this.bedrockOptions
         + ", components="
         + this.components
         + ", removedComponents="
         + this.removedComponents
         + ", renderOffsets="
         + this.getRenderOffsets()
         + ", isOldConvertedItem="
         + this.isOldConvertedItem()
         + ", textureSize="
         + this.getTextureSize()
         + ")";
   }

   @Generated
   public CustomRenderOffsets getRenderOffsets() {
      return this.renderOffsets;
   }

   @Generated
   public boolean isOldConvertedItem() {
      return this.isOldConvertedItem;
   }

   @Generated
   public int getTextureSize() {
      return this.textureSize;
   }

   public static class Builder implements CustomItemDefinition.Builder {
      private final Identifier bedrockIdentifier;
      private final Identifier model;
      private final List<MinecraftPredicate<? super ItemPredicateContext>> predicates = new ArrayList<>();
      private final Reference2ObjectMap<ItemDataComponent<?>, Object> components = new Reference2ObjectOpenHashMap<>();
      private final List<Identifier> removedComponents = new ArrayList<>();
      private String displayName;
      private int priority = 0;
      private CustomItemBedrockOptions bedrockOptions = CustomItemBedrockOptions.builder().build();
      private PredicateStrategy predicateStrategy = PredicateStrategy.AND;
      private CustomRenderOffsets renderOffsets;
      private boolean isOldConvertedItem = false;
      private int textureSize = 16;

      public Builder(@NonNull Identifier bedrockIdentifier, @NonNull Identifier model) {
         Objects.requireNonNull(bedrockIdentifier, "bedrockIdentifier cannot be null");
         Objects.requireNonNull(model, "model cannot be null");
         this.bedrockIdentifier = bedrockIdentifier;
         this.displayName = bedrockIdentifier.toString();
         this.model = model;
      }

      @Override
      public CustomItemDefinition.Builder displayName(@NonNull String displayName) {
         Objects.requireNonNull(displayName, "displayName cannot be null");
         this.displayName = displayName;
         return this;
      }

      @Override
      public CustomItemDefinition.Builder priority(int priority) {
         this.priority = priority;
         return this;
      }

      @Override
      public CustomItemDefinition.Builder bedrockOptions(@NonNull CustomItemBedrockOptions.Builder options) {
         Objects.requireNonNull(options, "options cannot be null");
         this.bedrockOptions = options.build();
         return this;
      }

      @Override
      public CustomItemDefinition.Builder predicate(@NonNull MinecraftPredicate<? super ItemPredicateContext> predicate) {
         Objects.requireNonNull(predicate, "predicate cannot be null");
         boolean isApiProvided = AnnotationUtils.hasAnnotationRecursive(predicate.getClass(), GeyserProvided.class);
         boolean isCoreImpl = AnnotationUtils.hasAnnotationRecursive(predicate.getClass(), GeyserCoreProvided.class);
         if (isApiProvided && !isCoreImpl) {
            throw new IllegalArgumentException(
               "Found custom implementation (%s) of Geyser-provided predicate! Use the predicate creators provided in the api instead."
                  .formatted(predicate.getClass().getName())
            );
         } else {
            this.predicates.add(predicate);
            return this;
         }
      }

      @Override
      public CustomItemDefinition.Builder predicateStrategy(@NonNull PredicateStrategy strategy) {
         Objects.requireNonNull(strategy, "strategy cannot be null");
         this.predicateStrategy = strategy;
         return this;
      }

      @Override
      public <T> CustomItemDefinition.Builder component(@NonNull ItemDataComponent<T> component, @NonNull T value) {
         Objects.requireNonNull(component, "component cannot be null");
         Objects.requireNonNull(value, "value cannot be null");
         if (component instanceof ItemDataComponentImpl<T> dataComponent) {
            if (this.removedComponents.contains(component.identifier())) {
               throw new IllegalArgumentException("Tried to add earlier removed component " + component.identifier());
            } else if (!component.vanilla() && !(this instanceof GeyserNonVanillaCustomItemDefinition.Builder)) {
               throw new IllegalArgumentException("That component cannot be used for vanilla items");
            } else if (!dataComponent.validate(value)) {
               throw new IllegalArgumentException("Value " + value + " is invalid for " + component);
            } else {
               this.components.put(component, value);
               return this;
            }
         } else {
            throw new IllegalArgumentException(
               "Cannot use custom implementations of the DataComponent<T> interface! Found: " + component.getClass().getSimpleName()
            );
         }
      }

      public <T> GeyserCustomItemDefinition.Builder geyserComponent(ItemDataComponent<T> component, T value) {
         this.components.put(component, value);
         return this;
      }

      @Override
      public CustomItemDefinition.Builder removeComponent(@NonNull Identifier component) {
         Objects.requireNonNull(component, "component cannot be null");
         if (this.components.keySet().stream().map(ItemDataComponent::identifier).anyMatch(identifier -> identifier.equals(component))) {
            throw new IllegalArgumentException("Tried to remove earlier added component " + component);
         } else {
            this.removedComponents.add(component);
            return this;
         }
      }

      public void renderOffsets(CustomRenderOffsets offsets) {
         this.renderOffsets = offsets;
      }

      public void isOldConvertedItem() {
         this.isOldConvertedItem = true;
      }

      public void textureSize(int textureSize) {
         this.textureSize = textureSize;
      }

      @Override
      public CustomItemDefinition build() {
         return new GeyserCustomItemDefinition(this);
      }
   }

   private static record ComponentMapItem(Reference2ObjectMap<ItemDataComponent<?>, Object> components) implements ItemDataComponentMap {
      @Override
      public <T> T get(ItemDataComponent<T> type) {
         return (T)this.components.get(type);
      }

      @Override
      public Set<ItemDataComponent<?>> keySet() {
         return this.components.keySet();
      }
   }
}
