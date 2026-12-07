package org.geysermc.geyser.registry.type;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.common.DefinitionRegistry;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;

public final class BlockMappings implements DefinitionRegistry<BlockDefinition> {
   private final GeyserBedrockBlock bedrockAir;
   private final BlockDefinition bedrockWater;
   private final BlockDefinition bedrockMovingBlock;
   private final GeyserBedrockBlock[] javaToBedrockBlocks;
   private final GeyserBedrockBlock[] javaToVanillaBedrockBlocks;
   private final Int2ObjectMap<String> javaToBedrockIdentifiers;
   private final Map<NbtMap, GeyserBedrockBlock> stateDefinitionMap;
   private final GeyserBedrockBlock[] bedrockRuntimeMap;
   private final int[] remappedVanillaIds;
   private final BlockDefinition commandBlock;
   private final BlockDefinition mobSpawnerBlock;
   private final BlockDefinition netherPortalBlock;
   private final IntArrayList collisionIgnoredBlocks;
   private final Map<NbtMap, BlockDefinition> itemFrames;
   private final Map<Block, NbtMap> flowerPotBlocks;
   private final Set<BlockDefinition> jigsawStates;
   private final Map<String, BlockDefinition> structureBlockStates;
   private final List<BlockPropertyData> blockProperties;
   private final Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> customBlockStateDefinitions;
   private final Int2ObjectMap<GeyserBedrockBlock> extendedCollisionBoxes;

   public int getBedrockBlockId(int javaState) {
      return this.getBedrockBlock(javaState).getRuntimeId();
   }

   public GeyserBedrockBlock getBedrockBlock(int javaState) {
      return javaState >= 0 && javaState < this.javaToBedrockBlocks.length ? this.javaToBedrockBlocks[javaState] : this.bedrockAir;
   }

   public GeyserBedrockBlock getBedrockBlock(BlockState javaState) {
      return this.getBedrockBlock(javaState.javaId());
   }

   public GeyserBedrockBlock getVanillaBedrockBlock(BlockState javaState) {
      return this.getVanillaBedrockBlock(javaState.javaId());
   }

   public GeyserBedrockBlock getVanillaBedrockBlock(int javaState) {
      return javaState >= 0 && javaState < this.javaToVanillaBedrockBlocks.length ? this.javaToVanillaBedrockBlocks[javaState] : this.bedrockAir;
   }

   public BlockDefinition getItemFrame(NbtMap tag) {
      return this.itemFrames.get(tag);
   }

   public boolean isItemFrame(BlockDefinition definition) {
      return definition instanceof GeyserBedrockBlock def ? this.itemFrames.containsKey(def.getState()) : false;
   }

   public BlockDefinition getStructureBlockFromMode(String mode) {
      return this.structureBlockStates.get(mode);
   }

   @Nullable
   public GeyserBedrockBlock getDefinition(int bedrockId) {
      return bedrockId >= 0 && bedrockId < this.bedrockRuntimeMap.length ? this.bedrockRuntimeMap[bedrockId] : null;
   }

   @Nullable
   public GeyserBedrockBlock getDefinition(NbtMap tag) {
      return tag == null ? null : this.stateDefinitionMap.get(tag);
   }

   public boolean isRegistered(BlockDefinition bedrockBlock) {
      return this.getDefinition(bedrockBlock.getRuntimeId()) == bedrockBlock;
   }

