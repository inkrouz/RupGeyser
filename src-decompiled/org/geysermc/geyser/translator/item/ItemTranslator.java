package org.geysermc.geyser.translator.item;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData.Builder;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.item.components.Rarity;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.item.type.PotionItem;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslatableComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.CustomSkull;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.skin.SkinManager;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.ModifierOperation;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.MobEffectDetails;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.MobEffectInstance;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PotionContents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.WrittenBookContent;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.AdventureModePredicate.BlockPredicate;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.AttributeModifier;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.Display;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.DisplayType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.Entry;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemAttributeModifiers.EquipmentSlotGroup;

public final class ItemTranslator {
   private static final EnumMap<EquipmentSlotGroup, String> SLOT_NAMES = new EnumMap<>(EquipmentSlotGroup.class);
   private static final EquipmentSlotGroup[] ARMOR_SLOT_NAMES = new EquipmentSlotGroup[]{
      EquipmentSlotGroup.HEAD, EquipmentSlotGroup.CHEST, EquipmentSlotGroup.LEGS, EquipmentSlotGroup.FEET
   };
   private static final DecimalFormat ATTRIBUTE_FORMAT = new DecimalFormat("0.#####");
   private static final Key BASE_ATTACK_DAMAGE_ID = MinecraftKey.key("base_attack_damage");
   private static final Key BASE_ATTACK_SPEED_ID = MinecraftKey.key("base_attack_speed");
   private static final List<Item> GLINT_PRESENT = List.of(
      Items.ENCHANTED_GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE, Items.WRITTEN_BOOK, Items.NETHER_STAR, Items.ENCHANTED_BOOK, Items.END_CRYSTAL
   );
   private static final List<Effect> negativeEffectList = List.of(
      Effect.SLOWNESS,
      Effect.MINING_FATIGUE,
      Effect.INSTANT_DAMAGE,
      Effect.NAUSEA,
      Effect.BLINDNESS,
      Effect.HUNGER,
      Effect.WEAKNESS,
      Effect.POISON,
      Effect.WITHER,
      Effect.LEVITATION,
      Effect.UNLUCK,
      Effect.DARKNESS,
      Effect.WIND_CHARGED,
      Effect.WEAVING,
      Effect.OOZING,
      Effect.INFESTED
   );

   private ItemTranslator() {
   }

   public static ItemStack translateToJava(GeyserSession session, ItemData data) {
      if (data == null) {
         return new ItemStack(Items.AIR_ID);
      } else {
         ItemMapping bedrockItem = session.getItemMappings().getMapping(data);
         Item javaItem = bedrockItem.getJavaItem();
         GeyserItemStack itemStack = javaItem.translateToJava(session, data, bedrockItem, session.getItemMappings());
         NbtMap nbt = data.getTag();
         if (nbt != null && !nbt.isEmpty()) {
            DataComponents components = itemStack.getOrCreateComponents();
            javaItem.translateNbtToJava(session, nbt, components, bedrockItem);
            if (!components.getDataComponents().isEmpty()) {
               itemStack.setComponents(components);
            }
         }

         return itemStack.getItemStack();
      }
   }

   @NonNull
   public static Builder translateToBedrock(GeyserSession session, int javaId, int count, DataComponents components) {
      ItemMapping bedrockItem = session.getItemMappings().getMapping(javaId);
      if (bedrockItem == ItemMapping.AIR) {
         session.getGeyser().getLogger().debug("ItemMapping returned air: " + javaId);
         return ItemData.builder();
      } else {
         return translateToBedrock(session, Registries.JAVA_ITEMS.get().get(javaId), bedrockItem, count, components);
      }
   }

   @NonNull
   public static ItemData translateToBedrock(GeyserSession session, ItemStack stack) {
      if (InventoryUtils.isEmpty(stack)) {
         return ItemData.AIR;
      } else {
         ItemMapping bedrockItem = session.getItemMappings().getMapping(stack);
         if (bedrockItem == ItemMapping.AIR) {
            session.getGeyser().getLogger().debug("ItemMapping returned air: " + stack);
            return ItemData.AIR;
         } else {
            return translateToBedrock(session, Registries.JAVA_ITEMS.get().get(stack.getId()), bedrockItem, stack.getAmount(), stack.getDataComponentsPatch())
               .build();
         }
      }
   }

