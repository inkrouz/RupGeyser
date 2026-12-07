package org.geysermc.geyser.api.item.custom;

import java.util.OptionalInt;
import java.util.Set;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

@Deprecated
public interface CustomItemData {
   String name();

   CustomItemOptions customItemOptions();

   String displayName();

   String icon();

   boolean allowOffhand();

   boolean displayHandheld();

   OptionalInt creativeCategory();

   @Nullable
   String creativeGroup();

   @Deprecated
   int textureSize();

   @Deprecated
   @Nullable
   CustomRenderOffsets renderOffsets();

   Set<String> tags();

   static CustomItemData.Builder builder() {
      return GeyserApi.api().provider(CustomItemData.Builder.class);
   }

   public interface Builder {
      CustomItemData.Builder name(String name);

      CustomItemData.Builder customItemOptions(CustomItemOptions customItemOptions);

      CustomItemData.Builder displayName(String displayName);

      CustomItemData.Builder icon(String icon);

      CustomItemData.Builder allowOffhand(boolean allowOffhand);

      CustomItemData.Builder displayHandheld(boolean displayHandheld);

      CustomItemData.Builder creativeCategory(int creativeCategory);

      CustomItemData.Builder creativeGroup(@Nullable String creativeGroup);

      @Deprecated
      CustomItemData.Builder textureSize(int textureSize);

      @Deprecated
      CustomItemData.Builder renderOffsets(@Nullable CustomRenderOffsets renderOffsets);

      CustomItemData.Builder tags(@Nullable Set<String> tags);

      CustomItemData build();
   }
}
