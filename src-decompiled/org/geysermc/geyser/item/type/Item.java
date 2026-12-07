package org.geysermc.geyser.item.type;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.BedrockEnchantment;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponentGetter;
import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.EnvironmentUtils;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;
import org.jetbrains.annotations.UnmodifiableView;

public class Item {
   public static final int BEDROCK_MAX_STACK_SIZE = 64;
   private static final Map<Block, Item> BLOCK_TO_ITEM = new HashMap<>();
   protected final Key javaIdentifier;
   private int javaId = -1;
   private final int attackDamage;
   private DataComponents baseComponents;
   private List<ResolvableComponent<?>> resolvableComponents;
   private List<? extends DataComponentType<?>> resolvableComponentTypes;

   public Item(String javaIdentifier, Item.Builder builder) {
      this.javaIdentifier = MinecraftKey.key(javaIdentifier);
      this.attackDamage = builder.attackDamage;
      if (builder.components != null) {
         this.baseComponents = builder.components;
      }

      if (builder.resolvableComponents != null) {
         this.loadResolvableComponents(builder.resolvableComponents);
      }
   }

   private void loadResolvableComponents(List<ResolvableComponent<?>> resolvableComponents) {
      if (this.resolvableComponents != null) {
         throw new IllegalStateException("resolvableComponents was already initialised");
      } else if (resolvableComponents == null) {
         GeyserImpl.getInstance()
            .getLogger()
            .warning("Tried to load null resolvableComponents. If this is a testing environment, you can ignore this message.");
      } else {
         this.resolvableComponents = resolvableComponents;
         this.resolvableComponentTypes = resolvableComponents.stream().map(ResolvableComponent::type).toList();
      }
   }

   public String javaIdentifier() {
      return this.javaIdentifier.asString();
   }

   public Key javaKey() {
      return this.javaIdentifier;
   }

   public int javaId() {
      return this.javaId;
   }

   public int defaultMaxDamage() {
      return this.baseComponents.getOrDefault(DataComponentTypes.MAX_DAMAGE, 0);
   }

   public int defaultAttackDamage() {
      return this.attackDamage;
   }

   public int defaultMaxStackSize() {
      return this.baseComponents.getOrDefault(DataComponentTypes.MAX_STACK_SIZE, 1);
   }

   public boolean is(GeyserSession session, Tag<Item> tag) {
      return session.getTagCache().is(tag, this.javaId);
   }

   public boolean is(GeyserSession session, HolderSet set) {
      return session.getTagCache().is(set, JavaRegistries.ITEM, this.javaId);
   }

   @NonNull
   @UnmodifiableView
   public DataComponents gatherComponents(@NonNull ResolvableComponentGetter resolvableGetter, @Nullable DataComponents others) {
      DataComponents base = this.baseComponents.clone();
      if (!this.resolvableComponents.isEmpty()) {
         DataComponents resolvedComponents = resolvableGetter.getResolvedComponents(this);
         if (resolvedComponents != null) {
            base.getDataComponents().putAll(resolvedComponents.getDataComponents());
         } else {
            GeyserImpl.getInstance().getLogger().debug("Unable to resolve components for item because resolvableGetter didn't have any for it");
         }
      }

      if (others != null) {
         base.getDataComponents().putAll(others.getDataComponents());
      }

      return new DataComponents(Collections.unmodifiableMap(base.getDataComponents()));
   }

   @Nullable
   public <T> T getComponent(@NonNull ResolvableComponentGetter resolvableGetter, @NonNull DataComponentType<T> type) {
      if (this.resolvableComponentTypes.contains(type)) {
         DataComponents resolvedComponents = resolvableGetter.getResolvedComponents(this);
         if (resolvedComponents != null) {
            return resolvedComponents.get(type);
         }

         GeyserImpl.getInstance().getLogger().debug("Unable to resolve component " + type + " for item because resolvableGetter didn't have any for it");
      }

      return this.baseComponents.get(type);
   }

   public String translationKey() {
      return "item." + this.javaIdentifier.namespace() + "." + this.javaIdentifier.value();
   }

