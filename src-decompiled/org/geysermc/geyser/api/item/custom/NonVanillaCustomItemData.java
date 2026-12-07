package org.geysermc.geyser.api.item.custom;

import java.util.Set;
import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

@Deprecated
public interface NonVanillaCustomItemData extends CustomItemData {
   String identifier();

   @NonNegative
   int javaId();

   @NonNegative
   int stackSize();

   int maxDamage();

   int attackDamage();

   @Nullable
   String toolType();

   @Deprecated(
      forRemoval = true
   )
   @Nullable
   String toolTier();

   @Nullable
   String armorType();

   int protectionValue();

   @Nullable
   String translationString();

   @Deprecated(
      forRemoval = true
   )
   @Nullable
   Set<String> repairMaterials();

   boolean isHat();

   boolean isFoil();

   boolean isEdible();

   boolean canAlwaysEat();

   boolean isChargeable();

   @Deprecated
   default boolean isTool() {
      return this.displayHandheld();
   }

   String block();

   static NonVanillaCustomItemData.Builder builder() {
      return GeyserApi.api().provider(NonVanillaCustomItemData.Builder.class);
   }

   public interface Builder extends CustomItemData.Builder {
      NonVanillaCustomItemData.Builder name(String name);

      NonVanillaCustomItemData.Builder identifier(String identifier);

      NonVanillaCustomItemData.Builder javaId(@NonNegative int javaId);

      NonVanillaCustomItemData.Builder stackSize(@NonNegative int stackSize);

      NonVanillaCustomItemData.Builder maxDamage(int maxDamage);

      NonVanillaCustomItemData.Builder attackDamage(int attackDamage);

      NonVanillaCustomItemData.Builder toolType(@Nullable String toolType);

      NonVanillaCustomItemData.Builder toolTier(@Nullable String toolTier);

      NonVanillaCustomItemData.Builder armorType(@Nullable String armorType);

      NonVanillaCustomItemData.Builder protectionValue(int protectionValue);

      NonVanillaCustomItemData.Builder translationString(@Nullable String translationString);

      NonVanillaCustomItemData.Builder repairMaterials(@Nullable Set<String> repairMaterials);

      NonVanillaCustomItemData.Builder hat(boolean isHat);

      NonVanillaCustomItemData.Builder foil(boolean isFoil);

      NonVanillaCustomItemData.Builder edible(boolean isEdible);

      NonVanillaCustomItemData.Builder canAlwaysEat(boolean canAlwaysEat);

      NonVanillaCustomItemData.Builder chargeable(boolean isChargeable);

      NonVanillaCustomItemData.Builder block(String block);

      @Deprecated
      default NonVanillaCustomItemData.Builder tool(boolean isTool) {
         return this.displayHandheld(isTool);
      }

      NonVanillaCustomItemData.Builder creativeCategory(int creativeCategory);

      NonVanillaCustomItemData.Builder creativeGroup(@Nullable String creativeGroup);

      NonVanillaCustomItemData.Builder customItemOptions(CustomItemOptions customItemOptions);

      NonVanillaCustomItemData.Builder displayName(String displayName);

      NonVanillaCustomItemData.Builder icon(String icon);

      NonVanillaCustomItemData.Builder allowOffhand(boolean allowOffhand);

      NonVanillaCustomItemData.Builder displayHandheld(boolean displayHandheld);

      @Deprecated
      NonVanillaCustomItemData.Builder textureSize(int textureSize);

      @Deprecated
      NonVanillaCustomItemData.Builder renderOffsets(@Nullable CustomRenderOffsets renderOffsets);

      NonVanillaCustomItemData.Builder tags(@Nullable Set<String> tags);

      NonVanillaCustomItemData build();
   }
}
