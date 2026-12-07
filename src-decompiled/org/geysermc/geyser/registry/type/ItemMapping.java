package org.geysermc.geyser.registry.type;

import com.google.common.collect.SortedSetMultimap;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.geysermc.geyser.item.GeyserCustomMappingData;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;

public final class ItemMapping {
   public static final ItemMapping AIR = new ItemMapping("minecraft:air", ItemDefinition.AIR, 0, null, null, null, false, Items.AIR);
   private final String bedrockIdentifier;
   private final ItemDefinition bedrockDefinition;
   private final int bedrockData;
   private final BlockDefinition bedrockBlockDefinition;
   private final String translationString;
   @Nullable
   private final SortedSetMultimap<Key, GeyserCustomMappingData> customItemDefinitions;
   private final boolean containsV1Mappings;
   @NonNull
   private final Item javaItem;

   public boolean isBlock() {
      return this.bedrockBlockDefinition != null;
   }

   public boolean hasTranslation() {
      return this.translationString != null;
   }

   @Generated
   private static boolean $default$containsV1Mappings() {
      return false;
   }

   @Generated
   ItemMapping(
      final String bedrockIdentifier,
      final ItemDefinition bedrockDefinition,
      final int bedrockData,
      final BlockDefinition bedrockBlockDefinition,
      final String translationString,
      @Nullable final SortedSetMultimap<Key, GeyserCustomMappingData> customItemDefinitions,
      final boolean containsV1Mappings,
      @NonNull final Item javaItem
   ) {
      if (javaItem == null) {
         throw new NullPointerException("javaItem is marked non-null but is null");
      } else {
         this.bedrockIdentifier = bedrockIdentifier;
         this.bedrockDefinition = bedrockDefinition;
         this.bedrockData = bedrockData;
         this.bedrockBlockDefinition = bedrockBlockDefinition;
         this.translationString = translationString;
         this.customItemDefinitions = customItemDefinitions;
         this.containsV1Mappings = containsV1Mappings;
         this.javaItem = javaItem;
      }
   }

   @Generated
   public static ItemMapping.ItemMappingBuilder builder() {
      return new ItemMapping.ItemMappingBuilder();
   }

   @Generated
   public String getBedrockIdentifier() {
      return this.bedrockIdentifier;
   }

   @Generated
   public ItemDefinition getBedrockDefinition() {
      return this.bedrockDefinition;
   }

   @Generated
   public int getBedrockData() {
      return this.bedrockData;
   }

   @Generated
   public BlockDefinition getBedrockBlockDefinition() {
      return this.bedrockBlockDefinition;
   }

   @Generated
   public String getTranslationString() {
      return this.translationString;
   }

   @Generated
   @Nullable
   public SortedSetMultimap<Key, GeyserCustomMappingData> getCustomItemDefinitions() {
      return this.customItemDefinitions;
   }

   @Generated
   public boolean isContainsV1Mappings() {
      return this.containsV1Mappings;
   }

