package org.geysermc.geyser.registry.type;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import lombok.Generated;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockPermutation;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.component.BoxComponent;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.component.TransformationComponent;
import org.geysermc.geyser.level.block.GeyserCustomBlockComponents;
import org.geysermc.geyser.level.block.GeyserCustomBlockData;
import org.geysermc.geyser.level.block.GeyserGeometryComponent;
import org.geysermc.geyser.level.block.GeyserMaterialInstance;

public class CustomSkull {
   private final String skinHash;
   private CustomBlockData customBlockData;
   private static final String BITS_A_PROPERTY = "geyser_skull:bits_a";
   private static final String BITS_B_PROPERTY = "geyser_skull:bits_b";
   private static final int[] ROTATIONS = new int[]{0, -90, 180, 90};
   private static final BoxComponent FLOOR_BOX = new BoxComponent(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F);
   private static final BoxComponent WALL_BOX = new BoxComponent(-4.0F, 4.0F, 0.0F, 8.0F, 8.0F, 8.0F);

   public CustomSkull(String skinHash) {
      this.skinHash = skinHash;
      CustomBlockComponents components = new GeyserCustomBlockComponents.Builder()
         .destructibleByMining(1.5F)
         .materialInstance(
            "*",
            new GeyserMaterialInstance.Builder()
               .texture("geyser." + skinHash + "_player_skin")
               .renderMethod("alpha_test")
               .faceDimming(true)
               .ambientOcclusionExponent(1.0F)
               .build()
         )
         .lightDampening(0)
         .placeAir(true)
         .build();
      List<CustomBlockPermutation> permutations = new ArrayList<>();
      this.addDefaultPermutation(permutations);
      this.addFloorPermutations(permutations);
      this.addWallPermutations(permutations);
      this.customBlockData = new GeyserCustomBlockData.Builder()
         .name("player_skull_" + skinHash)
         .components(components)
         .intProperty("geyser_skull:bits_a", IntStream.rangeClosed(0, 6).boxed().toList())
         .intProperty("geyser_skull:bits_b", IntStream.rangeClosed(0, 2).boxed().toList())
         .permutations(permutations)
         .build();
   }

   public CustomBlockState getWallBlockState(int wallDirection) {
      int var2 = switch (wallDirection) {
         case 0 -> 2;
         case 90 -> 3;
         case 180 -> 0;
         case 270 -> 1;
         default -> throw new IllegalArgumentException("Unknown skull wall direction: " + wallDirection);
      };
      return this.customBlockData.blockStateBuilder().intProperty("geyser_skull:bits_a", var2 + 1).intProperty("geyser_skull:bits_b", 0).build();
   }

   public CustomBlockState getFloorBlockState(int floorRotation) {
      return this.customBlockData
         .blockStateBuilder()
         .intProperty("geyser_skull:bits_a", (5 + floorRotation) % 7)
         .intProperty("geyser_skull:bits_b", (5 + floorRotation) / 7)
         .build();
   }

   private void addDefaultPermutation(List<CustomBlockPermutation> permutations) {
      CustomBlockComponents components = new GeyserCustomBlockComponents.Builder()
         .geometry(new GeyserGeometryComponent.Builder().identifier("geometry.geyser.player_skull_hand").build())
         .transformation(new TransformationComponent(0, 180, 0))
         .build();
      String condition = String.format("query.block_property('%s') == 0 && query.block_property('%s') == 0", "geyser_skull:bits_a", "geyser_skull:bits_b");
      permutations.add(new CustomBlockPermutation(components, condition));
   }

   private void addFloorPermutations(List<CustomBlockPermutation> permutations) {
      String[] quadrantNames = new String[]{"a", "b", "c", "d"};

      for (int quadrant = 0; quadrant < 4; quadrant++) {
         for (int i = 0; i < 4; i++) {
            int floorRotation = 4 * quadrant + i;
            CustomBlockComponents components = new GeyserCustomBlockComponents.Builder()
               .selectionBox(FLOOR_BOX)
               .collisionBox(FLOOR_BOX)
               .geometry(new GeyserGeometryComponent.Builder().identifier("geometry.geyser.player_skull_floor_" + quadrantNames[i]).build())
               .transformation(new TransformationComponent(0, ROTATIONS[quadrant], 0))
               .build();
            int bitsA = (5 + floorRotation) % 7;
            int bitsB = (5 + floorRotation) / 7;
            String condition = String.format(
               "query.block_property('%s') == %d && query.block_property('%s') == %d", "geyser_skull:bits_a", bitsA, "geyser_skull:bits_b", bitsB
            );
            permutations.add(new CustomBlockPermutation(components, condition));
         }
      }
   }

   private void addWallPermutations(List<CustomBlockPermutation> permutations) {
      for (int i = 0; i < 4; i++) {
         CustomBlockComponents components = new GeyserCustomBlockComponents.Builder()
            .selectionBox(WALL_BOX)
            .collisionBox(WALL_BOX)
            .geometry(new GeyserGeometryComponent.Builder().identifier("geometry.geyser.player_skull_wall").build())
            .transformation(new TransformationComponent(0, ROTATIONS[i], 0))
            .build();
         String condition = String.format(
            "query.block_property('%s') == %d && query.block_property('%s') == %d", "geyser_skull:bits_a", i + 1, "geyser_skull:bits_b", 0
         );
         permutations.add(new CustomBlockPermutation(components, condition));
      }
   }

   @Generated
   public String getSkinHash() {
      return this.skinHash;
   }

   @Generated
   public CustomBlockData getCustomBlockData() {
      return this.customBlockData;
   }

   @Generated
   public void setCustomBlockData(final CustomBlockData customBlockData) {
      this.customBlockData = customBlockData;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof CustomSkull other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$skinHash = this.getSkinHash();
         Object other$skinHash = other.getSkinHash();
         if (this$skinHash == null ? other$skinHash == null : this$skinHash.equals(other$skinHash)) {
            Object this$customBlockData = this.getCustomBlockData();
            Object other$customBlockData = other.getCustomBlockData();
            return this$customBlockData == null ? other$customBlockData == null : this$customBlockData.equals(other$customBlockData);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof CustomSkull;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $skinHash = this.getSkinHash();
      result = result * 59 + ($skinHash == null ? 43 : $skinHash.hashCode());
      Object $customBlockData = this.getCustomBlockData();
      return result * 59 + ($customBlockData == null ? 43 : $customBlockData.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "CustomSkull(skinHash=" + this.getSkinHash() + ", customBlockData=" + this.getCustomBlockData() + ")";
   }
}
