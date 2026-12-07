package org.geysermc.geyser.api.item.custom.v2;

import java.util.Set;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.api.util.Identifier;
import org.jspecify.annotations.Nullable;

public interface CustomItemBedrockOptions {
   @Nullable
   String icon();

   boolean allowOffhand();

   boolean displayHandheld();

   int protectionValue();

   CreativeCategory creativeCategory();

   @Nullable
   String creativeGroup();

   Set<Identifier> tags();

   static CustomItemBedrockOptions.Builder builder() {
      return GeyserApi.api().provider(CustomItemBedrockOptions.Builder.class);
   }

   public interface Builder {
      @This
      CustomItemBedrockOptions.Builder icon(@Nullable String icon);

      @This
      CustomItemBedrockOptions.Builder allowOffhand(boolean allowOffhand);

      @This
      CustomItemBedrockOptions.Builder displayHandheld(boolean displayHandheld);

      @This
      CustomItemBedrockOptions.Builder protectionValue(int protectionValue);

      @This
      CustomItemBedrockOptions.Builder creativeCategory(CreativeCategory creativeCategory);

      @This
      CustomItemBedrockOptions.Builder creativeGroup(@Nullable String creativeGroup);

      @This
      CustomItemBedrockOptions.Builder tag(Identifier tag);

      @This
      CustomItemBedrockOptions.Builder tags(@Nullable Set<Identifier> tags);

      CustomItemBedrockOptions build();
   }
}
