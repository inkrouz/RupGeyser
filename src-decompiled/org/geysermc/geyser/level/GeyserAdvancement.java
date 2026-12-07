package org.geysermc.geyser.level;

import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.session.cache.AdvancementsCache;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement.DisplayData.AdvancementType;

public class GeyserAdvancement {
   private final Advancement advancement;
   private String rootId = null;

   public static GeyserAdvancement from(Advancement advancement) {
      return new GeyserAdvancement(advancement);
   }

   private GeyserAdvancement(Advancement advancement) {
      this.advancement = advancement;
   }

   @NonNull
   public String getId() {
      return this.advancement.getId();
   }

   @NonNull
   public List<List<String>> getRequirements() {
      return this.advancement.getRequirements();
   }

   public String getParentId() {
      return this.advancement.getParentId();
   }

   public DisplayData getDisplayData() {
      return this.advancement.getDisplayData();
   }

   public String getDisplayColor() {
      DisplayData displayData = this.getDisplayData();
      return displayData != null && displayData.getAdvancementType() == AdvancementType.CHALLENGE ? "§d" : "§a";
   }

   @NonNull
   public String getRootId(AdvancementsCache advancementsCache) {
      if (this.rootId == null) {
         if (this.advancement.getParentId() == null) {
            this.rootId = this.advancement.getId();
         } else {
            GeyserAdvancement parent = advancementsCache.getStoredAdvancements().get(this.advancement.getParentId());
            if (parent == null) {
               this.rootId = this.advancement.getId();
            } else if (parent.getParentId() == null) {
               this.rootId = parent.getId();
            } else {
               this.rootId = parent.getRootId(advancementsCache);
            }
         }
      }

      return this.rootId;
   }
}
