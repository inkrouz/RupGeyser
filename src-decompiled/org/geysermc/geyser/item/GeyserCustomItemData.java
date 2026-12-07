package org.geysermc.geyser.item;

import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.item.custom.CustomItemData;
import org.geysermc.geyser.api.item.custom.CustomItemOptions;
import org.geysermc.geyser.api.item.custom.CustomRenderOffsets;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.predicate.item.ItemConditionPredicate;
import org.geysermc.geyser.api.predicate.item.ItemRangeDispatchPredicate;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.item.custom.GeyserCustomItemDefinition;

@Deprecated
public class GeyserCustomItemData implements CustomItemData {
   private final String name;
   private final CustomItemOptions customItemOptions;
   private final String displayName;
   private final String icon;
   private final boolean allowOffhand;
   private final boolean displayHandheld;
   private final OptionalInt creativeCategory;
   private final String creativeGroup;
   private final int textureSize;
   private final CustomRenderOffsets renderOffsets;
   private final Set<String> tags;

   public GeyserCustomItemData(
      String name,
      CustomItemOptions customItemOptions,
      String displayName,
      String icon,
      boolean allowOffhand,
      boolean displayHandheld,
      OptionalInt creativeCategory,
      String creativeGroup,
      int textureSize,
      CustomRenderOffsets renderOffsets,
      Set<String> tags
   ) {
      this.name = name;
      this.customItemOptions = customItemOptions;
      this.displayName = displayName;
      this.icon = icon;
      this.allowOffhand = allowOffhand;
      this.displayHandheld = displayHandheld;
      this.creativeCategory = creativeCategory;
      this.creativeGroup = creativeGroup;
      this.textureSize = textureSize;
      this.renderOffsets = renderOffsets;
      this.tags = tags;
   }

   @NonNull
   @Override
   public String name() {
      return this.name;
   }

   @Override
   public CustomItemOptions customItemOptions() {
      return this.customItemOptions;
   }

   @NonNull
   @Override
   public String displayName() {
      return this.displayName;
   }

   @NonNull
   @Override
   public String icon() {
      return this.icon;
   }

   @Override
   public boolean allowOffhand() {
      return this.allowOffhand;
   }

   @Override
   public boolean displayHandheld() {
      return this.displayHandheld;
   }

   @NonNull
   @Override
   public OptionalInt creativeCategory() {
      return this.creativeCategory;
   }

   @Nullable
   @Override
   public String creativeGroup() {
      return this.creativeGroup;
   }

   @Override
   public int textureSize() {
      return this.textureSize;
   }

   @Override
   public CustomRenderOffsets renderOffsets() {
      return this.renderOffsets;
   }

   @NonNull
   @Override
   public Set<String> tags() {
      return this.tags;
   }