   @NonNull
   public static ItemData translateToBedrock(GeyserSession session, @NonNull GeyserItemStack stack) {
      if (stack.isEmpty()) {
         return ItemData.AIR;
      } else {
         ItemMapping bedrockItem = session.getItemMappings().getMapping(stack.getJavaId());
         if (bedrockItem == ItemMapping.AIR) {
            session.getGeyser().getLogger().debug("ItemMapping returned air: " + stack);
            return ItemData.AIR;
         } else {
            return translateToBedrock(session, stack.asItem(), bedrockItem, stack.getAmount(), stack.getComponents()).build();
         }
      }
   }

   @NonNull
   public static Builder translateToBedrock(GeyserSession session, Item javaItem, ItemMapping bedrockItem, int count, @Nullable DataComponents customComponents) {
      BedrockItemBuilder nbtBuilder = new BedrockItemBuilder();
      DataComponents components = javaItem.gatherComponents(session.getComponentCache(), customComponents);
      TooltipOptions tooltip = TooltipOptions.fromComponents(components);
      javaItem.translateComponentsToBedrock(session, components, tooltip, nbtBuilder);
      Rarity rarity = Rarity.fromId(components.getOrDefault(DataComponentTypes.RARITY, 0));
      String customName = getCustomName(session, customComponents, bedrockItem, rarity.getColor(), false, false);
      if (customName != null) {
         PotionContents potionContents = components.get(DataComponentTypes.POTION_CONTENTS);
         if (potionContents != null && tooltip.showInTooltip(DataComponentTypes.POTION_CONTENTS)) {
            customName = customName + getPotionEffectInfo(potionContents, session.locale());
         }

         nbtBuilder.setCustomName(customName);
      }

      if (customComponents != null) {
         ItemAttributeModifiers attributeModifiers = customComponents.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
         if (attributeModifiers != null && tooltip.showInTooltip(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
            addAttributeLore(session, attributeModifiers, nbtBuilder, session.locale());
         }
      }

      if (components.contains(DataComponentTypes.UNBREAKABLE) && tooltip.showInTooltip(DataComponentTypes.UNBREAKABLE)) {
         nbtBuilder.getOrCreateLore()
            .add(
               MessageTranslator.convertMessage(
                  Component.text().resetStyle().color(NamedTextColor.BLUE).append(Component.translatable("item.unbreakable")).build(), session.locale()
               )
            );
      }

      if (session.isAdvancedTooltips() && !TooltipOptions.hideTooltip(components)) {
         addAdvancedTooltips(components, nbtBuilder, javaItem, session.locale());
      }

      if (components.getOrDefault(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, false) && !GLINT_PRESENT.contains(javaItem)) {
         NbtMapBuilder nbtMapBuilder = nbtBuilder.getOrCreateNbt();
         nbtMapBuilder.putIfAbsent("ench", NbtList.EMPTY);
      }

      Builder builder = javaItem.translateToBedrock(session, count, components, bedrockItem, session.getItemMappings());
      builder.tag(nbtBuilder.build());
      if (bedrockItem.isBlock()) {
         CustomBlockData customBlockData = BlockRegistries.CUSTOM_BLOCK_ITEM_OVERRIDES.getOrDefault(bedrockItem.getJavaItem().javaIdentifier(), null);
         if (customBlockData != null) {
            translateCustomBlock(customBlockData, session, builder);
         } else {
            builder.blockDefinition(bedrockItem.getBedrockBlockDefinition());
         }
      }

      if (bedrockItem.getJavaItem().equals(Items.PLAYER_HEAD)) {
         translatePlayerHead(session, components.get(DataComponentTypes.PROFILE), builder);
      }

      translateCustomItem(session, count, components, builder, bedrockItem);
      AdventureModePredicate canDestroy = components.get(DataComponentTypes.CAN_BREAK);
      AdventureModePredicate canPlaceOn = components.get(DataComponentTypes.CAN_PLACE_ON);
      String[] canBreak = getCanModify(session, canDestroy);
      String[] canPlace = getCanModify(session, canPlaceOn);
      if (canBreak != null) {
         builder.canBreak(canBreak);
      }

      if (canPlace != null) {
         builder.canPlace(canPlace);
      }

      return builder;
   }

   private static void addAttributeLore(GeyserSession session, ItemAttributeModifiers modifiers, BedrockItemBuilder builder, String language) {
      Map<EquipmentSlotGroup, List<String>> slotsToModifiers = new HashMap<>();

      for (Entry entry : modifiers.getModifiers()) {
         String loreEntry = attributeToLore(session, entry.getAttribute(), entry.getModifier(), entry.getDisplay(), language);
         if (loreEntry != null) {
            slotsToModifiers.computeIfAbsent(entry.getSlot(), s -> new ArrayList<>()).add(loreEntry);
         }
      }

      for (EquipmentSlotGroup slot : SLOT_NAMES.keySet()) {
         List<String> modifierStrings = slotsToModifiers.get(slot);
         if (modifierStrings != null && !modifierStrings.isEmpty()) {
            Component slotComponent = Component.text()
               .resetStyle()
               .color(NamedTextColor.GRAY)
               .append(new Component[]{Component.newline(), Component.translatable("item.modifiers." + SLOT_NAMES.get(slot))})
               .build();
            builder.getOrCreateLore().add(MessageTranslator.convertMessage(slotComponent, language));

            for (String modifier : modifierStrings) {
               builder.getOrCreateLore().add(modifier);
            }
         }
      }
   }

   @Nullable
   private static String attributeToLore(GeyserSession session, int attribute, AttributeModifier modifier, Display display, String language) {
      if (display.getType() == DisplayType.HIDDEN) {
         return null;
      } else if (display.getType() == DisplayType.OVERRIDE) {
         return MessageTranslator.convertMessage(
            Objects.requireNonNull(display.getComponent())
               .colorIfAbsent(NamedTextColor.WHITE)
               .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE),
            language
         );
      } else {
         double amount = modifier.getAmount();
         if (amount == 0.0) {
            return null;
         } else {
            String name = Builtin.from(attribute).getIdentifier().asMinimalString();
            ModifierOperation operation = modifier.getOperation();
            boolean baseModifier = false;

            String operationTotal = switch (operation) {
               case ADD -> {
                  if (name.equals("knockback_resistance")) {
                     amount *= 10.0;
                  }

                  if (modifier.getId().equals(BASE_ATTACK_DAMAGE_ID)) {
                     amount += (double)session.getPlayerEntity().attributeOrDefault(GeyserAttributeType.ATTACK_DAMAGE);
                     baseModifier = true;
                  } else if (modifier.getId().equals(BASE_ATTACK_SPEED_ID)) {
                     amount += session.getAttackSpeed();
                     baseModifier = true;
                  }

                  yield ATTRIBUTE_FORMAT.format(amount);
               }
               case ADD_MULTIPLIED_BASE, ADD_MULTIPLIED_TOTAL -> ATTRIBUTE_FORMAT.format(amount * 100.0) + "%";
            };
            if (amount > 0.0 && !baseModifier) {
               operationTotal = "+" + operationTotal;
            }

            Component attributeComponent = Component.text()
               .resetStyle()
               .color(baseModifier ? NamedTextColor.DARK_GREEN : (amount > 0.0 ? NamedTextColor.BLUE : NamedTextColor.RED))
               .append(new Component[]{Component.text(operationTotal + " "), Component.translatable("attribute.name." + name)})
               .build();
            return MessageTranslator.convertMessage(attributeComponent, language);
         }
      }
   }