   public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
      return this != Items.AIR && count > 0
         ? ItemData.builder().definition(mapping.getBedrockDefinition()).damage(mapping.getBedrockData()).count(Math.min(count, 64))
         : ItemData.builder();
   }

   @NonNull
   public GeyserItemStack translateToJava(GeyserSession session, @NonNull ItemData itemData, @NonNull ItemMapping mapping, @NonNull ItemMappings mappings) {
      return GeyserItemStack.of(session, this.javaId, itemData.getCount());
   }

   public ItemMapping toBedrockDefinition(DataComponents components, ItemMappings mappings) {
      return mappings.getMapping(this.javaId);
   }

   public void translateComponentsToBedrock(
      GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      if (session != null) {
         List<Component> loreComponents = components.get(DataComponentTypes.LORE);
         if (loreComponents != null && tooltip.showInTooltip(DataComponentTypes.LORE)) {
            List<String> lore = builder.getOrCreateLore();

            for (Component loreComponent : loreComponents) {
               lore.add(MessageTranslator.convertMessage(loreComponent, session.locale()));
            }
         }

         Integer damage = components.get(DataComponentTypes.DAMAGE);
         if (damage != null) {
            builder.setDamage(damage);
         }

         List<NbtMap> enchantNbtList = new ArrayList<>();
         ItemEnchantments enchantments = components.get(DataComponentTypes.ENCHANTMENTS);
         if (enchantments != null) {
            for (Entry<Integer, Integer> enchantment : enchantments.getEnchantments().entrySet()) {
               NbtMap enchantNbt = this.remapEnchantment(session, enchantment.getKey(), enchantment.getValue(), builder);
               if (enchantNbt != null) {
                  enchantNbtList.add(enchantNbt);
               }
            }
         }

         if (!enchantNbtList.isEmpty()) {
            builder.putList("ench", NbtType.COMPOUND, enchantNbtList);
         }

         Integer repairCost = components.get(DataComponentTypes.REPAIR_COST);
         if (repairCost != null && repairCost != 0) {
            builder.putInt("RepairCost", repairCost);
         }

         if (components.getDataComponents().containsKey(DataComponentTypes.UNBREAKABLE)) {
            builder.putByte("Unbreakable", (byte)1);
         }

         if (!this.baseComponents.equals(components)) {
            builder.putInt("GeyserHash", components.hashCode());
         }
      }
   }

   public void translateNbtToJava(GeyserSession session, @NonNull NbtMap bedrockTag, @NonNull DataComponents components, ItemMapping mapping) {
   }

   @Nullable
   protected final NbtMap remapEnchantment(GeyserSession session, int enchantId, int level, BedrockItemBuilder builder) {
      Enchantment enchantment = session.getRegistryCache().registry(JavaRegistries.ENCHANTMENT).byId(enchantId);
      if (enchantment == null) {
         GeyserImpl.getInstance().getLogger().debug("Unknown Java enchantment while NBT item translating: " + enchantId);
         return null;
      } else {
         BedrockEnchantment bedrockEnchantment = enchantment.bedrockEnchantment();
         if (bedrockEnchantment == null) {
            String enchantmentTranslation = MinecraftLocale.getLocaleString(enchantment.description(), session.locale());
            this.addJavaOnlyEnchantment(session, builder, enchantmentTranslation, level);
            builder.addEnchantmentGlint();
            return null;
         } else {
            return NbtMap.builder().putShort("id", (short)bedrockEnchantment.ordinal()).putShort("lvl", (short)level).build();
         }
      }
   }

   private void addJavaOnlyEnchantment(GeyserSession session, BedrockItemBuilder builder, String enchantmentName, int level) {
      String lvlTranslation = MinecraftLocale.getLocaleString("enchantment.level." + level, session.locale());
      builder.getOrCreateLore().addFirst("§r§7" + enchantmentName + " " + lvlTranslation);
   }

   protected final void translateDyedColor(DataComponents components, BedrockItemBuilder builder) {
      Integer dyedItemColor = components.get(DataComponentTypes.DYED_COLOR);
      if (dyedItemColor != null) {
         builder.putInt("customColor", dyedItemColor);
      }
   }

   public boolean ignoreDamage() {
      return false;
   }

   public GeyserItemStack newItemStack(GeyserSession session, int count, DataComponents components) {
      return GeyserItemStack.of(session, this.javaId, count, components);
   }

   public void setJavaId(int javaId) {
      if (this.javaId != -1) {
         throw new RuntimeException("Item ID has already been set!");
      } else {
         this.javaId = javaId;
         if (this.baseComponents == null) {
            this.baseComponents = Registries.DEFAULT_DATA_COMPONENTS.get(javaId);
            if (this.baseComponents == null && !EnvironmentUtils.IS_UNIT_TESTING) {
               throw new AssertionError("Item was loaded before default item data components were loaded!");
            }
         }

         if (this.resolvableComponents == null) {
            this.loadResolvableComponents(Registries.RESOLVABLE_DEFAULT_DATA_COMPONENTS.get(javaId));
         }
      }
   }

   @Override
   public String toString() {
      return "Item{javaIdentifier='" + this.javaIdentifier + "', javaId=" + this.javaId + "}";
   }

   @NonNull
   public static Item byBlock(Block block) {
      return BLOCK_TO_ITEM.getOrDefault(block, Items.AIR);
   }

   protected static void registerBlock(Block block, Item item) {
      BLOCK_TO_ITEM.put(block, item);
   }

   public static Item.Builder builder() {
      return new Item.Builder();
   }

   @Generated
   public List<ResolvableComponent<?>> resolvableComponents() {
      return this.resolvableComponents;
   }

   public static final class Builder {
      private DataComponents components;
      private List<ResolvableComponent<?>> resolvableComponents;
      private int attackDamage;

      public Item.Builder attackDamage(double attackDamage) {
         this.attackDamage = (int)attackDamage;
         return this;
      }

      public Item.Builder components(DataComponents components) {
         this.components = components;
         return this;
      }

      public Item.Builder resolvableComponents(List<ResolvableComponent<?>> resolvableComponents) {
         this.resolvableComponents = resolvableComponents;
         return this;
      }

      private Builder() {
      }
   }
}
