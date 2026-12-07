package org.geysermc.geyser.item;

import java.util.Set;
import java.util.stream.Collectors;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.CustomItemOptions;
import org.geysermc.geyser.api.item.custom.CustomRenderOffsets;
import org.geysermc.geyser.api.item.custom.NonVanillaCustomItemData;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserBlockPlacer;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserChargeable;
import org.geysermc.geyser.api.item.custom.v2.component.geyser.GeyserItemDataComponents;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaConsumable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaEquippable;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaFoodProperties;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;

@Deprecated
public final class GeyserNonVanillaCustomItemData extends GeyserCustomItemData implements NonVanillaCustomItemData {
   private final String identifier;
   private final int javaId;
   private final int stackSize;
   private final int maxDamage;
   private final int attackDamage;
   private final String toolType;
   private final String toolTier;
   private final String armorType;
   private final int protectionValue;
   private final String translationString;
   private final Set<String> repairMaterials;
   private final boolean isHat;
   private final boolean isFoil;
   private final boolean isTool;
   private final boolean isEdible;
   private final boolean canAlwaysEat;
   private final boolean isChargeable;
   private final String block;

   public GeyserNonVanillaCustomItemData(GeyserNonVanillaCustomItemData.Builder builder) {
      super(
         builder.name,
         builder.customItemOptions,
         builder.displayName,
         builder.icon,
         builder.allowOffhand,
         builder.displayHandheld,
         builder.creativeCategory,
         builder.creativeGroup,
         builder.textureSize,
         builder.renderOffsets,
         builder.tags
      );
      this.identifier = builder.identifier;
      this.javaId = builder.javaId;
      this.stackSize = builder.stackSize;
      this.maxDamage = builder.maxDamage;
      this.attackDamage = builder.attackDamage;
      this.toolType = builder.toolType;
      this.toolTier = builder.toolTier;
      this.armorType = builder.armorType;
      this.protectionValue = builder.protectionValue;
      this.translationString = builder.translationString;
      this.repairMaterials = builder.repairMaterials;
      this.isHat = builder.hat;
      this.isFoil = builder.foil;
      this.isTool = builder.tool;
      this.isEdible = builder.edible;
      this.canAlwaysEat = builder.canAlwaysEat;
      this.isChargeable = builder.chargeable;
      this.block = builder.block;
   }

   @NonNull
   @Override
   public String identifier() {
      return this.identifier;
   }

   @Override
   public int javaId() {
      return this.javaId;
   }

   @Override
   public int stackSize() {
      return this.stackSize;
   }

   @Override
   public int maxDamage() {
      return this.maxDamage;
   }

   @Override
   public int attackDamage() {
      return this.attackDamage;
   }

   @Override
   public String toolType() {
      return this.toolType;
   }

   @Override
   public String toolTier() {
      return this.toolTier;
   }

   @Nullable
   @Override
   public String armorType() {
      return this.armorType;
   }

   @Override
   public int protectionValue() {
      return this.protectionValue;
   }

   @Override
   public String translationString() {
      return this.translationString;
   }

   @Override
   public Set<String> repairMaterials() {
      return this.repairMaterials;
   }

   @Override
   public boolean isHat() {
      return this.isHat;
   }

   @Override
   public boolean isFoil() {
      return this.isFoil;
   }

   @Override
   public boolean isEdible() {
      return this.isEdible;
   }

   @Override
   public boolean canAlwaysEat() {
      return this.canAlwaysEat;
   }

   @Override
   public boolean isChargeable() {
      return this.isChargeable;
   }

   @Override
   public String block() {
      return this.block;
   }