   public static String getPotionEffectInfo(PotionContents contents, String language) {
      StringBuilder finalText = new StringBuilder();

      for (MobEffectInstance effectInstance : contents.getCustomEffects()) {
         Effect effect = effectInstance.getEffect();
         MobEffectDetails details = effectInstance.getDetails();
         int amplifier = details.getAmplifier();
         int durations = details.getDuration();
         TranslatableComponent appendTranslatable = Component.translatable("effect.minecraft." + effect.toString().toLowerCase(Locale.ROOT));
         if (amplifier != 0) {
            appendTranslatable = Component.translatable("potion.withAmplifier", appendTranslatable, Component.translatable("potion.potency." + amplifier));
         }

         if (durations > 20) {
            int seconds = durations / 20;
            int secondsFormat = seconds % 60;
            int minutes = seconds / 60;
            int minutesFormat = minutes % 60;
            int hours = minutes / 60;
            String text = (minutesFormat > 9 ? "" : "0") + minutesFormat + ":" + (secondsFormat > 9 ? "" : "0") + secondsFormat;
            if (minutes >= 60) {
               text = (hours > 9 ? "" : "0") + hours + ":" + text;
            }

            appendTranslatable = Component.translatable("potion.withDuration", appendTranslatable, Component.text(text));
         } else if (durations == -1) {
            appendTranslatable = Component.translatable("potion.withDuration", appendTranslatable, Component.translatable("effect.duration.infinite"));
         }

         Component component = Component.text()
            .resetStyle()
            .color(negativeEffectList.contains(effect) ? NamedTextColor.RED : NamedTextColor.BLUE)
            .append(appendTranslatable)
            .build();
         finalText.append('\n').append(MessageTranslator.convertMessage(component, language));
      }

      return finalText.toString();
   }

