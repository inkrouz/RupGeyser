package org.geysermc.geyser.registry.type;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemGroup;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.common.DefinitionRegistry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.StoredItemMappings;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

public final class ItemMappings implements DefinitionRegistry<ItemDefinition> {
   private final Map<String, ItemMapping> cachedJavaMappings = new WeakHashMap<>();
   private final ItemMapping[] items;
   private final ItemMapping lodestoneCompass;
   private final Int2ObjectMap<ItemMapping> lightBlocks;
   private final List<CreativeItemGroup> creativeItemGroups;
   private final List<CreativeItemData> creativeItems;
   private final Int2ObjectMap<ItemDefinition> itemDefinitions;
   private final List<ItemDefinition> componentItemData;
   private final StoredItemMappings storedItems;
   private final Set<Item> javaOnlyItems;
   private final List<ItemDefinition> buckets;
   private final List<ItemDefinition> boats;
   private final Int2ObjectMap<String> customIdMappings;
   private final Integer[] zeroBlockDefinitionRuntimeId;
   private final IntSet nonVanillaCustomItemIds;
   private final Object2ObjectMap<CustomBlockData, ItemDefinition> customBlockItemDefinitions;

   public ItemMapping getMapping(@NonNull GeyserItemStack itemStack) {
      return this.getMapping(itemStack.getJavaId());
   }

   @NonNull
   public ItemMapping getMapping(@NonNull ItemStack itemStack) {
      return this.getMapping(itemStack.getId());
   }

   @NonNull
   public ItemMapping getMapping(int javaId) {
      return javaId >= 0 && javaId < this.items.length ? this.items[javaId] : ItemMapping.AIR;
   }

   @NonNull
   public ItemMapping getMapping(Item javaItem) {
      return this.getMapping(javaItem.javaId());
   }

   @Nullable
   public ItemMapping getMapping(String javaIdentifier) {
      return this.cachedJavaMappings.computeIfAbsent(javaIdentifier, key -> {
         for (ItemMapping mapping : this.items) {
            if (mapping.getJavaItem().javaIdentifier().equals(key)) {
               return mapping;
            }
         }

         return null;
      });
   }

   @NonNull
   public ItemMapping getMapping(ItemData data) {
      ItemDefinition definition = data.getDefinition();
      if (ItemDefinition.AIR.equals(definition)) {
         return ItemMapping.AIR;
      } else if (definition.getRuntimeId() == this.lodestoneCompass.getBedrockDefinition().getRuntimeId()) {
         return this.lodestoneCompass;
      } else {
         ItemMapping lightBlock = this.lightBlocks.get(definition.getRuntimeId());
         if (lightBlock != null) {
            return lightBlock;
         } else {
            boolean isBlock = this.isValidBlockItem(data);
            boolean hasDamage = data.getDamage() != 0;

            for (ItemMapping mapping : this.items) {
               if (mapping.getBedrockDefinition().getRuntimeId() == definition.getRuntimeId()
                  && (
                     isBlock && !hasDamage
                        ? data.getBlockDefinition() == mapping.getBedrockBlockDefinition()
                        : mapping.getBedrockData() == data.getDamage()
                           || mapping.getJavaItem().ignoreDamage()
                           || mapping.getJavaItem() == Items.SUSPICIOUS_STEW
                  )
                  && !this.javaOnlyItems.contains(mapping.getJavaItem())) {
                  return mapping;
               }
            }

            GeyserImpl.getInstance().getLogger().debug("Missing mapping for bedrock item " + data);
            return ItemMapping.AIR;
         }
      }
   }

   public boolean isValidBlockItem(ItemData itemData) {
      BlockDefinition blockDefinition = itemData.getBlockDefinition();
      if (blockDefinition == null) {
         return false;
      } else if (blockDefinition.getRuntimeId() != 0) {
         return true;
      } else {
         Integer[] var3 = this.zeroBlockDefinitionRuntimeId;
         int var4 = var3.length;

         for (int var5 = 0; var5 < var4; var5++) {
            int other = var3[var5];
            if (itemData.getDefinition().getRuntimeId() == other) {
               return true;
            }
         }

         return false;
      }
   }

   @Nullable
   public ItemDefinition getDefinition(int bedrockId) {
      return this.itemDefinitions.get(bedrockId);
   }

