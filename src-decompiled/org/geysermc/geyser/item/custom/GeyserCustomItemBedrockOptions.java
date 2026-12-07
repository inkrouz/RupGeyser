package org.geysermc.geyser.item.custom;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.registry.populator.custom.CustomItemContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.ModifierOperation;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.EquipmentSlotGroup;
import org.jetbrains.annotations.NotNull;

public record GeyserCustomItemBedrockOptions(
   @Nullable String icon,
   boolean allowOffhand,
   boolean displayHandheld,
   int protectionValue,
   @NonNull CreativeCategory creativeCategory,
   @Nullable String creativeGroup,
   @NonNull Set<Identifier> tags
) implements CustomItemBedrockOptions {
   @Override
   public int protectionValue() {
      return this.protectionValue == -1 ? 0 : this.protectionValue;
   }

   public int protectionValue(CustomItemContext context) {
      if (this.protectionValue == -1 && context.vanillaMapping().isPresent()) {
         ItemAttributeModifiers attributeModifiers = context.components().get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
         Equippable equippable = context.components().get(DataComponentTypes.EQUIPPABLE);
         if (attributeModifiers != null && equippable != null) {
            EquipmentSlotGroup slotGroup = switch (equippable.slot()) {
               case MAIN_HAND -> EquipmentSlotGroup.MAIN_HAND;
               case OFF_HAND -> EquipmentSlotGroup.OFF_HAND;
               case BOOTS -> EquipmentSlotGroup.FEET;
               case LEGGINGS -> EquipmentSlotGroup.LEGS;
               case CHESTPLATE -> EquipmentSlotGroup.CHEST;
               case HELMET -> EquipmentSlotGroup.HEAD;
               case BODY -> EquipmentSlotGroup.BODY;
               case SADDLE -> EquipmentSlotGroup.SADDLE;
            };
            return (int)attributeModifiers.getModifiers()
               .stream()
               .filter(
                  entry -> entry.getAttribute() == Builtin.ARMOR.getId()
                        && (
                           entry.getSlot() == EquipmentSlotGroup.ANY
                              || entry.getSlot() == slotGroup
                              || (slotGroup == EquipmentSlotGroup.MAIN_HAND || slotGroup == EquipmentSlotGroup.OFF_HAND)
                                 && entry.getSlot() == EquipmentSlotGroup.HAND
                        )
                        && entry.getModifier().getOperation() == ModifierOperation.ADD
               )
               .mapToDouble(entry -> entry.getModifier().getAmount())
               .sum();
         }
      }

      return this.protectionValue();
   }

   public static class Builder implements CustomItemBedrockOptions.Builder {
      private String icon = null;
      private boolean allowOffhand = true;
      private boolean displayHandheld = false;
      private int protectionValue = -1;
      private CreativeCategory creativeCategory = CreativeCategory.NONE;
      private String creativeGroup = null;
      private Set<Identifier> tags = new HashSet<>();

      public GeyserCustomItemBedrockOptions.Builder icon(@Nullable String icon) {
         this.icon = icon;
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder allowOffhand(boolean allowOffhand) {
         this.allowOffhand = allowOffhand;
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder displayHandheld(boolean displayHandheld) {
         this.displayHandheld = displayHandheld;
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder protectionValue(int protectionValue) {
         this.protectionValue = protectionValue;
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder creativeCategory(@NotNull CreativeCategory creativeCategory) {
         Objects.requireNonNull(creativeCategory, "creativeCategory cannot be null");
         this.creativeCategory = creativeCategory;
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder creativeGroup(@Nullable String creativeGroup) {
         this.creativeGroup = creativeGroup;
         return this;
      }

      @Override
      public CustomItemBedrockOptions.Builder tag(@NotNull Identifier tag) {
         Objects.requireNonNull(tag, "tag cannot be null");
         this.tags.add(tag);
         return this;
      }

      public GeyserCustomItemBedrockOptions.Builder tags(@Nullable Set<Identifier> tags) {
         this.tags = Objects.requireNonNullElseGet(tags, HashSet::new);
         return this;
      }

      @Override
      public CustomItemBedrockOptions build() {
         return new GeyserCustomItemBedrockOptions(
            this.icon, this.allowOffhand, this.displayHandheld, this.protectionValue, this.creativeCategory, this.creativeGroup, Set.copyOf(this.tags)
         );
      }
   }
}
