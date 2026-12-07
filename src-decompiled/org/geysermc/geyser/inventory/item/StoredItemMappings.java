package org.geysermc.geyser.inventory.item;

import java.util.Map;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.registry.type.ItemMapping;

public class StoredItemMappings {
   private final ItemMapping barrier;
   private final ItemMapping compass;
   private final ItemMapping glassBottle;
   private final ItemMapping milkBucket;
   private final ItemMapping powderSnowBucket;
   private final ItemMapping totem;
   private final ItemMapping upgradeTemplate;
   private final ItemMapping wheat;
   private final ItemMapping writableBook;
   private final ItemMapping writtenBook;

   public StoredItemMappings(Map<Item, ItemMapping> itemMappings) {
      this.barrier = this.load(itemMappings, Items.BARRIER);
      this.compass = this.load(itemMappings, Items.COMPASS);
      this.glassBottle = this.load(itemMappings, Items.GLASS_BOTTLE);
      this.milkBucket = this.load(itemMappings, Items.MILK_BUCKET);
      this.powderSnowBucket = this.load(itemMappings, Items.POWDER_SNOW_BUCKET);
      this.totem = this.load(itemMappings, Items.TOTEM_OF_UNDYING);
      this.upgradeTemplate = this.load(itemMappings, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
      this.wheat = this.load(itemMappings, Items.WHEAT);
      this.writableBook = this.load(itemMappings, Items.WRITABLE_BOOK);
      this.writtenBook = this.load(itemMappings, Items.WRITTEN_BOOK);
   }

   @NonNull
   private ItemMapping load(Map<Item, ItemMapping> itemMappings, Item item) {
      ItemMapping mapping = itemMappings.get(item);
      if (mapping == null) {
         throw new RuntimeException("Could not find item " + item.javaIdentifier());
      } else {
         return mapping;
      }
   }

   @Generated
   public ItemMapping barrier() {
      return this.barrier;
   }

   @Generated
   public ItemMapping compass() {
      return this.compass;
   }

   @Generated
   public ItemMapping glassBottle() {
      return this.glassBottle;
   }

   @Generated
   public ItemMapping milkBucket() {
      return this.milkBucket;
   }

   @Generated
   public ItemMapping powderSnowBucket() {
      return this.powderSnowBucket;
   }

   @Generated
   public ItemMapping totem() {
      return this.totem;
   }

   @Generated
   public ItemMapping upgradeTemplate() {
      return this.upgradeTemplate;
   }

   @Generated
   public ItemMapping wheat() {
      return this.wheat;
   }

   @Generated
   public ItemMapping writableBook() {
      return this.writableBook;
   }

   @Generated
   public ItemMapping writtenBook() {
      return this.writtenBook;
   }
}