   @Nullable
   public ItemDefinition getDefinition(String bedrockIdentifier) {
      for (ItemDefinition itemDefinition : this.itemDefinitions.values()) {
         if (itemDefinition.getIdentifier().equals(bedrockIdentifier)) {
            return itemDefinition;
         }
      }

      return null;
   }

   public boolean isRegistered(ItemDefinition definition) {
      return this.getDefinition(definition.getRuntimeId()) == definition;
   }

   @Generated
   ItemMappings(
      final ItemMapping[] items,
      final ItemMapping lodestoneCompass,
      final Int2ObjectMap<ItemMapping> lightBlocks,
      final List<CreativeItemGroup> creativeItemGroups,
      final List<CreativeItemData> creativeItems,
      final Int2ObjectMap<ItemDefinition> itemDefinitions,
      final List<ItemDefinition> componentItemData,
      final StoredItemMappings storedItems,
      final Set<Item> javaOnlyItems,
      final List<ItemDefinition> buckets,
      final List<ItemDefinition> boats,
      final Int2ObjectMap<String> customIdMappings,
      final Integer[] zeroBlockDefinitionRuntimeId,
      final IntSet nonVanillaCustomItemIds,
      final Object2ObjectMap<CustomBlockData, ItemDefinition> customBlockItemDefinitions
   ) {
      this.items = items;
      this.lodestoneCompass = lodestoneCompass;
      this.lightBlocks = lightBlocks;
      this.creativeItemGroups = creativeItemGroups;
      this.creativeItems = creativeItems;
      this.itemDefinitions = itemDefinitions;
      this.componentItemData = componentItemData;
      this.storedItems = storedItems;
      this.javaOnlyItems = javaOnlyItems;
      this.buckets = buckets;
      this.boats = boats;
      this.customIdMappings = customIdMappings;
      this.zeroBlockDefinitionRuntimeId = zeroBlockDefinitionRuntimeId;
      this.nonVanillaCustomItemIds = nonVanillaCustomItemIds;
      this.customBlockItemDefinitions = customBlockItemDefinitions;
   }

   @Generated
   public static ItemMappings.ItemMappingsBuilder builder() {
      return new ItemMappings.ItemMappingsBuilder();
   }

   @Generated
   public Map<String, ItemMapping> getCachedJavaMappings() {
      return this.cachedJavaMappings;
   }

   @Generated
   public ItemMapping[] getItems() {
      return this.items;
   }

   @Generated
   public ItemMapping getLodestoneCompass() {
      return this.lodestoneCompass;
   }

   @Generated
   public Int2ObjectMap<ItemMapping> getLightBlocks() {
      return this.lightBlocks;
   }

   @Generated
   public List<CreativeItemGroup> getCreativeItemGroups() {
      return this.creativeItemGroups;
   }

   @Generated
   public List<CreativeItemData> getCreativeItems() {
      return this.creativeItems;
   }

   @Generated
   public Int2ObjectMap<ItemDefinition> getItemDefinitions() {
      return this.itemDefinitions;
   }

   @Generated
   public List<ItemDefinition> getComponentItemData() {
      return this.componentItemData;
   }

   @Generated
   public StoredItemMappings getStoredItems() {
      return this.storedItems;
   }

   @Generated
   public Set<Item> getJavaOnlyItems() {
      return this.javaOnlyItems;
   }

   @Generated
   public List<ItemDefinition> getBuckets() {
      return this.buckets;
   }

   @Generated
   public List<ItemDefinition> getBoats() {
      return this.boats;
   }

   @Generated
   public Int2ObjectMap<String> getCustomIdMappings() {
      return this.customIdMappings;
   }

   @Generated
   public Integer[] getZeroBlockDefinitionRuntimeId() {
      return this.zeroBlockDefinitionRuntimeId;
   }

   @Generated
   public IntSet getNonVanillaCustomItemIds() {
      return this.nonVanillaCustomItemIds;
   }