   @Generated
   BlockMappings(
      final GeyserBedrockBlock bedrockAir,
      final BlockDefinition bedrockWater,
      final BlockDefinition bedrockMovingBlock,
      final GeyserBedrockBlock[] javaToBedrockBlocks,
      final GeyserBedrockBlock[] javaToVanillaBedrockBlocks,
      final Int2ObjectMap<String> javaToBedrockIdentifiers,
      final Map<NbtMap, GeyserBedrockBlock> stateDefinitionMap,
      final GeyserBedrockBlock[] bedrockRuntimeMap,
      final int[] remappedVanillaIds,
      final BlockDefinition commandBlock,
      final BlockDefinition mobSpawnerBlock,
      final BlockDefinition netherPortalBlock,
      final IntArrayList collisionIgnoredBlocks,
      final Map<NbtMap, BlockDefinition> itemFrames,
      final Map<Block, NbtMap> flowerPotBlocks,
      final Set<BlockDefinition> jigsawStates,
      final Map<String, BlockDefinition> structureBlockStates,
      final List<BlockPropertyData> blockProperties,
      final Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> customBlockStateDefinitions,
      final Int2ObjectMap<GeyserBedrockBlock> extendedCollisionBoxes
   ) {
      this.bedrockAir = bedrockAir;
      this.bedrockWater = bedrockWater;
      this.bedrockMovingBlock = bedrockMovingBlock;
      this.javaToBedrockBlocks = javaToBedrockBlocks;
      this.javaToVanillaBedrockBlocks = javaToVanillaBedrockBlocks;
      this.javaToBedrockIdentifiers = javaToBedrockIdentifiers;
      this.stateDefinitionMap = stateDefinitionMap;
      this.bedrockRuntimeMap = bedrockRuntimeMap;
      this.remappedVanillaIds = remappedVanillaIds;
      this.commandBlock = commandBlock;
      this.mobSpawnerBlock = mobSpawnerBlock;
      this.netherPortalBlock = netherPortalBlock;
      this.collisionIgnoredBlocks = collisionIgnoredBlocks;
      this.itemFrames = itemFrames;
      this.flowerPotBlocks = flowerPotBlocks;
      this.jigsawStates = jigsawStates;
      this.structureBlockStates = structureBlockStates;
      this.blockProperties = blockProperties;
      this.customBlockStateDefinitions = customBlockStateDefinitions;
      this.extendedCollisionBoxes = extendedCollisionBoxes;
   }

   @Generated
   public static BlockMappings.BlockMappingsBuilder builder() {
      return new BlockMappings.BlockMappingsBuilder();
   }

   @Generated
   public GeyserBedrockBlock getBedrockAir() {
      return this.bedrockAir;
   }

   @Generated
   public BlockDefinition getBedrockWater() {
      return this.bedrockWater;
   }

   @Generated
   public BlockDefinition getBedrockMovingBlock() {
      return this.bedrockMovingBlock;
   }

   @Generated
   public GeyserBedrockBlock[] getJavaToBedrockBlocks() {
      return this.javaToBedrockBlocks;
   }

   @Generated
   public GeyserBedrockBlock[] getJavaToVanillaBedrockBlocks() {
      return this.javaToVanillaBedrockBlocks;
   }

   @Generated
   public Int2ObjectMap<String> getJavaToBedrockIdentifiers() {
      return this.javaToBedrockIdentifiers;
   }

   @Generated
   public Map<NbtMap, GeyserBedrockBlock> getStateDefinitionMap() {
      return this.stateDefinitionMap;
   }

   @Generated
   public GeyserBedrockBlock[] getBedrockRuntimeMap() {
      return this.bedrockRuntimeMap;
   }

   @Generated
   public int[] getRemappedVanillaIds() {
      return this.remappedVanillaIds;
   }

   @Generated
   public BlockDefinition getCommandBlock() {
      return this.commandBlock;
   }

   @Generated
   public BlockDefinition getMobSpawnerBlock() {
      return this.mobSpawnerBlock;
   }

   @Generated
   public BlockDefinition getNetherPortalBlock() {
      return this.netherPortalBlock;
   }

   @Generated
   public IntArrayList getCollisionIgnoredBlocks() {
      return this.collisionIgnoredBlocks;
   }

   @Generated
   public Map<NbtMap, BlockDefinition> getItemFrames() {
      return this.itemFrames;
   }

   @Generated
   public Map<Block, NbtMap> getFlowerPotBlocks() {
      return this.flowerPotBlocks;
   }

   @Generated
   public Set<BlockDefinition> getJigsawStates() {
      return this.jigsawStates;
   }

   @Generated
   public Map<String, BlockDefinition> getStructureBlockStates() {
      return this.structureBlockStates;
   }

   @Generated
   public List<BlockPropertyData> getBlockProperties() {
      return this.blockProperties;
   }

   @Generated
   public Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> getCustomBlockStateDefinitions() {
      return this.customBlockStateDefinitions;
   }