   public static String getPotionName(PotionContents contents, ItemMapping mapping, String language) {
      String customPotionName = contents.getCustomName();
      Potion potion = Potion.getByJavaId(contents.getPotionId());
      if (customPotionName != null) {
         return MessageTranslator.convertMessage(Component.translatable(mapping.getJavaItem().translationKey() + ".effect." + customPotionName), language);
      } else if (!contents.getCustomEffects().isEmpty()) {
         String potionName = potion == null ? "empty" : potion.toString().toLowerCase(Locale.ROOT);
         return MessageTranslator.convertMessage(Component.translatable(mapping.getJavaItem().translationKey() + ".effect." + potionName), language);
      } else {
         return null;
      }
   }

   private static void addAdvancedTooltips(@Nullable DataComponents components, BedrockItemBuilder builder, Item item, String language) {
      int maxDurability = item.defaultMaxDamage();
      if (maxDurability != 0 && components != null) {
         Integer durabilityComponent = components.get(DataComponentTypes.DAMAGE);
         if (durabilityComponent != null) {
            int durability = maxDurability - durabilityComponent;
            if (durability != maxDurability) {
               Component component = Component.text()
                  .resetStyle()
                  .color(NamedTextColor.WHITE)
                  .append(Component.translatable("item.durability", Component.text(durability), Component.text(maxDurability)))
                  .build();
               builder.getOrCreateLore().add(MessageTranslator.convertMessage(component, language));
            }
         }
      }

      builder.getOrCreateLore().add("§r§8" + item.javaIdentifier());
      if (components != null) {
         Component component = Component.text()
            .resetStyle()
            .color(NamedTextColor.DARK_GRAY)
            .append(Component.translatable("item.components", Component.text(components.getDataComponents().size())))
            .build();
         builder.getOrCreateLore().add(MessageTranslator.convertMessage(component, language));
      }
   }

   @Nullable
   private static String[] getCanModify(GeyserSession session, @Nullable AdventureModePredicate canModifyJava) {
      if (canModifyJava == null) {
         return null;
      } else {
         List<BlockPredicate> predicates = canModifyJava.getPredicates();
         if (predicates.isEmpty()) {
            return null;
         } else {
            List<String> canModifyBedrock = new ArrayList<>();

            for (int i = 0; i < predicates.size(); i++) {
               HolderSet holderSet = predicates.get(i).getBlocks();
               if (holderSet != null) {
                  IntList holders = holderSet.getHolders();
                  if (holders != null) {
                     for (int blockId : holders) {
                        Block block = BlockRegistries.JAVA_BLOCKS.get(blockId);
                        if (block != null) {
                           String identifier = session.getBlockMappings().getJavaToBedrockIdentifiers().get(block.javaId());
                           if (identifier == null) {
                              canModifyBedrock.add(block.javaIdentifier().value());
                           } else {
                              canModifyBedrock.add(identifier);
                           }
                        }
                     }
                  }
               }
            }

            return canModifyBedrock.toArray(new String[0]);
         }
      }
   }

