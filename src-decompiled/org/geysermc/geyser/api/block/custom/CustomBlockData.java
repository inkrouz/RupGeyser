package org.geysermc.geyser.api.block.custom;

import java.util.List;
import java.util.Map;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.property.CustomBlockProperty;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.jspecify.annotations.Nullable;

public interface CustomBlockData {
   String name();

   String identifier();

   boolean includedInCreativeInventory();

   @Nullable
   CreativeCategory creativeCategory();

   @Nullable
   String creativeGroup();

   @Nullable
   CustomBlockComponents components();

   Map<String, CustomBlockProperty<?>> properties();

   List<CustomBlockPermutation> permutations();

   CustomBlockState defaultBlockState();

   CustomBlockState.Builder blockStateBuilder();

   static CustomBlockData.Builder builder() {
      return GeyserApi.api().provider(CustomBlockData.Builder.class);
   }

   public interface Builder {
      CustomBlockData.Builder name(String name);

      CustomBlockData.Builder includedInCreativeInventory(boolean includedInCreativeInventory);

      CustomBlockData.Builder creativeCategory(@Nullable CreativeCategory creativeCategory);

      CustomBlockData.Builder creativeGroup(@Nullable String creativeGroup);

      CustomBlockData.Builder components(CustomBlockComponents components);

      CustomBlockData.Builder booleanProperty(String propertyName);

      CustomBlockData.Builder intProperty(String propertyName, List<Integer> values);

      CustomBlockData.Builder stringProperty(String propertyName, List<String> values);

      CustomBlockData.Builder permutations(List<CustomBlockPermutation> permutations);

      CustomBlockData build();
   }
}