   @Generated
   public Int2ObjectMap<GeyserBedrockBlock> getExtendedCollisionBoxes() {
      return this.extendedCollisionBoxes;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof BlockMappings other)) {
         return false;
      } else {
         Object this$bedrockAir = this.getBedrockAir();
         Object other$bedrockAir = other.getBedrockAir();
         if (this$bedrockAir == null ? other$bedrockAir == null : this$bedrockAir.equals(other$bedrockAir)) {
            Object this$bedrockWater = this.getBedrockWater();
            Object other$bedrockWater = other.getBedrockWater();
            if (this$bedrockWater == null ? other$bedrockWater == null : this$bedrockWater.equals(other$bedrockWater)) {
               Object this$bedrockMovingBlock = this.getBedrockMovingBlock();
               Object other$bedrockMovingBlock = other.getBedrockMovingBlock();
               if (this$bedrockMovingBlock == null ? other$bedrockMovingBlock == null : this$bedrockMovingBlock.equals(other$bedrockMovingBlock)) {
                  if (!Arrays.deepEquals(this.getJavaToBedrockBlocks(), other.getJavaToBedrockBlocks())) {
                     return false;
                  } else if (!Arrays.deepEquals(this.getJavaToVanillaBedrockBlocks(), other.getJavaToVanillaBedrockBlocks())) {
                     return false;
                  } else {
                     Object this$javaToBedrockIdentifiers = this.getJavaToBedrockIdentifiers();
                     Object other$javaToBedrockIdentifiers = other.getJavaToBedrockIdentifiers();
                     if (this$javaToBedrockIdentifiers == null
                        ? other$javaToBedrockIdentifiers == null
                        : this$javaToBedrockIdentifiers.equals(other$javaToBedrockIdentifiers)) {
                        Object this$stateDefinitionMap = this.getStateDefinitionMap();
                        Object other$stateDefinitionMap = other.getStateDefinitionMap();
                        if (this$stateDefinitionMap == null ? other$stateDefinitionMap == null : this$stateDefinitionMap.equals(other$stateDefinitionMap)) {
                           if (!Arrays.deepEquals(this.getBedrockRuntimeMap(), other.getBedrockRuntimeMap())) {
                              return false;
                           } else if (!Arrays.equals(this.getRemappedVanillaIds(), other.getRemappedVanillaIds())) {
                              return false;
                           } else {
                              Object this$commandBlock = this.getCommandBlock();
                              Object other$commandBlock = other.getCommandBlock();
                              if (this$commandBlock == null ? other$commandBlock == null : this$commandBlock.equals(other$commandBlock)) {
                                 Object this$mobSpawnerBlock = this.getMobSpawnerBlock();
                                 Object other$mobSpawnerBlock = other.getMobSpawnerBlock();
                                 if (this$mobSpawnerBlock == null ? other$mobSpawnerBlock == null : this$mobSpawnerBlock.equals(other$mobSpawnerBlock)) {
                                    Object this$netherPortalBlock = this.getNetherPortalBlock();
                                    Object other$netherPortalBlock = other.getNetherPortalBlock();
                                    if (this$netherPortalBlock == null
                                       ? other$netherPortalBlock == null
                                       : this$netherPortalBlock.equals(other$netherPortalBlock)) {
                                       Object this$collisionIgnoredBlocks = this.getCollisionIgnoredBlocks();
                                       Object other$collisionIgnoredBlocks = other.getCollisionIgnoredBlocks();
                                       if (this$collisionIgnoredBlocks == null
                                          ? other$collisionIgnoredBlocks == null
                                          : this$collisionIgnoredBlocks.equals(other$collisionIgnoredBlocks)) {
                                          Object this$itemFrames = this.getItemFrames();
                                          Object other$itemFrames = other.getItemFrames();
                                          if (this$itemFrames == null ? other$itemFrames == null : this$itemFrames.equals(other$itemFrames)) {
                                             Object this$flowerPotBlocks = this.getFlowerPotBlocks();
                                             Object other$flowerPotBlocks = other.getFlowerPotBlocks();
                                             if (this$flowerPotBlocks == null
                                                ? other$flowerPotBlocks == null
                                                : this$flowerPotBlocks.equals(other$flowerPotBlocks)) {
                                                Object this$jigsawStates = this.getJigsawStates();
                                                Object other$jigsawStates = other.getJigsawStates();
                                                if (this$jigsawStates == null ? other$jigsawStates == null : this$jigsawStates.equals(other$jigsawStates)) {
                                                   Object this$structureBlockStates = this.getStructureBlockStates();
                                                   Object other$structureBlockStates = other.getStructureBlockStates();
                                                   if (this$structureBlockStates == null
                                                      ? other$structureBlockStates == null
                                                      : this$structureBlockStates.equals(other$structureBlockStates)) {
                                                      Object this$blockProperties = this.getBlockProperties();
                                                      Object other$blockProperties = other.getBlockProperties();
                                                      if (this$blockProperties == null
                                                         ? other$blockProperties == null
                                                         : this$blockProperties.equals(other$blockProperties)) {
                                                         Object this$customBlockStateDefinitions = this.getCustomBlockStateDefinitions();
                                                         Object other$customBlockStateDefinitions = other.getCustomBlockStateDefinitions();
                                                         if (this$customBlockStateDefinitions == null
                                                            ? other$customBlockStateDefinitions == null
                                                            : this$customBlockStateDefinitions.equals(other$customBlockStateDefinitions)) {
                                                            Object this$extendedCollisionBoxes = this.getExtendedCollisionBoxes();
                                                            Object other$extendedCollisionBoxes = other.getExtendedCollisionBoxes();
                                                            return this$extendedCollisionBoxes == null
                                                               ? other$extendedCollisionBoxes == null
                                                               : this$extendedCollisionBoxes.equals(other$extendedCollisionBoxes);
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
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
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
      Object $bedrockAir = this.getBedrockAir();
      result = result * 59 + ($bedrockAir == null ? 43 : $bedrockAir.hashCode());
      Object $bedrockWater = this.getBedrockWater();
      result = result * 59 + ($bedrockWater == null ? 43 : $bedrockWater.hashCode());
      Object $bedrockMovingBlock = this.getBedrockMovingBlock();
      result = result * 59 + ($bedrockMovingBlock == null ? 43 : $bedrockMovingBlock.hashCode());
      result = result * 59 + Arrays.deepHashCode(this.getJavaToBedrockBlocks());
      result = result * 59 + Arrays.deepHashCode(this.getJavaToVanillaBedrockBlocks());
      Object $javaToBedrockIdentifiers = this.getJavaToBedrockIdentifiers();
      result = result * 59 + ($javaToBedrockIdentifiers == null ? 43 : $javaToBedrockIdentifiers.hashCode());
      Object $stateDefinitionMap = this.getStateDefinitionMap();
      result = result * 59 + ($stateDefinitionMap == null ? 43 : $stateDefinitionMap.hashCode());
      result = result * 59 + Arrays.deepHashCode(this.getBedrockRuntimeMap());
      result = result * 59 + Arrays.hashCode(this.getRemappedVanillaIds());
      Object $commandBlock = this.getCommandBlock();
      result = result * 59 + ($commandBlock == null ? 43 : $commandBlock.hashCode());
      Object $mobSpawnerBlock = this.getMobSpawnerBlock();
      result = result * 59 + ($mobSpawnerBlock == null ? 43 : $mobSpawnerBlock.hashCode());
      Object $netherPortalBlock = this.getNetherPortalBlock();
      result = result * 59 + ($netherPortalBlock == null ? 43 : $netherPortalBlock.hashCode());
      Object $collisionIgnoredBlocks = this.getCollisionIgnoredBlocks();
      result = result * 59 + ($collisionIgnoredBlocks == null ? 43 : $collisionIgnoredBlocks.hashCode());
      Object $itemFrames = this.getItemFrames();
      result = result * 59 + ($itemFrames == null ? 43 : $itemFrames.hashCode());
      Object $flowerPotBlocks = this.getFlowerPotBlocks();
      result = result * 59 + ($flowerPotBlocks == null ? 43 : $flowerPotBlocks.hashCode());
      Object $jigsawStates = this.getJigsawStates();
      result = result * 59 + ($jigsawStates == null ? 43 : $jigsawStates.hashCode());
      Object $structureBlockStates = this.getStructureBlockStates();
      result = result * 59 + ($structureBlockStates == null ? 43 : $structureBlockStates.hashCode());
      Object $blockProperties = this.getBlockProperties();
      result = result * 59 + ($blockProperties == null ? 43 : $blockProperties.hashCode());
      Object $customBlockStateDefinitions = this.getCustomBlockStateDefinitions();
      result = result * 59 + ($customBlockStateDefinitions == null ? 43 : $customBlockStateDefinitions.hashCode());
      Object $extendedCollisionBoxes = this.getExtendedCollisionBoxes();
      return result * 59 + ($extendedCollisionBoxes == null ? 43 : $extendedCollisionBoxes.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "BlockMappings(bedrockAir="
         + this.getBedrockAir()
         + ", bedrockWater="
         + this.getBedrockWater()
         + ", bedrockMovingBlock="
         + this.getBedrockMovingBlock()
         + ", javaToBedrockBlocks="
         + Arrays.deepToString(this.getJavaToBedrockBlocks())
         + ", javaToVanillaBedrockBlocks="
         + Arrays.deepToString(this.getJavaToVanillaBedrockBlocks())
         + ", javaToBedrockIdentifiers="
         + this.getJavaToBedrockIdentifiers()
         + ", stateDefinitionMap="
         + this.getStateDefinitionMap()
         + ", bedrockRuntimeMap="
         + Arrays.deepToString(this.getBedrockRuntimeMap())
         + ", remappedVanillaIds="
         + Arrays.toString(this.getRemappedVanillaIds())
         + ", commandBlock="
         + this.getCommandBlock()
         + ", mobSpawnerBlock="
         + this.getMobSpawnerBlock()
         + ", netherPortalBlock="
         + this.getNetherPortalBlock()
         + ", collisionIgnoredBlocks="
         + this.getCollisionIgnoredBlocks()
         + ", itemFrames="
         + this.getItemFrames()
         + ", flowerPotBlocks="
         + this.getFlowerPotBlocks()
         + ", jigsawStates="
         + this.getJigsawStates()
         + ", structureBlockStates="
         + this.getStructureBlockStates()
         + ", blockProperties="
         + this.getBlockProperties()
         + ", customBlockStateDefinitions="
         + this.getCustomBlockStateDefinitions()
         + ", extendedCollisionBoxes="
         + this.getExtendedCollisionBoxes()
         + ")";
   }

   @Generated
   public static class BlockMappingsBuilder {
      @Generated
      private GeyserBedrockBlock bedrockAir;
      @Generated
      private BlockDefinition bedrockWater;
      @Generated
      private BlockDefinition bedrockMovingBlock;
      @Generated
      private GeyserBedrockBlock[] javaToBedrockBlocks;
      @Generated
      private GeyserBedrockBlock[] javaToVanillaBedrockBlocks;
      @Generated
      private Int2ObjectMap<String> javaToBedrockIdentifiers;
      @Generated
      private Map<NbtMap, GeyserBedrockBlock> stateDefinitionMap;
      @Generated
      private GeyserBedrockBlock[] bedrockRuntimeMap;
      @Generated
      private int[] remappedVanillaIds;
      @Generated
      private BlockDefinition commandBlock;
      @Generated
      private BlockDefinition mobSpawnerBlock;
      @Generated
      private BlockDefinition netherPortalBlock;
      @Generated
      private IntArrayList collisionIgnoredBlocks;
      @Generated
      private Map<NbtMap, BlockDefinition> itemFrames;
      @Generated
      private Map<Block, NbtMap> flowerPotBlocks;
      @Generated
      private Set<BlockDefinition> jigsawStates;
      @Generated
      private Map<String, BlockDefinition> structureBlockStates;
      @Generated
      private List<BlockPropertyData> blockProperties;
      @Generated
      private Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> customBlockStateDefinitions;
      @Generated
      private Int2ObjectMap<GeyserBedrockBlock> extendedCollisionBoxes;

      @Generated
      BlockMappingsBuilder() {
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder bedrockAir(final GeyserBedrockBlock bedrockAir) {
         this.bedrockAir = bedrockAir;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder bedrockWater(final BlockDefinition bedrockWater) {
         this.bedrockWater = bedrockWater;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder bedrockMovingBlock(final BlockDefinition bedrockMovingBlock) {
         this.bedrockMovingBlock = bedrockMovingBlock;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder javaToBedrockBlocks(final GeyserBedrockBlock[] javaToBedrockBlocks) {
         this.javaToBedrockBlocks = javaToBedrockBlocks;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder javaToVanillaBedrockBlocks(final GeyserBedrockBlock[] javaToVanillaBedrockBlocks) {
         this.javaToVanillaBedrockBlocks = javaToVanillaBedrockBlocks;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder javaToBedrockIdentifiers(final Int2ObjectMap<String> javaToBedrockIdentifiers) {
         this.javaToBedrockIdentifiers = javaToBedrockIdentifiers;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder stateDefinitionMap(final Map<NbtMap, GeyserBedrockBlock> stateDefinitionMap) {
         this.stateDefinitionMap = stateDefinitionMap;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder bedrockRuntimeMap(final GeyserBedrockBlock[] bedrockRuntimeMap) {
         this.bedrockRuntimeMap = bedrockRuntimeMap;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder remappedVanillaIds(final int[] remappedVanillaIds) {
         this.remappedVanillaIds = remappedVanillaIds;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder commandBlock(final BlockDefinition commandBlock) {
         this.commandBlock = commandBlock;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder mobSpawnerBlock(final BlockDefinition mobSpawnerBlock) {
         this.mobSpawnerBlock = mobSpawnerBlock;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder netherPortalBlock(final BlockDefinition netherPortalBlock) {
         this.netherPortalBlock = netherPortalBlock;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder collisionIgnoredBlocks(final IntArrayList collisionIgnoredBlocks) {
         this.collisionIgnoredBlocks = collisionIgnoredBlocks;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder itemFrames(final Map<NbtMap, BlockDefinition> itemFrames) {
         this.itemFrames = itemFrames;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder flowerPotBlocks(final Map<Block, NbtMap> flowerPotBlocks) {
         this.flowerPotBlocks = flowerPotBlocks;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder jigsawStates(final Set<BlockDefinition> jigsawStates) {
         this.jigsawStates = jigsawStates;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder structureBlockStates(final Map<String, BlockDefinition> structureBlockStates) {
         this.structureBlockStates = structureBlockStates;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder blockProperties(final List<BlockPropertyData> blockProperties) {
         this.blockProperties = blockProperties;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder customBlockStateDefinitions(
         final Object2ObjectMap<CustomBlockState, GeyserBedrockBlock> customBlockStateDefinitions
      ) {
         this.customBlockStateDefinitions = customBlockStateDefinitions;
         return this;
      }

      @Generated
      public BlockMappings.BlockMappingsBuilder extendedCollisionBoxes(final Int2ObjectMap<GeyserBedrockBlock> extendedCollisionBoxes) {
         this.extendedCollisionBoxes = extendedCollisionBoxes;
         return this;
      }

      @Generated
      public BlockMappings build() {
         return new BlockMappings(
            this.bedrockAir,
            this.bedrockWater,
            this.bedrockMovingBlock,
            this.javaToBedrockBlocks,
            this.javaToVanillaBedrockBlocks,
            this.javaToBedrockIdentifiers,
            this.stateDefinitionMap,
            this.bedrockRuntimeMap,
            this.remappedVanillaIds,
            this.commandBlock,
            this.mobSpawnerBlock,
            this.netherPortalBlock,
            this.collisionIgnoredBlocks,
            this.itemFrames,
            this.flowerPotBlocks,
            this.jigsawStates,
            this.structureBlockStates,
            this.blockProperties,
            this.customBlockStateDefinitions,
            this.extendedCollisionBoxes
         );
      }

      @Generated
      @Override
      public String toString() {
         return "BlockMappings.BlockMappingsBuilder(bedrockAir="
            + this.bedrockAir
            + ", bedrockWater="
            + this.bedrockWater
            + ", bedrockMovingBlock="
            + this.bedrockMovingBlock
            + ", javaToBedrockBlocks="
            + Arrays.deepToString(this.javaToBedrockBlocks)
            + ", javaToVanillaBedrockBlocks="
            + Arrays.deepToString(this.javaToVanillaBedrockBlocks)
            + ", javaToBedrockIdentifiers="
            + this.javaToBedrockIdentifiers
            + ", stateDefinitionMap="
            + this.stateDefinitionMap
            + ", bedrockRuntimeMap="
            + Arrays.deepToString(this.bedrockRuntimeMap)
            + ", remappedVanillaIds="
            + Arrays.toString(this.remappedVanillaIds)
            + ", commandBlock="
            + this.commandBlock
            + ", mobSpawnerBlock="
            + this.mobSpawnerBlock
            + ", netherPortalBlock="
            + this.netherPortalBlock
            + ", collisionIgnoredBlocks="
            + this.collisionIgnoredBlocks
            + ", itemFrames="
            + this.itemFrames
            + ", flowerPotBlocks="
            + this.flowerPotBlocks
            + ", jigsawStates="
            + this.jigsawStates
            + ", structureBlockStates="
            + this.structureBlockStates
            + ", blockProperties="
            + this.blockProperties
            + ", customBlockStateDefinitions="
            + this.customBlockStateDefinitions
            + ", extendedCollisionBoxes="
            + this.extendedCollisionBoxes
            + ")";
      }
   }
}