   @NonNull
   public static ItemDefinition getBedrockItemDefinition(GeyserSession session, @NonNull GeyserItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return ItemDefinition.AIR;
      } else {
         ItemMapping mapping = itemStack.asItem().toBedrockDefinition(itemStack.getAllComponents(), session.getItemMappings());
         ItemDefinition itemDefinition = mapping.getBedrockDefinition();
         CustomBlockData customBlockData = BlockRegistries.CUSTOM_BLOCK_ITEM_OVERRIDES.getOrDefault(mapping.getJavaItem().javaIdentifier(), null);
         if (customBlockData != null) {
            itemDefinition = session.getItemMappings().getCustomBlockItemDefinitions().get(customBlockData);
         }

         if (mapping.getJavaItem().equals(Items.PLAYER_HEAD)) {
            CustomSkull customSkull = getCustomSkull(itemStack.getComponent(DataComponentTypes.PROFILE));
            if (customSkull != null) {
               itemDefinition = session.getItemMappings().getCustomBlockItemDefinitions().get(customSkull.getCustomBlockData());
            }
         }

         ItemDefinition definition = CustomItemTranslator.getCustomItem(session, itemStack.getAmount(), itemStack.getAllComponents(), mapping);
         return definition == null ? itemDefinition : definition;
      }
   }

   public static String getCustomName(
      GeyserSession session, DataComponents components, ItemMapping mapping, char translationColor, boolean customNameOnly, boolean includeAll
   ) {
      if (components != null) {
         if (TooltipOptions.hideTooltip(components)) {
            return "";
         }

         Component customName = components.get(DataComponentTypes.CUSTOM_NAME);
         if (customName != null) {
            return MessageTranslator.convertMessage(customName, session.locale());
         }

         if (!customNameOnly) {
            if (mapping.getJavaItem() instanceof PotionItem) {
               PotionContents potionContents = components.get(DataComponentTypes.POTION_CONTENTS);
               if (potionContents != null) {
                  String potionName = getPotionName(potionContents, mapping, session.locale());
                  if (potionName != null) {
                     return "§r§" + translationColor + potionName;
                  }
               }
            }

            if (includeAll) {
               WrittenBookContent bookContent = components.get(DataComponentTypes.WRITTEN_BOOK_CONTENT);
               if (bookContent != null) {
                  return "§r§" + translationColor + bookContent.getTitle().getRaw();
               }
            }

            customName = components.get(DataComponentTypes.ITEM_NAME);
            if (customName != null) {
               return "§r§" + translationColor + MessageTranslator.convertMessage(customName, session.locale());
            }
         }
      }

      if (mapping.hasTranslation()) {
         String translationKey = mapping.getTranslationString();
         return "§r§" + translationColor + MinecraftLocale.getLocaleString(translationKey, session.locale());
      } else {
         return null;
      }
   }

   public static void translateCustomItem(GeyserSession session, int stackSize, DataComponents components, Builder builder, ItemMapping mapping) {
      ItemDefinition definition = CustomItemTranslator.getCustomItem(session, stackSize, components, mapping);
      if (definition != null) {
         builder.definition(definition);
         builder.blockDefinition(null);
      }
   }

   private static void translateCustomBlock(CustomBlockData customBlockData, GeyserSession session, Builder builder) {
      ItemDefinition itemDefinition = session.getItemMappings().getCustomBlockItemDefinitions().get(customBlockData);
      BlockDefinition blockDefinition = session.getBlockMappings().getCustomBlockStateDefinitions().get(customBlockData.defaultBlockState());
      builder.definition(itemDefinition);
      builder.blockDefinition(blockDefinition);
   }

   @Nullable
   private static CustomSkull getCustomSkull(@Nullable ResolvableProfile profile) {
      if (profile == null) {
         return null;
      } else {
         GameProfile resolved = SkinManager.resolveProfile(profile).getNow(null);
         if (resolved == null) {
            return null;
         } else {
            Texture skinTexture = SkinManager.getTextureDataFromProfile(resolved, TextureType.SKIN);
            return skinTexture == null ? null : BlockRegistries.CUSTOM_SKULLS.get(skinTexture.getHash());
         }
      }
   }

   private static void translatePlayerHead(GeyserSession session, ResolvableProfile profile, Builder builder) {
      CustomSkull customSkull = getCustomSkull(profile);
      if (customSkull != null) {
         CustomBlockData customBlockData = customSkull.getCustomBlockData();
         ItemDefinition itemDefinition = session.getItemMappings().getCustomBlockItemDefinitions().get(customBlockData);
         builder.definition(itemDefinition);
         builder.blockDefinition(null);
      }
   }

   static {
      SLOT_NAMES.put(EquipmentSlotGroup.ANY, "any");
      SLOT_NAMES.put(EquipmentSlotGroup.MAIN_HAND, "mainhand");
      SLOT_NAMES.put(EquipmentSlotGroup.OFF_HAND, "offhand");
      SLOT_NAMES.put(EquipmentSlotGroup.HAND, "hand");
      SLOT_NAMES.put(EquipmentSlotGroup.FEET, "feet");
      SLOT_NAMES.put(EquipmentSlotGroup.LEGS, "legs");
      SLOT_NAMES.put(EquipmentSlotGroup.CHEST, "chest");
      SLOT_NAMES.put(EquipmentSlotGroup.HEAD, "head");
      SLOT_NAMES.put(EquipmentSlotGroup.ARMOR, "armor");
      SLOT_NAMES.put(EquipmentSlotGroup.BODY, "body");
   }
}