   public NonVanillaCustomItemDefinition.Builder toDefinition() {
      NonVanillaCustomItemDefinition.Builder definition = NonVanillaCustomItemDefinition.builder(Identifier.of(this.identifier()), this.javaId())
         .displayName(this.displayName())
         .bedrockOptions(
            CustomItemBedrockOptions.builder()
               .icon(this.icon())
               .allowOffhand(this.allowOffhand())
               .displayHandheld(this.displayHandheld())
               .creativeCategory(this.creativeCategory().isEmpty() ? CreativeCategory.NONE : CreativeCategory.values()[this.creativeCategory().getAsInt()])
               .creativeGroup(this.creativeGroup())
               .tags(this.tags().stream().map(Identifier::of).collect(Collectors.toSet()))
               .protectionValue(this.protectionValue())
         )
         .component(JavaItemDataComponents.MAX_STACK_SIZE, this.stackSize())
         .component(JavaItemDataComponents.MAX_DAMAGE, this.maxDamage())
         .component(GeyserItemDataComponents.ATTACK_DAMAGE, this.attackDamage())
         .translationString(this.translationString());
      if (this.isHat()) {
         definition.component(JavaItemDataComponents.EQUIPPABLE, JavaEquippable.builder().slot(JavaEquippable.EquipmentSlot.HEAD).build());
      } else if (this.armorType() != null) {
         String var2 = this.armorType();
         switch (var2) {
            case "helmet":
               definition.component(JavaItemDataComponents.EQUIPPABLE, JavaEquippable.builder().slot(JavaEquippable.EquipmentSlot.HEAD));
               break;
            case "chestplate":
               definition.component(JavaItemDataComponents.EQUIPPABLE, JavaEquippable.builder().slot(JavaEquippable.EquipmentSlot.CHEST));
               break;
            case "leggings":
               definition.component(JavaItemDataComponents.EQUIPPABLE, JavaEquippable.builder().slot(JavaEquippable.EquipmentSlot.LEGS));
               break;
            case "boots":
               definition.component(JavaItemDataComponents.EQUIPPABLE, JavaEquippable.of(JavaEquippable.EquipmentSlot.FEET));
         }
      }

      if (this.isEdible()) {
         definition.component(JavaItemDataComponents.CONSUMABLE, JavaConsumable.builder().consumeSeconds(1.6F).animation(JavaConsumable.Animation.EAT));
         if (this.canAlwaysEat()) {
            definition.component(JavaItemDataComponents.FOOD, JavaFoodProperties.builder().canAlwaysEat(true));
         }
      }

      if (this.isChargeable() && this.toolType() != null) {
         if (this.toolType().equals("bow")) {
            definition.component(
               GeyserItemDataComponents.CHARGEABLE, GeyserChargeable.builder().maxDrawDuration(1.0F).chargeOnDraw(true).ammunition(Identifier.of("arrow"))
            );
         } else {
            definition.component(GeyserItemDataComponents.CHARGEABLE, GeyserChargeable.builder().ammunition(Identifier.of("arrow")));
         }
      }

      if (this.block() != null) {
         definition.component(GeyserItemDataComponents.BLOCK_PLACER, GeyserBlockPlacer.builder().block(Identifier.of(this.block())));
      }

      return definition;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserNonVanillaCustomItemData other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (!super.equals(o)) {
         return false;
      } else if (this.javaId != other.javaId) {
         return false;
      } else if (this.stackSize != other.stackSize) {
         return false;
      } else if (this.maxDamage != other.maxDamage) {
         return false;
      } else if (this.attackDamage != other.attackDamage) {
         return false;
      } else if (this.protectionValue != other.protectionValue) {
         return false;
      } else if (this.isHat() != other.isHat()) {
         return false;
      } else if (this.isFoil() != other.isFoil()) {
         return false;
      } else if (this.isTool != other.isTool) {
         return false;
      } else if (this.isEdible() != other.isEdible()) {
         return false;
      } else if (this.canAlwaysEat != other.canAlwaysEat) {
         return false;
      } else if (this.isChargeable() != other.isChargeable()) {
         return false;
      } else {
         Object this$identifier = this.identifier;
         Object other$identifier = other.identifier;
         if (this$identifier == null ? other$identifier == null : this$identifier.equals(other$identifier)) {
            Object this$toolType = this.toolType;
            Object other$toolType = other.toolType;
            if (this$toolType == null ? other$toolType == null : this$toolType.equals(other$toolType)) {
               Object this$toolTier = this.toolTier;
               Object other$toolTier = other.toolTier;
               if (this$toolTier == null ? other$toolTier == null : this$toolTier.equals(other$toolTier)) {
                  Object this$armorType = this.armorType;
                  Object other$armorType = other.armorType;
                  if (this$armorType == null ? other$armorType == null : this$armorType.equals(other$armorType)) {
                     Object this$translationString = this.translationString;
                     Object other$translationString = other.translationString;
                     if (this$translationString == null ? other$translationString == null : this$translationString.equals(other$translationString)) {
                        Object this$repairMaterials = this.repairMaterials;
                        Object other$repairMaterials = other.repairMaterials;
                        if (this$repairMaterials == null ? other$repairMaterials == null : this$repairMaterials.equals(other$repairMaterials)) {
                           Object this$block = this.block;
                           Object other$block = other.block;
                           return this$block == null ? other$block == null : this$block.equals(other$block);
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
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserNonVanillaCustomItemData;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      result = result * 59 + this.javaId;
      result = result * 59 + this.stackSize;
      result = result * 59 + this.maxDamage;
      result = result * 59 + this.attackDamage;
      result = result * 59 + this.protectionValue;
      result = result * 59 + (this.isHat() ? 79 : 97);
      result = result * 59 + (this.isFoil() ? 79 : 97);
      result = result * 59 + (this.isTool ? 79 : 97);
      result = result * 59 + (this.isEdible() ? 79 : 97);
      result = result * 59 + (this.canAlwaysEat ? 79 : 97);
      result = result * 59 + (this.isChargeable() ? 79 : 97);
      Object $identifier = this.identifier;
      result = result * 59 + ($identifier == null ? 43 : $identifier.hashCode());
      Object $toolType = this.toolType;
      result = result * 59 + ($toolType == null ? 43 : $toolType.hashCode());
      Object $toolTier = this.toolTier;
      result = result * 59 + ($toolTier == null ? 43 : $toolTier.hashCode());
      Object $armorType = this.armorType;
      result = result * 59 + ($armorType == null ? 43 : $armorType.hashCode());
      Object $translationString = this.translationString;
      result = result * 59 + ($translationString == null ? 43 : $translationString.hashCode());
      Object $repairMaterials = this.repairMaterials;
      result = result * 59 + ($repairMaterials == null ? 43 : $repairMaterials.hashCode());
      Object $block = this.block;
      return result * 59 + ($block == null ? 43 : $block.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserNonVanillaCustomItemData(identifier="
         + this.identifier
         + ", javaId="
         + this.javaId
         + ", stackSize="
         + this.stackSize
         + ", maxDamage="
         + this.maxDamage
         + ", attackDamage="
         + this.attackDamage
         + ", toolType="
         + this.toolType
         + ", toolTier="
         + this.toolTier
         + ", armorType="
         + this.armorType
         + ", protectionValue="
         + this.protectionValue
         + ", translationString="
         + this.translationString
         + ", repairMaterials="
         + this.repairMaterials
         + ", isHat="
         + this.isHat()
         + ", isFoil="
         + this.isFoil()
         + ", isTool="
         + this.isTool
         + ", isEdible="
         + this.isEdible()
         + ", canAlwaysEat="
         + this.canAlwaysEat
         + ", isChargeable="
         + this.isChargeable()
         + ", block="
         + this.block
         + ")";
   }

   public static class Builder extends GeyserCustomItemData.Builder implements NonVanillaCustomItemData.Builder {
      private String identifier = null;
      private int javaId = -1;
      private int stackSize = 64;
      private int maxDamage = 0;
      private int attackDamage = 0;
      private String toolType = null;
      private String toolTier = null;
      private String armorType = null;
      private int protectionValue = 0;
      private String translationString;
      private Set<String> repairMaterials;
      private boolean hat = false;
      private boolean foil = false;
      private boolean tool = false;
      private boolean edible = false;
      private boolean canAlwaysEat = false;
      private boolean chargeable = false;
      private String block = null;

      public GeyserNonVanillaCustomItemData.Builder name(@NonNull String name) {
         return (GeyserNonVanillaCustomItemData.Builder)super.name(name);
      }

      public GeyserNonVanillaCustomItemData.Builder customItemOptions(@NonNull CustomItemOptions customItemOptions) {
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder allowOffhand(boolean allowOffhand) {
         return (GeyserNonVanillaCustomItemData.Builder)super.allowOffhand(allowOffhand);
      }

      public GeyserNonVanillaCustomItemData.Builder displayHandheld(boolean displayHandheld) {
         return (GeyserNonVanillaCustomItemData.Builder)super.displayHandheld(displayHandheld);
      }

      public GeyserNonVanillaCustomItemData.Builder displayName(@NonNull String displayName) {
         return (GeyserNonVanillaCustomItemData.Builder)super.displayName(displayName);
      }

      public GeyserNonVanillaCustomItemData.Builder icon(@NonNull String icon) {
         return (GeyserNonVanillaCustomItemData.Builder)super.icon(icon);
      }

      public GeyserNonVanillaCustomItemData.Builder textureSize(int textureSize) {
         return (GeyserNonVanillaCustomItemData.Builder)super.textureSize(textureSize);
      }

      public GeyserNonVanillaCustomItemData.Builder renderOffsets(CustomRenderOffsets renderOffsets) {
         return (GeyserNonVanillaCustomItemData.Builder)super.renderOffsets(renderOffsets);
      }

      public GeyserNonVanillaCustomItemData.Builder tags(@Nullable Set<String> tags) {
         return (GeyserNonVanillaCustomItemData.Builder)super.tags(tags);
      }

      public GeyserNonVanillaCustomItemData.Builder identifier(@NonNull String identifier) {
         this.identifier = identifier;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder javaId(int javaId) {
         this.javaId = javaId;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder stackSize(int stackSize) {
         this.stackSize = stackSize;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder maxDamage(int maxDamage) {
         this.maxDamage = maxDamage;
         return this;
      }

      @Override
      public NonVanillaCustomItemData.Builder attackDamage(int attackDamage) {
         this.attackDamage = attackDamage;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder toolType(@Nullable String toolType) {
         this.toolType = toolType;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder toolTier(@Nullable String toolTier) {
         this.toolTier = toolTier;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder armorType(@Nullable String armorType) {
         this.armorType = armorType;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder protectionValue(int protectionValue) {
         this.protectionValue = protectionValue;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder translationString(@Nullable String translationString) {
         this.translationString = translationString;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder repairMaterials(@Nullable Set<String> repairMaterials) {
         this.repairMaterials = repairMaterials;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder creativeCategory(int creativeCategory) {
         return (GeyserNonVanillaCustomItemData.Builder)super.creativeCategory(creativeCategory);
      }

      public GeyserNonVanillaCustomItemData.Builder creativeGroup(@Nullable String creativeGroup) {
         return (GeyserNonVanillaCustomItemData.Builder)super.creativeGroup(creativeGroup);
      }

      public GeyserNonVanillaCustomItemData.Builder hat(boolean isHat) {
         this.hat = isHat;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder foil(boolean isFoil) {
         this.foil = isFoil;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder edible(boolean isEdible) {
         this.edible = isEdible;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder canAlwaysEat(boolean canAlwaysEat) {
         this.canAlwaysEat = canAlwaysEat;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder chargeable(boolean isChargeable) {
         this.chargeable = isChargeable;
         return this;
      }

      public GeyserNonVanillaCustomItemData.Builder block(String block) {
         this.block = block;
         return this;
      }

      @Override
      public NonVanillaCustomItemData build() {
         if (this.identifier != null && this.javaId != -1) {
            super.customItemOptions(CustomItemOptions.builder().build());
            super.build();
            return new GeyserNonVanillaCustomItemData(this);
         } else {
            throw new IllegalArgumentException("Identifier and javaId must be set");
         }
      }
   }
}