   @Generated
   @NonNull
   public Item getJavaItem() {
      return this.javaItem;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ItemMapping other)) {
         return false;
      } else if (this.getBedrockData() != other.getBedrockData()) {
         return false;
      } else if (this.isContainsV1Mappings() != other.isContainsV1Mappings()) {
         return false;
      } else {
         Object this$bedrockIdentifier = this.getBedrockIdentifier();
         Object other$bedrockIdentifier = other.getBedrockIdentifier();
         if (this$bedrockIdentifier == null ? other$bedrockIdentifier == null : this$bedrockIdentifier.equals(other$bedrockIdentifier)) {
            Object this$bedrockDefinition = this.getBedrockDefinition();
            Object other$bedrockDefinition = other.getBedrockDefinition();
            if (this$bedrockDefinition == null ? other$bedrockDefinition == null : this$bedrockDefinition.equals(other$bedrockDefinition)) {
               Object this$bedrockBlockDefinition = this.getBedrockBlockDefinition();
               Object other$bedrockBlockDefinition = other.getBedrockBlockDefinition();
               if (this$bedrockBlockDefinition == null
                  ? other$bedrockBlockDefinition == null
                  : this$bedrockBlockDefinition.equals(other$bedrockBlockDefinition)) {
                  Object this$translationString = this.getTranslationString();
                  Object other$translationString = other.getTranslationString();
                  if (this$translationString == null ? other$translationString == null : this$translationString.equals(other$translationString)) {
                     Object this$customItemDefinitions = this.getCustomItemDefinitions();
                     Object other$customItemDefinitions = other.getCustomItemDefinitions();
                     if (this$customItemDefinitions == null
                        ? other$customItemDefinitions == null
                        : this$customItemDefinitions.equals(other$customItemDefinitions)) {
                        Object this$javaItem = this.getJavaItem();
                        Object other$javaItem = other.getJavaItem();
                        return this$javaItem == null ? other$javaItem == null : this$javaItem.equals(other$javaItem);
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
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getBedrockData();
      result = result * 59 + (this.isContainsV1Mappings() ? 79 : 97);
      Object $bedrockIdentifier = this.getBedrockIdentifier();
      result = result * 59 + ($bedrockIdentifier == null ? 43 : $bedrockIdentifier.hashCode());
      Object $bedrockDefinition = this.getBedrockDefinition();
      result = result * 59 + ($bedrockDefinition == null ? 43 : $bedrockDefinition.hashCode());
      Object $bedrockBlockDefinition = this.getBedrockBlockDefinition();
      result = result * 59 + ($bedrockBlockDefinition == null ? 43 : $bedrockBlockDefinition.hashCode());
      Object $translationString = this.getTranslationString();
      result = result * 59 + ($translationString == null ? 43 : $translationString.hashCode());
      Object $customItemDefinitions = this.getCustomItemDefinitions();
      result = result * 59 + ($customItemDefinitions == null ? 43 : $customItemDefinitions.hashCode());
      Object $javaItem = this.getJavaItem();
      return result * 59 + ($javaItem == null ? 43 : $javaItem.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "ItemMapping(bedrockIdentifier="
         + this.getBedrockIdentifier()
         + ", bedrockDefinition="
         + this.getBedrockDefinition()
         + ", bedrockData="
         + this.getBedrockData()
         + ", bedrockBlockDefinition="
         + this.getBedrockBlockDefinition()
         + ", translationString="
         + this.getTranslationString()
         + ", customItemDefinitions="
         + this.getCustomItemDefinitions()
         + ", containsV1Mappings="
         + this.isContainsV1Mappings()
         + ", javaItem="
         + this.getJavaItem()
         + ")";
   }

   @Generated
   public static class ItemMappingBuilder {
      @Generated
      private String bedrockIdentifier;
      @Generated
      private ItemDefinition bedrockDefinition;
      @Generated
      private int bedrockData;
      @Generated
      private BlockDefinition bedrockBlockDefinition;
      @Generated
      private String translationString;
      @Generated
      private SortedSetMultimap<Key, GeyserCustomMappingData> customItemDefinitions;
      @Generated
      private boolean containsV1Mappings$set;
      @Generated
      private boolean containsV1Mappings$value;
      @Generated
      private Item javaItem;

      @Generated
      ItemMappingBuilder() {
      }

      @Generated
      public ItemMapping.ItemMappingBuilder bedrockIdentifier(final String bedrockIdentifier) {
         this.bedrockIdentifier = bedrockIdentifier;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder bedrockDefinition(final ItemDefinition bedrockDefinition) {
         this.bedrockDefinition = bedrockDefinition;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder bedrockData(final int bedrockData) {
         this.bedrockData = bedrockData;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder bedrockBlockDefinition(final BlockDefinition bedrockBlockDefinition) {
         this.bedrockBlockDefinition = bedrockBlockDefinition;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder translationString(final String translationString) {
         this.translationString = translationString;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder customItemDefinitions(@Nullable final SortedSetMultimap<Key, GeyserCustomMappingData> customItemDefinitions) {
         this.customItemDefinitions = customItemDefinitions;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder containsV1Mappings(final boolean containsV1Mappings) {
         this.containsV1Mappings$value = containsV1Mappings;
         this.containsV1Mappings$set = true;
         return this;
      }

      @Generated
      public ItemMapping.ItemMappingBuilder javaItem(@NonNull final Item javaItem) {
         if (javaItem == null) {
            throw new NullPointerException("javaItem is marked non-null but is null");
         } else {
            this.javaItem = javaItem;
            return this;
         }
      }

      @Generated
      public ItemMapping build() {
         boolean containsV1Mappings$value = this.containsV1Mappings$value;
         if (!this.containsV1Mappings$set) {
            containsV1Mappings$value = ItemMapping.$default$containsV1Mappings();
         }

         return new ItemMapping(
            this.bedrockIdentifier,
            this.bedrockDefinition,
            this.bedrockData,
            this.bedrockBlockDefinition,
            this.translationString,
            this.customItemDefinitions,
            containsV1Mappings$value,
            this.javaItem
         );
      }

      @Generated
      @Override
      public String toString() {
         return "ItemMapping.ItemMappingBuilder(bedrockIdentifier="
            + this.bedrockIdentifier
            + ", bedrockDefinition="
            + this.bedrockDefinition
            + ", bedrockData="
            + this.bedrockData
            + ", bedrockBlockDefinition="
            + this.bedrockBlockDefinition
            + ", translationString="
            + this.translationString
            + ", customItemDefinitions="
            + this.customItemDefinitions
            + ", containsV1Mappings$value="
            + this.containsV1Mappings$value
            + ", javaItem="
            + this.javaItem
            + ")";
      }
   }
}
