package org.geysermc.geyser.inventory.recipe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemTagDescriptor;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.session.cache.registry.RegistryEntryData;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimMaterial;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ArmorTrim.TrimPattern;

public final class TrimRecipes {
   public static final String ID = "minecraft:smithing_armor_trim";
   public static final ItemDescriptorWithCount BASE = tagDescriptor("minecraft:trimmable_armors");
   public static final ItemDescriptorWithCount ADDITION = tagDescriptor("minecraft:trim_materials");
   public static final ItemDescriptorWithCount TEMPLATE = tagDescriptor("minecraft:trim_templates");
   private final List<org.cloudburstmc.protocol.bedrock.data.TrimMaterial> bedrockTrimMaterials = new ObjectArrayList<>();
   private final List<org.cloudburstmc.protocol.bedrock.data.TrimPattern> bedrockTrimPatterns = new ObjectArrayList<>();

   public void initializeBedrockTrimRecipes(GeyserSession session) {
      this.bedrockTrimMaterials.clear();
      this.bedrockTrimPatterns.clear();
      Map<Holder<TrimMaterial>, Item> trimMaterialProviders = getTrimMaterialProviders(session);
      session.getRegistryCache()
         .registry(JavaRegistries.TRIM_MATERIAL)
         .forEach(
            material -> this.bedrockTrimMaterials.add(translateJavaTrimMaterial(session, (RegistryEntryData<TrimMaterial>)material, trimMaterialProviders))
         );
      session.getRegistryCache()
         .registry(JavaRegistries.TRIM_PATTERN)
         .forEach(pattern -> this.bedrockTrimPatterns.add(translateJavaTrimPattern(session, (RegistryEntryData<TrimPattern>)pattern)));
   }

   private static org.cloudburstmc.protocol.bedrock.data.TrimMaterial translateJavaTrimMaterial(
      GeyserSession session, RegistryEntryData<TrimMaterial> java, Map<Holder<TrimMaterial>, Item> trimMaterialProviders
   ) {
      String key = java.key().asMinimalString();
      String legacy = MessageTranslator.convertMessage(Component.space().style(java.data().description().style()));
      String color = legacy.isBlank() ? "§f" : legacy.substring(2).trim();
      ItemMapping trimItem = null;

      for (Holder<TrimMaterial> provider : trimMaterialProviders.keySet()) {
         if (provider.isCustom() && java.data().assetBase().equals(provider.custom().assetBase()) || provider.isId() && provider.id() == java.id()) {
            trimItem = session.getItemMappings().getMapping(trimMaterialProviders.get(provider));
            break;
         }
      }

      if (trimItem == null) {
         GeyserImpl.getInstance().getLogger().debug("Unable to found trim material item for material " + java.key());
         trimItem = ItemMapping.AIR;
      }

      return new org.cloudburstmc.protocol.bedrock.data.TrimMaterial(key, color, trimItem.getBedrockIdentifier());
   }

   private static org.cloudburstmc.protocol.bedrock.data.TrimPattern translateJavaTrimPattern(GeyserSession session, RegistryEntryData<TrimPattern> java) {
      String key = java.key().asMinimalString();
      String identifier = java.key().asString() + "_armor_trim_smithing_template";
      ItemMapping itemMapping = ItemMapping.AIR;
      itemMapping = session.getItemMappings().getMapping(identifier);
      if (itemMapping == null) {
         GeyserImpl.getInstance().getLogger().debug("Unable to found trim pattern item for pattern " + java.key());
         itemMapping = ItemMapping.AIR;
      }

      return new org.cloudburstmc.protocol.bedrock.data.TrimPattern(itemMapping.getBedrockIdentifier(), key);
   }

   public static TrimMaterial readTrimMaterial(RegistryEntryContext context) {
      return new TrimMaterial(context.data().getString("asset_name"), Map.of(), MessageTranslator.componentFromNbtTag(context.data().get("description")));
   }

   public static TrimPattern readTrimPattern(RegistryEntryContext context) {
      return new TrimPattern(
         MinecraftKey.key(context.data().getString("asset_id")),
         MessageTranslator.componentFromNbtTag(context.data().get("description")),
         context.data().getBoolean("decal", false)
      );
   }

   private static Map<Holder<TrimMaterial>, Item> getTrimMaterialProviders(GeyserSession session) {
      Map<Holder<TrimMaterial>, Item> trimMaterialProviders = new HashMap<>();

      for (Item item : Registries.JAVA_ITEMS.get()) {
         Holder<TrimMaterial> provider = item.getComponent(session.getComponentCache(), DataComponentTypes.PROVIDES_TRIM_MATERIAL);
         if (provider != null) {
            trimMaterialProviders.put(provider, item);
         }
      }

      return trimMaterialProviders;
   }

   private static ItemDescriptorWithCount tagDescriptor(String tag) {
      return new ItemDescriptorWithCount(new ItemTagDescriptor(tag), 1);
   }

   @Generated
   public List<org.cloudburstmc.protocol.bedrock.data.TrimMaterial> bedrockTrimMaterials() {
      return this.bedrockTrimMaterials;
   }

   @Generated
   public List<org.cloudburstmc.protocol.bedrock.data.TrimPattern> bedrockTrimPatterns() {
      return this.bedrockTrimPatterns;
   }
}
