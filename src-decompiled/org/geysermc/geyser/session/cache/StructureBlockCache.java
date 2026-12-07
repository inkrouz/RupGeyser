package org.geysermc.geyser.session.cache;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;

public final class StructureBlockCache {
   @Nullable
   private String currentStructureName;
   @Nullable
   private Vector3i bedrockOffset;
   @Nullable
   private Vector3i currentStructureBlock;

   public void clear() {
      this.currentStructureName = null;
      this.currentStructureBlock = null;
      this.bedrockOffset = null;
   }

   @Generated
   public void setCurrentStructureName(@Nullable final String currentStructureName) {
      this.currentStructureName = currentStructureName;
   }

   @Generated
   public void setBedrockOffset(@Nullable final Vector3i bedrockOffset) {
      this.bedrockOffset = bedrockOffset;
   }

   @Generated
   public void setCurrentStructureBlock(@Nullable final Vector3i currentStructureBlock) {
      this.currentStructureBlock = currentStructureBlock;
   }

   @Generated
   @Nullable
   public String getCurrentStructureName() {
      return this.currentStructureName;
   }

   @Generated
   @Nullable
   public Vector3i getBedrockOffset() {
      return this.bedrockOffset;
   }

   @Generated
   @Nullable
   public Vector3i getCurrentStructureBlock() {
      return this.currentStructureBlock;
   }
}
