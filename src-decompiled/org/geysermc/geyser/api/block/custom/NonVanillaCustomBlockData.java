package org.geysermc.geyser.api.block.custom;

import java.util.List;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.jspecify.annotations.Nullable;

public interface NonVanillaCustomBlockData extends CustomBlockData {
   String namespace();

   static NonVanillaCustomBlockData.Builder builder() {
      return GeyserApi.api().provider(NonVanillaCustomBlockData.Builder.class);
   }

   public interface Builder extends CustomBlockData.Builder {
      NonVanillaCustomBlockData.Builder namespace(String namespace);

      NonVanillaCustomBlockData.Builder name(String name);

      NonVanillaCustomBlockData.Builder includedInCreativeInventory(boolean includedInCreativeInventory);

      NonVanillaCustomBlockData.Builder creativeCategory(@Nullable CreativeCategory creativeCategory);

      NonVanillaCustomBlockData.Builder creativeGroup(@Nullable String creativeGroup);

      NonVanillaCustomBlockData.Builder components(CustomBlockComponents components);

      NonVanillaCustomBlockData.Builder booleanProperty(String propertyName);

      NonVanillaCustomBlockData.Builder intProperty(String propertyName, List<Integer> values);

      NonVanillaCustomBlockData.Builder stringProperty(String propertyName, List<String> values);

      NonVanillaCustomBlockData.Builder permutations(List<CustomBlockPermutation> permutations);

      NonVanillaCustomBlockData build();
   }
}