   @Generated
   public Object2ObjectMap<CustomBlockData, ItemDefinition> getCustomBlockItemDefinitions() {
      return this.customBlockItemDefinitions;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ItemMappings other)) {
         return false;
      } else {
         Object this$cachedJavaMappings = this.getCachedJavaMappings();
         Object other$cachedJavaMappings = other.getCachedJavaMappings();
         if (this$cachedJavaMappings == null ? other$cachedJavaMappings == null : this$cachedJavaMappings.equals(other$cachedJavaMappings)) {
            if (!Arrays.deepEquals(this.getItems(), other.getItems())) {
               return false;
            } else {
               Object this$lodestoneCompass = this.getLodestoneCompass();
               Object other$lodestoneCompass = other.getLodestoneCompass();
               if (this$lodestoneCompass == null ? other$lodestoneCompass == null : this$lodestoneCompass.equals(other$lodestoneCompass)) {
                  Object this$lightBlocks = this.getLightBlocks();
                  Object other$lightBlocks = other.getLightBlocks();
                  if (this$lightBlocks == null ? other$lightBlocks == null : this$lightBlocks.equals(other$lightBlocks)) {
                     Object this$creativeItemGroups = this.getCreativeItemGroups();
                     Object other$creativeItemGroups = other.getCreativeItemGroups();
                     if (this$creativeItemGroups == null ? other$creativeItemGroups == null : this$creativeItemGroups.equals(other$creativeItemGroups)) {
                        Object this$creativeItems = this.getCreativeItems();
                        Object other$creativeItems = other.getCreativeItems();
                        if (this$creativeItems == null ? other$creativeItems == null : this$creativeItems.equals(other$creativeItems)) {
                           Object this$itemDefinitions = this.getItemDefinitions();
                           Object other$itemDefinitions = other.getItemDefinitions();
                           if (this$itemDefinitions == null ? other$itemDefinitions == null : this$itemDefinitions.equals(other$itemDefinitions)) {
                              Object this$componentItemData = this.getComponentItemData();
                              Object other$componentItemData = other.getComponentItemData();
                              if (this$componentItemData == null ? other$componentItemData == null : this$componentItemData.equals(other$componentItemData)) {
                                 Object this$storedItems = this.getStoredItems();
                                 Object other$storedItems = other.getStoredItems();
                                 if (this$storedItems == null ? other$storedItems == null : this$storedItems.equals(other$storedItems)) {
                                    Object this$javaOnlyItems = this.getJavaOnlyItems();
                                    Object other$javaOnlyItems = other.getJavaOnlyItems();
                                    if (this$javaOnlyItems == null ? other$javaOnlyItems == null : this$javaOnlyItems.equals(other$javaOnlyItems)) {
                                       Object this$buckets = this.getBuckets();
                                       Object other$buckets = other.getBuckets();
                                       if (this$buckets == null ? other$buckets == null : this$buckets.equals(other$buckets)) {
                                          Object this$boats = this.getBoats();
                                          Object other$boats = other.getBoats();
                                          if (this$boats == null ? other$boats == null : this$boats.equals(other$boats)) {
                                             Object this$customIdMappings = this.getCustomIdMappings();
                                             Object other$customIdMappings = other.getCustomIdMappings();
                                             if (this$customIdMappings == null
                                                ? other$customIdMappings == null
                                                : this$customIdMappings.equals(other$customIdMappings)) {
                                                if (!Arrays.deepEquals(this.getZeroBlockDefinitionRuntimeId(), other.getZeroBlockDefinitionRuntimeId())) {
                                                   return false;
                                                } else {
                                                   Object this$nonVanillaCustomItemIds = this.getNonVanillaCustomItemIds();
                                                   Object other$nonVanillaCustomItemIds = other.getNonVanillaCustomItemIds();
                                                   if (this$nonVanillaCustomItemIds == null
                                                      ? other$nonVanillaCustomItemIds == null
                                                      : this$nonVanillaCustomItemIds.equals(other$nonVanillaCustomItemIds)) {
                                                      Object this$customBlockItemDefinitions = this.getCustomBlockItemDefinitions();
                                                      Object other$customBlockItemDefinitions = other.getCustomBlockItemDefinitions();
                                                      return this$customBlockItemDefinitions == null
                                                         ? other$customBlockItemDefinitions == null
                                                         : this$customBlockItemDefinitions.equals(other$customBlockItemDefinitions);
                                                   } else {
                                                      return false;
                                                   }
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
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $cachedJavaMappings = this.getCachedJavaMappings();
      result = result * 59 + ($cachedJavaMappings == null ? 43 : $cachedJavaMappings.hashCode());
      result = result * 59 + Arrays.deepHashCode(this.getItems());
      Object $lodestoneCompass = this.getLodestoneCompass();
      result = result * 59 + ($lodestoneCompass == null ? 43 : $lodestoneCompass.hashCode());
      Object $lightBlocks = this.getLightBlocks();
      result = result * 59 + ($lightBlocks == null ? 43 : $lightBlocks.hashCode());
      Object $creativeItemGroups = this.getCreativeItemGroups();
      result = result * 59 + ($creativeItemGroups == null ? 43 : $creativeItemGroups.hashCode());
      Object $creativeItems = this.getCreativeItems();
      result = result * 59 + ($creativeItems == null ? 43 : $creativeItems.hashCode());
      Object $itemDefinitions = this.getItemDefinitions();
      result = result * 59 + ($itemDefinitions == null ? 43 : $itemDefinitions.hashCode());
      Object $componentItemData = this.getComponentItemData();
      result = result * 59 + ($componentItemData == null ? 43 : $componentItemData.hashCode());
      Object $storedItems = this.getStoredItems();
      result = result * 59 + ($storedItems == null ? 43 : $storedItems.hashCode());
      Object $javaOnlyItems = this.getJavaOnlyItems();
      result = result * 59 + ($javaOnlyItems == null ? 43 : $javaOnlyItems.hashCode());
      Object $buckets = this.getBuckets();
      result = result * 59 + ($buckets == null ? 43 : $buckets.hashCode());
      Object $boats = this.getBoats();
      result = result * 59 + ($boats == null ? 43 : $boats.hashCode());
      Object $customIdMappings = this.getCustomIdMappings();
      result = result * 59 + ($customIdMappings == null ? 43 : $customIdMappings.hashCode());
      result = result * 59 + Arrays.deepHashCode(this.getZeroBlockDefinitionRuntimeId());
      Object $nonVanillaCustomItemIds = this.getNonVanillaCustomItemIds();
      result = result * 59 + ($nonVanillaCustomItemIds == null ? 43 : $nonVanillaCustomItemIds.hashCode());
      Object $customBlockItemDefinitions = this.getCustomBlockItemDefinitions();
      return result * 59 + ($customBlockItemDefinitions == null ? 43 : $customBlockItemDefinitions.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ItemMappings(cachedJavaMappings="
         + this.getCachedJavaMappings()
         + ", items="
         + Arrays.deepToString(this.getItems())
         + ", lodestoneCompass="
         + this.getLodestoneCompass()
         + ", lightBlocks="
         + this.getLightBlocks()
         + ", creativeItemGroups="
         + this.getCreativeItemGroups()
         + ", creativeItems="
         + this.getCreativeItems()
         + ", itemDefinitions="
         + this.getItemDefinitions()
         + ", componentItemData="
         + this.getComponentItemData()
         + ", storedItems="
         + this.getStoredItems()
         + ", javaOnlyItems="
         + this.getJavaOnlyItems()
         + ", buckets="
         + this.getBuckets()
         + ", boats="
         + this.getBoats()
         + ", customIdMappings="
         + this.getCustomIdMappings()
         + ", zeroBlockDefinitionRuntimeId="
         + Arrays.deepToString(this.getZeroBlockDefinitionRuntimeId())
         + ", nonVanillaCustomItemIds="
         + this.getNonVanillaCustomItemIds()
         + ", customBlockItemDefinitions="
         + this.getCustomBlockItemDefinitions()
         + ")";
   }

   @Generated
   public static class ItemMappingsBuilder {
      @Generated
      private ItemMapping[] items;
      @Generated
      private ItemMapping lodestoneCompass;
      @Generated
      private Int2ObjectMap<ItemMapping> lightBlocks;
      @Generated
      private List<CreativeItemGroup> creativeItemGroups;
      @Generated
      private List<CreativeItemData> creativeItems;
      @Generated
      private Int2ObjectMap<ItemDefinition> itemDefinitions;
      @Generated
      private List<ItemDefinition> componentItemData;
      @Generated
      private StoredItemMappings storedItems;
      @Generated
      private Set<Item> javaOnlyItems;
      @Generated
      private List<ItemDefinition> buckets;
      @Generated
      private List<ItemDefinition> boats;
      @Generated
      private Int2ObjectMap<String> customIdMappings;
      @Generated
      private Integer[] zeroBlockDefinitionRuntimeId;
      @Generated
      private IntSet nonVanillaCustomItemIds;
      @Generated
      private Object2ObjectMap<CustomBlockData, ItemDefinition> customBlockItemDefinitions;

      @Generated
      ItemMappingsBuilder() {
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder items(final ItemMapping[] items) {
         this.items = items;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder lodestoneCompass(final ItemMapping lodestoneCompass) {
         this.lodestoneCompass = lodestoneCompass;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder lightBlocks(final Int2ObjectMap<ItemMapping> lightBlocks) {
         this.lightBlocks = lightBlocks;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder creativeItemGroups(final List<CreativeItemGroup> creativeItemGroups) {
         this.creativeItemGroups = creativeItemGroups;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder creativeItems(final List<CreativeItemData> creativeItems) {
         this.creativeItems = creativeItems;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder itemDefinitions(final Int2ObjectMap<ItemDefinition> itemDefinitions) {
         this.itemDefinitions = itemDefinitions;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder componentItemData(final List<ItemDefinition> componentItemData) {
         this.componentItemData = componentItemData;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder storedItems(final StoredItemMappings storedItems) {
         this.storedItems = storedItems;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder javaOnlyItems(final Set<Item> javaOnlyItems) {
         this.javaOnlyItems = javaOnlyItems;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder buckets(final List<ItemDefinition> buckets) {
         this.buckets = buckets;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder boats(final List<ItemDefinition> boats) {
         this.boats = boats;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder customIdMappings(final Int2ObjectMap<String> customIdMappings) {
         this.customIdMappings = customIdMappings;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder zeroBlockDefinitionRuntimeId(final Integer[] zeroBlockDefinitionRuntimeId) {
         this.zeroBlockDefinitionRuntimeId = zeroBlockDefinitionRuntimeId;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder nonVanillaCustomItemIds(final IntSet nonVanillaCustomItemIds) {
         this.nonVanillaCustomItemIds = nonVanillaCustomItemIds;
         return this;
      }

      @Generated
      public ItemMappings.ItemMappingsBuilder customBlockItemDefinitions(final Object2ObjectMap<CustomBlockData, ItemDefinition> customBlockItemDefinitions) {
         this.customBlockItemDefinitions = customBlockItemDefinitions;
         return this;
      }

      @Generated
      public ItemMappings build() {
         return new ItemMappings(
            this.items,
            this.lodestoneCompass,
            this.lightBlocks,
            this.creativeItemGroups,
            this.creativeItems,
            this.itemDefinitions,
            this.componentItemData,
            this.storedItems,
            this.javaOnlyItems,
            this.buckets,
            this.boats,
            this.customIdMappings,
            this.zeroBlockDefinitionRuntimeId,
            this.nonVanillaCustomItemIds,
            this.customBlockItemDefinitions
         );
      }

      @Generated
      @Override
      public String toString() {
         return "ItemMappings.ItemMappingsBuilder(items="
            + Arrays.deepToString(this.items)
            + ", lodestoneCompass="
            + this.lodestoneCompass
            + ", lightBlocks="
            + this.lightBlocks
            + ", creativeItemGroups="
            + this.creativeItemGroups
            + ", creativeItems="
            + this.creativeItems
            + ", itemDefinitions="
            + this.itemDefinitions
            + ", componentItemData="
            + this.componentItemData
            + ", storedItems="
            + this.storedItems
            + ", javaOnlyItems="
            + this.javaOnlyItems
            + ", buckets="
            + this.buckets
            + ", boats="
            + this.boats
            + ", customIdMappings="
            + this.customIdMappings
            + ", zeroBlockDefinitionRuntimeId="
            + Arrays.deepToString(this.zeroBlockDefinitionRuntimeId)
            + ", nonVanillaCustomItemIds="
            + this.nonVanillaCustomItemIds
            + ", customBlockItemDefinitions="
            + this.customBlockItemDefinitions
            + ")";
      }
   }
}
