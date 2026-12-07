package org.geysermc.geyser.registry.type;

import com.google.gson.annotations.SerializedName;
import lombok.Generated;

public class GeyserMappingItem {
   @SerializedName("bedrock_identifier")
   String bedrockIdentifier;
   @SerializedName("bedrock_data")
   int bedrockData;
   Integer firstBlockRuntimeId;
   Integer lastBlockRuntimeId;
   @SerializedName("is_entity_placer")
   boolean entityPlacer = false;
   @SerializedName("fuel_duration")
   int fuelDuration;

   @Generated
   @Override
   public String toString() {
      return "GeyserMappingItem(bedrockIdentifier="
         + this.getBedrockIdentifier()
         + ", bedrockData="
         + this.getBedrockData()
         + ", firstBlockRuntimeId="
         + this.getFirstBlockRuntimeId()
         + ", lastBlockRuntimeId="
         + this.getLastBlockRuntimeId()
         + ", entityPlacer="
         + this.isEntityPlacer()
         + ", fuelDuration="
         + this.getFuelDuration()
         + ")";
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserMappingItem other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getBedrockData() != other.getBedrockData()) {
         return false;
      } else if (this.isEntityPlacer() != other.isEntityPlacer()) {
         return false;
      } else if (this.getFuelDuration() != other.getFuelDuration()) {
         return false;
      } else {
         Object this$firstBlockRuntimeId = this.getFirstBlockRuntimeId();
         Object other$firstBlockRuntimeId = other.getFirstBlockRuntimeId();
         if (this$firstBlockRuntimeId == null ? other$firstBlockRuntimeId == null : this$firstBlockRuntimeId.equals(other$firstBlockRuntimeId)) {
            Object this$lastBlockRuntimeId = this.getLastBlockRuntimeId();
            Object other$lastBlockRuntimeId = other.getLastBlockRuntimeId();
            if (this$lastBlockRuntimeId == null ? other$lastBlockRuntimeId == null : this$lastBlockRuntimeId.equals(other$lastBlockRuntimeId)) {
               Object this$bedrockIdentifier = this.getBedrockIdentifier();
               Object other$bedrockIdentifier = other.getBedrockIdentifier();
               return this$bedrockIdentifier == null ? other$bedrockIdentifier == null : this$bedrockIdentifier.equals(other$bedrockIdentifier);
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
      return other instanceof GeyserMappingItem;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getBedrockData();
      result = result * 59 + (this.isEntityPlacer() ? 79 : 97);
      result = result * 59 + this.getFuelDuration();
      Object $firstBlockRuntimeId = this.getFirstBlockRuntimeId();
      result = result * 59 + ($firstBlockRuntimeId == null ? 43 : $firstBlockRuntimeId.hashCode());
      Object $lastBlockRuntimeId = this.getLastBlockRuntimeId();
      result = result * 59 + ($lastBlockRuntimeId == null ? 43 : $lastBlockRuntimeId.hashCode());
      Object $bedrockIdentifier = this.getBedrockIdentifier();
      return result * 59 + ($bedrockIdentifier == null ? 43 : $bedrockIdentifier.hashCode());
   }

   @Generated
   public String getBedrockIdentifier() {
      return this.bedrockIdentifier;
   }

   @Generated
   public int getBedrockData() {
      return this.bedrockData;
   }

   @Generated
   public Integer getFirstBlockRuntimeId() {
      return this.firstBlockRuntimeId;
   }

   @Generated
   public Integer getLastBlockRuntimeId() {
      return this.lastBlockRuntimeId;
   }

   @Generated
   public boolean isEntityPlacer() {
      return this.entityPlacer;
   }

   @Generated
   public int getFuelDuration() {
      return this.fuelDuration;
   }

   @Generated
   public GeyserMappingItem withBedrockIdentifier(final String bedrockIdentifier) {
      return this.bedrockIdentifier == bedrockIdentifier
         ? this
         : new GeyserMappingItem(bedrockIdentifier, this.bedrockData, this.firstBlockRuntimeId, this.lastBlockRuntimeId, this.entityPlacer, this.fuelDuration);
   }

   @Generated
   public GeyserMappingItem withBedrockData(final int bedrockData) {
      return this.bedrockData == bedrockData
         ? this
         : new GeyserMappingItem(this.bedrockIdentifier, bedrockData, this.firstBlockRuntimeId, this.lastBlockRuntimeId, this.entityPlacer, this.fuelDuration);
   }

   @Generated
   public GeyserMappingItem withFirstBlockRuntimeId(final Integer firstBlockRuntimeId) {
      return this.firstBlockRuntimeId == firstBlockRuntimeId
         ? this
         : new GeyserMappingItem(this.bedrockIdentifier, this.bedrockData, firstBlockRuntimeId, this.lastBlockRuntimeId, this.entityPlacer, this.fuelDuration);
   }

   @Generated
   public GeyserMappingItem withLastBlockRuntimeId(final Integer lastBlockRuntimeId) {
      return this.lastBlockRuntimeId == lastBlockRuntimeId
         ? this
         : new GeyserMappingItem(this.bedrockIdentifier, this.bedrockData, this.firstBlockRuntimeId, lastBlockRuntimeId, this.entityPlacer, this.fuelDuration);
   }

   @Generated
   public GeyserMappingItem withEntityPlacer(final boolean entityPlacer) {
      return this.entityPlacer == entityPlacer
         ? this
         : new GeyserMappingItem(this.bedrockIdentifier, this.bedrockData, this.firstBlockRuntimeId, this.lastBlockRuntimeId, entityPlacer, this.fuelDuration);
   }

   @Generated
   public GeyserMappingItem withFuelDuration(final int fuelDuration) {
      return this.fuelDuration == fuelDuration
         ? this
         : new GeyserMappingItem(this.bedrockIdentifier, this.bedrockData, this.firstBlockRuntimeId, this.lastBlockRuntimeId, this.entityPlacer, fuelDuration);
   }

   @Generated
   public GeyserMappingItem() {
   }

   @Generated
   public GeyserMappingItem(
      final String bedrockIdentifier,
      final int bedrockData,
      final Integer firstBlockRuntimeId,
      final Integer lastBlockRuntimeId,
      final boolean entityPlacer,
      final int fuelDuration
   ) {
      this.bedrockIdentifier = bedrockIdentifier;
      this.bedrockData = bedrockData;
      this.firstBlockRuntimeId = firstBlockRuntimeId;
      this.lastBlockRuntimeId = lastBlockRuntimeId;
      this.entityPlacer = entityPlacer;
      this.fuelDuration = fuelDuration;
   }
}