   public CustomItemDefinition.Builder toDefinition(Identifier javaItem) {
      GeyserCustomItemDefinition.Builder definition = (GeyserCustomItemDefinition.Builder)CustomItemDefinition.builder(
            Identifier.of("geyser_custom", this.name().toLowerCase(Locale.ROOT)), javaItem
         )
         .displayName(this.displayName())
         .bedrockOptions(
            CustomItemBedrockOptions.builder()
               .icon(this.icon())
               .allowOffhand(this.allowOffhand())
               .displayHandheld(this.displayHandheld())
               .creativeCategory(this.creativeCategory().isEmpty() ? CreativeCategory.NONE : CreativeCategory.values()[this.creativeCategory().getAsInt()])
               .creativeGroup(this.creativeGroup())
               .tags(this.tags().stream().map(Identifier::of).collect(Collectors.toSet()))
         );
      CustomItemOptions options = this.customItemOptions();
      if (options.customModelData().isPresent()) {
         definition.predicate(ItemRangeDispatchPredicate.legacyCustomModelData(options.customModelData().getAsInt()));
      }

      if (options.damagePredicate().isPresent()) {
         definition.predicate(ItemRangeDispatchPredicate.normalizedDamage((double)options.damagePredicate().getAsInt()));
      }

      if (options.unbreakable() != TriState.NOT_SET) {
         if (options.unbreakable() == TriState.TRUE) {
            definition.predicate(ItemConditionPredicate.UNBREAKABLE);
         } else {
            definition.predicate(ItemConditionPredicate.UNBREAKABLE.negate());
         }
      }

      if (this.renderOffsets() != null) {
         definition.renderOffsets(this.renderOffsets());
      }

      if (this.textureSize() != 16) {
         definition.textureSize(this.textureSize());
      }

      definition.isOldConvertedItem();
      return definition;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserCustomItemData other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.allowOffhand != other.allowOffhand) {
         return false;
      } else if (this.displayHandheld != other.displayHandheld) {
         return false;
      } else if (this.textureSize != other.textureSize) {
         return false;
      } else {
         Object this$name = this.name;
         Object other$name = other.name;
         if (this$name == null ? other$name == null : this$name.equals(other$name)) {
            Object this$customItemOptions = this.customItemOptions;
            Object other$customItemOptions = other.customItemOptions;
            if (this$customItemOptions == null ? other$customItemOptions == null : this$customItemOptions.equals(other$customItemOptions)) {
               Object this$displayName = this.displayName;
               Object other$displayName = other.displayName;
               if (this$displayName == null ? other$displayName == null : this$displayName.equals(other$displayName)) {
                  Object this$icon = this.icon;
                  Object other$icon = other.icon;
                  if (this$icon == null ? other$icon == null : this$icon.equals(other$icon)) {
                     Object this$creativeCategory = this.creativeCategory;
                     Object other$creativeCategory = other.creativeCategory;
                     if (this$creativeCategory == null ? other$creativeCategory == null : this$creativeCategory.equals(other$creativeCategory)) {
                        Object this$creativeGroup = this.creativeGroup;
                        Object other$creativeGroup = other.creativeGroup;
                        if (this$creativeGroup == null ? other$creativeGroup == null : this$creativeGroup.equals(other$creativeGroup)) {
                           Object this$renderOffsets = this.renderOffsets;
                           Object other$renderOffsets = other.renderOffsets;
                           if (this$renderOffsets == null ? other$renderOffsets == null : this$renderOffsets.equals(other$renderOffsets)) {
                              Object this$tags = this.tags;
                              Object other$tags = other.tags;
                              return this$tags == null ? other$tags == null : this$tags.equals(other$tags);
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
      return other instanceof GeyserCustomItemData;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + (this.allowOffhand ? 79 : 97);
      result = result * 59 + (this.displayHandheld ? 79 : 97);
      result = result * 59 + this.textureSize;
      Object $name = this.name;
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      Object $customItemOptions = this.customItemOptions;
      result = result * 59 + ($customItemOptions == null ? 43 : $customItemOptions.hashCode());
      Object $displayName = this.displayName;
      result = result * 59 + ($displayName == null ? 43 : $displayName.hashCode());
      Object $icon = this.icon;
      result = result * 59 + ($icon == null ? 43 : $icon.hashCode());
      Object $creativeCategory = this.creativeCategory;
      result = result * 59 + ($creativeCategory == null ? 43 : $creativeCategory.hashCode());
      Object $creativeGroup = this.creativeGroup;
      result = result * 59 + ($creativeGroup == null ? 43 : $creativeGroup.hashCode());
      Object $renderOffsets = this.renderOffsets;
      result = result * 59 + ($renderOffsets == null ? 43 : $renderOffsets.hashCode());
      Object $tags = this.tags;
      return result * 59 + ($tags == null ? 43 : $tags.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserCustomItemData(name="
         + this.name
         + ", customItemOptions="
         + this.customItemOptions
         + ", displayName="
         + this.displayName
         + ", icon="
         + this.icon
         + ", allowOffhand="
         + this.allowOffhand
         + ", displayHandheld="
         + this.displayHandheld
         + ", creativeCategory="
         + this.creativeCategory
         + ", creativeGroup="
         + this.creativeGroup
         + ", textureSize="
         + this.textureSize
         + ", renderOffsets="
         + this.renderOffsets
         + ", tags="
         + this.tags
         + ")";
   }

   public static class Builder implements CustomItemData.Builder {
      protected String name = null;
      protected CustomItemOptions customItemOptions = null;
      protected String displayName = null;
      protected String icon = null;
      protected boolean allowOffhand = true;
      protected boolean displayHandheld = false;
      protected OptionalInt creativeCategory = OptionalInt.empty();
      protected String creativeGroup = null;
      protected int textureSize = 16;
      protected CustomRenderOffsets renderOffsets = null;
      protected Set<String> tags = new HashSet<>();

      public GeyserCustomItemData.Builder name(@NonNull String name) {
         this.name = name;
         return this;
      }

      public GeyserCustomItemData.Builder customItemOptions(@NonNull CustomItemOptions customItemOptions) {
         this.customItemOptions = customItemOptions;
         return this;
      }

      public GeyserCustomItemData.Builder displayName(@NonNull String displayName) {
         this.displayName = displayName;
         return this;
      }

      public GeyserCustomItemData.Builder icon(@NonNull String icon) {
         this.icon = icon;
         return this;
      }

      public GeyserCustomItemData.Builder allowOffhand(boolean allowOffhand) {
         this.allowOffhand = allowOffhand;
         return this;
      }

      public GeyserCustomItemData.Builder displayHandheld(boolean displayHandheld) {
         this.displayHandheld = displayHandheld;
         return this;
      }

      public GeyserCustomItemData.Builder creativeCategory(int creativeCategory) {
         this.creativeCategory = OptionalInt.of(creativeCategory);
         return this;
      }

      public GeyserCustomItemData.Builder creativeGroup(@Nullable String creativeGroup) {
         this.creativeGroup = creativeGroup;
         return this;
      }

      public GeyserCustomItemData.Builder textureSize(int textureSize) {
         this.textureSize = textureSize;
         return this;
      }

      public GeyserCustomItemData.Builder renderOffsets(CustomRenderOffsets renderOffsets) {
         this.renderOffsets = renderOffsets;
         return this;
      }

      public GeyserCustomItemData.Builder tags(@Nullable Set<String> tags) {
         this.tags = Objects.requireNonNullElseGet(tags, Set::of);
         return this;
      }

      @Override
      public CustomItemData build() {
         if (this.name != null && this.customItemOptions != null) {
            if (this.displayName == null) {
               this.displayName = this.name;
            }

            if (this.icon == null) {
               this.icon = this.name;
            }

            if (this.textureSize != 16) {
               GeyserImpl.getInstance()
                  .getLogger()
                  .warning(
                     "The custom item %s is using a non-standard texture size! ".formatted(this.name)
                        + "This feature is deprecated and will be removed in a future version! Please migrate to attachables for texture resizing."
                  );
            }

            if (this.renderOffsets != null) {
               GeyserImpl.getInstance()
                  .getLogger()
                  .warning(
                     "The custom item %s is using render offsets! ".formatted(this.name)
                        + "These are deprecated and will be removed in a future version! Please migrate to attachables."
                  );
            }

            return new GeyserCustomItemData(
               this.name,
               this.customItemOptions,
               this.displayName,
               this.icon,
               this.allowOffhand,
               this.displayHandheld,
               this.creativeCategory,
               this.creativeGroup,
               this.textureSize,
               this.renderOffsets,
               this.tags
            );
         } else {
            throw new IllegalArgumentException("Name and custom item options must be set");
         }
      }
   }
}
