package org.geysermc.geyser.registry.populator;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemCategory;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemGroup;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData.Builder;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.type.BlockMappings;
import org.geysermc.geyser.registry.type.GeyserBedrockBlock;
import org.geysermc.geyser.registry.type.GeyserMappingItem;
import org.geysermc.geyser.util.JsonUtils;

public class CreativeItemRegistryPopulator {
   private static final List<BiPredicate<String, Integer>> JAVA_ONLY_ITEM_FILTER = List.of(
      (identifier, data) -> identifier.equals("minecraft:empty_map") && data == 2
   );

   static void readCreativeItemGroups(
      ItemRegistryPopulator.PaletteVersion palette,
      List<CreativeItemData> creativeItemData,
      List<CreativeItemGroup> creativeItemGroups,
      Map<String, Integer> groupIndexMap,
      Map<CreativeItemCategory, Integer> lastCreativeItemGroup
   ) {
      GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();

      JsonArray creativeItemEntries;
      try (InputStream stream = bootstrap.getResourceOrThrow(String.format("bedrock/creative_items.%s.json", palette.creativeVersion()))) {
         creativeItemEntries = JsonUtils.fromJson(stream).getAsJsonArray("groups");
      } catch (Exception var17) {
         throw new AssertionError("Unable to load creative item groups", var17);
      }

      for (JsonElement creativeItemEntry : creativeItemEntries) {
         JsonObject creativeItemEntryObject = creativeItemEntry.getAsJsonObject();
         CreativeItemCategory category = CreativeItemCategory.valueOf(creativeItemEntryObject.get("category").getAsString().toUpperCase(Locale.ROOT));
         String name = creativeItemEntryObject.get("name").getAsString();
         JsonElement icon = creativeItemEntryObject.get("icon");
         String identifier = icon.getAsJsonObject().get("id").getAsString();
         ItemData itemData;
         if (identifier.equals("minecraft:air")) {
            itemData = ItemData.AIR;
         } else {
            itemData = creativeItemData.stream()
               .map(CreativeItemData::getItem)
               .filter(item -> item.getDefinition().getIdentifier().equals(identifier))
               .findFirst()
               .orElseThrow();
         }

         if (!name.isEmpty()) {
            groupIndexMap.put(name, creativeItemGroups.size());
         }

         creativeItemGroups.add(new CreativeItemGroup(category, name, itemData));
      }

      CreativeItemCategory categoryx = null;

      for (int i = 0; i < creativeItemGroups.size(); i++) {
         CreativeItemGroup creativeItemGroup = creativeItemGroups.get(i);
         if (categoryx == null) {
            categoryx = creativeItemGroup.getCategory();
         }

         if (creativeItemGroup.getCategory() != categoryx) {
            lastCreativeItemGroup.put(categoryx, i - 1);
            categoryx = creativeItemGroup.getCategory();
         }

         if (i == creativeItemGroups.size() - 1) {
            lastCreativeItemGroup.put(creativeItemGroup.getCategory(), i);
         }
      }
   }

   static void populate(
      ItemRegistryPopulator.PaletteVersion palette,
      Map<String, ItemDefinition> definitions,
      Map<String, GeyserMappingItem> items,
      BiConsumer<Builder, Integer> itemConsumer
   ) {
      GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();

      JsonArray creativeItemEntries;
      try (InputStream stream = bootstrap.getResourceOrThrow(String.format("bedrock/creative_items.%s.json", palette.creativeVersion()))) {
         creativeItemEntries = JsonUtils.fromJson(stream).getAsJsonArray("items");
      } catch (Exception var14) {
         throw new AssertionError("Unable to load creative items", var14);
      }

      BlockMappings blockMappings = BlockRegistries.BLOCKS.forVersion(palette.protocolVersion());

      for (JsonElement itemNode : creativeItemEntries) {
         Builder itemBuilder = createItemData((JsonObject)itemNode, items, blockMappings, definitions);
         if (itemBuilder != null) {
            JsonElement groupIdElement = itemNode.getAsJsonObject().get("groupId");
            int groupId = groupIdElement != null ? groupIdElement.getAsInt() : 0;
            itemConsumer.accept(itemBuilder, groupId);
         }
      }
   }

   @Nullable
   private static Builder createItemData(
      JsonObject itemNode, Map<String, GeyserMappingItem> items, BlockMappings blockMappings, Map<String, ItemDefinition> definitions
   ) {
      int count = 1;
      int damage = 0;
      NbtMap tag = null;
      String identifier = itemNode.get("id").getAsString();

      for (BiPredicate<String, Integer> predicate : JAVA_ONLY_ITEM_FILTER) {
         if (predicate.test(identifier, damage)) {
            return null;
         }
      }

      if (!items.containsKey(identifier) && !identifier.equals("minecraft:lodestone_compass")) {
         boolean found = false;

         for (GeyserMappingItem mapping : items.values()) {
            if (mapping.getBedrockIdentifier().equals(identifier)) {
               found = true;
               break;
            }
         }
      }

      JsonElement damageNode = itemNode.get("damage");
      if (damageNode != null) {
         damage = damageNode.getAsInt();
      }

      JsonElement countNode = itemNode.get("count");
      if (countNode != null) {
         count = countNode.getAsInt();
      }

      GeyserBedrockBlock blockDefinition = null;
      JsonElement blockStateNode;
      if ((blockStateNode = itemNode.get("block_state_b64")) != null) {
         byte[] bytes = Base64.getDecoder().decode(blockStateNode.getAsString());
         ByteArrayInputStream bais = new ByteArrayInputStream(bytes);

         try {
            NbtMap stateTag = (NbtMap)NbtUtils.createReaderLE(bais).readTag();
            NbtMapBuilder builder = stateTag.toBuilder();
            builder.remove("name_hash");
            builder.remove("network_id");
            builder.remove("version");
            builder.remove("block_id");
            blockDefinition = blockMappings.getDefinition(builder.build());
         } catch (IOException var17) {
            var17.printStackTrace();
         }
      }

      JsonElement nbtNode = itemNode.get("nbt_b64");
      if (nbtNode != null) {
         byte[] bytes = Base64.getDecoder().decode(nbtNode.getAsString());
         ByteArrayInputStream bais = new ByteArrayInputStream(bytes);

         try {
            tag = (NbtMap)NbtUtils.createReaderLE(bais).readTag();
         } catch (IOException var16) {
            var16.printStackTrace();
         }
      }

      ItemDefinition definition = definitions.get(identifier);
      if (definition == null) {
         GeyserImpl.getInstance().getLogger().debug("Unknown item definition with identifier " + identifier + " when loading creative items!");
         return null;
      } else {
         return ItemData.builder().definition(definition).damage(damage).count(count).tag(tag).blockDefinition(blockDefinition);
      }
   }
}
