package org.geysermc.geyser.level.block;

import org.geysermc.geyser.level.block.property.ChestType;
import org.geysermc.geyser.level.block.property.FrontAndTop;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BannerBlock;
import org.geysermc.geyser.level.block.type.BedBlock;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.level.block.type.ButtonBlock;
import org.geysermc.geyser.level.block.type.CauldronBlock;
import org.geysermc.geyser.level.block.type.ChestBlock;
import org.geysermc.geyser.level.block.type.DoorBlock;
import org.geysermc.geyser.level.block.type.FlowerPotBlock;
import org.geysermc.geyser.level.block.type.FurnaceBlock;
import org.geysermc.geyser.level.block.type.LecternBlock;
import org.geysermc.geyser.level.block.type.MovingPistonBlock;
import org.geysermc.geyser.level.block.type.PistonBlock;
import org.geysermc.geyser.level.block.type.ShulkerBoxBlock;
import org.geysermc.geyser.level.block.type.SkullBlock;
import org.geysermc.geyser.level.block.type.TrapDoorBlock;
import org.geysermc.geyser.level.block.type.WallSkullBlock;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.level.physics.PistonBehavior;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

public final class Blocks {
   public static final Block AIR = register(new Block("air", Block.builder()));
   public static final Block STONE = register(new Block("stone", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block GRANITE = register(new Block("granite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_GRANITE = register(new Block("polished_granite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block DIORITE = register(new Block("diorite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_DIORITE = register(new Block("polished_diorite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block ANDESITE = register(new Block("andesite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_ANDESITE = register(new Block("polished_andesite", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block GRASS_BLOCK = register(new Block("grass_block", Block.builder().destroyTime(0.6F).booleanState(Properties.SNOWY)));
   public static final Block DIRT = register(new Block("dirt", Block.builder().destroyTime(0.5F)));
   public static final Block COARSE_DIRT = register(new Block("coarse_dirt", Block.builder().destroyTime(0.5F)));
   public static final Block PODZOL = register(new Block("podzol", Block.builder().destroyTime(0.5F).booleanState(Properties.SNOWY)));
   public static final Block COBBLESTONE = register(new Block("cobblestone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block OAK_PLANKS = register(new Block("oak_planks", Block.builder().destroyTime(2.0F)));
   public static final Block SPRUCE_PLANKS = register(new Block("spruce_planks", Block.builder().destroyTime(2.0F)));
   public static final Block BIRCH_PLANKS = register(new Block("birch_planks", Block.builder().destroyTime(2.0F)));
   public static final Block JUNGLE_PLANKS = register(new Block("jungle_planks", Block.builder().destroyTime(2.0F)));
   public static final Block ACACIA_PLANKS = register(new Block("acacia_planks", Block.builder().destroyTime(2.0F)));
   public static final Block CHERRY_PLANKS = register(new Block("cherry_planks", Block.builder().destroyTime(2.0F)));
   public static final Block DARK_OAK_PLANKS = register(new Block("dark_oak_planks", Block.builder().destroyTime(2.0F)));
   public static final Block PALE_OAK_WOOD = register(new Block("pale_oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block PALE_OAK_PLANKS = register(new Block("pale_oak_planks", Block.builder().destroyTime(2.0F)));
   public static final Block MANGROVE_PLANKS = register(new Block("mangrove_planks", Block.builder().destroyTime(2.0F)));
   public static final Block BAMBOO_PLANKS = register(new Block("bamboo_planks", Block.builder().destroyTime(2.0F)));
   public static final Block BAMBOO_MOSAIC = register(new Block("bamboo_mosaic", Block.builder().destroyTime(2.0F)));
   public static final Block OAK_SAPLING = register(new Block("oak_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE)));
   public static final Block SPRUCE_SAPLING = register(
      new Block("spruce_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block BIRCH_SAPLING = register(
      new Block("birch_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block JUNGLE_SAPLING = register(
      new Block("jungle_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block ACACIA_SAPLING = register(
      new Block("acacia_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block CHERRY_SAPLING = register(
      new Block("cherry_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block DARK_OAK_SAPLING = register(
      new Block("dark_oak_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block PALE_OAK_SAPLING = register(
      new Block("pale_oak_sapling", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.STAGE))
   );
   public static final Block MANGROVE_PROPAGULE = register(
      new Block(
         "mangrove_propagule",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.AGE_4)
            .booleanState(Properties.HANGING)
            .intState(Properties.STAGE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BEDROCK = register(new Block("bedrock", Block.builder().destroyTime(-1.0F)));
   public static final Block WATER = register(
      new Block("water", Block.builder().destroyTime(100.0F).pushReaction(PistonBehavior.DESTROY).intState(Properties.LEVEL))
   );
   public static final Block LAVA = register(
      new Block("lava", Block.builder().destroyTime(100.0F).pushReaction(PistonBehavior.DESTROY).intState(Properties.LEVEL))
   );
   public static final Block SAND = register(new Block("sand", Block.builder().destroyTime(0.5F)));
   public static final Block SUSPICIOUS_SAND = register(
      new Block(
         "suspicious_sand",
         Block.builder().setBlockEntity(BlockEntityType.BRUSHABLE_BLOCK).destroyTime(0.25F).pushReaction(PistonBehavior.DESTROY).intState(Properties.DUSTED)
      )
   );
   public static final Block RED_SAND = register(new Block("red_sand", Block.builder().destroyTime(0.5F)));
   public static final Block GRAVEL = register(new Block("gravel", Block.builder().destroyTime(0.6F)));
   public static final Block SUSPICIOUS_GRAVEL = register(
      new Block(
         "suspicious_gravel",
         Block.builder().setBlockEntity(BlockEntityType.BRUSHABLE_BLOCK).destroyTime(0.25F).pushReaction(PistonBehavior.DESTROY).intState(Properties.DUSTED)
      )
   );
   public static final Block GOLD_ORE = register(new Block("gold_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_GOLD_ORE = register(new Block("deepslate_gold_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F)));
   public static final Block IRON_ORE = register(new Block("iron_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_IRON_ORE = register(new Block("deepslate_iron_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F)));
   public static final Block COAL_ORE = register(new Block("coal_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_COAL_ORE = register(new Block("deepslate_coal_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F)));
   public static final Block NETHER_GOLD_ORE = register(new Block("nether_gold_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block OAK_LOG = register(new Block("oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block SPRUCE_LOG = register(new Block("spruce_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block BIRCH_LOG = register(new Block("birch_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block JUNGLE_LOG = register(new Block("jungle_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block ACACIA_LOG = register(new Block("acacia_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block CHERRY_LOG = register(new Block("cherry_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block DARK_OAK_LOG = register(new Block("dark_oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block PALE_OAK_LOG = register(new Block("pale_oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block MANGROVE_LOG = register(new Block("mangrove_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block MANGROVE_ROOTS = register(new Block("mangrove_roots", Block.builder().destroyTime(0.7F).booleanState(Properties.WATERLOGGED)));
   public static final Block MUDDY_MANGROVE_ROOTS = register(
      new Block("muddy_mangrove_roots", Block.builder().destroyTime(0.7F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block BAMBOO_BLOCK = register(new Block("bamboo_block", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_SPRUCE_LOG = register(
      new Block("stripped_spruce_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_BIRCH_LOG = register(
      new Block("stripped_birch_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_JUNGLE_LOG = register(
      new Block("stripped_jungle_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_ACACIA_LOG = register(
      new Block("stripped_acacia_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_CHERRY_LOG = register(
      new Block("stripped_cherry_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_DARK_OAK_LOG = register(
      new Block("stripped_dark_oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_PALE_OAK_LOG = register(
      new Block("stripped_pale_oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_OAK_LOG = register(
      new Block("stripped_oak_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_MANGROVE_LOG = register(
      new Block("stripped_mangrove_log", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_BAMBOO_BLOCK = register(
      new Block("stripped_bamboo_block", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block OAK_WOOD = register(new Block("oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block SPRUCE_WOOD = register(new Block("spruce_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block BIRCH_WOOD = register(new Block("birch_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block JUNGLE_WOOD = register(new Block("jungle_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block ACACIA_WOOD = register(new Block("acacia_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block CHERRY_WOOD = register(new Block("cherry_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block DARK_OAK_WOOD = register(new Block("dark_oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block MANGROVE_WOOD = register(new Block("mangrove_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_OAK_WOOD = register(
      new Block("stripped_oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_SPRUCE_WOOD = register(
      new Block("stripped_spruce_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_BIRCH_WOOD = register(
      new Block("stripped_birch_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_JUNGLE_WOOD = register(
      new Block("stripped_jungle_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_ACACIA_WOOD = register(
      new Block("stripped_acacia_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_CHERRY_WOOD = register(
      new Block("stripped_cherry_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_DARK_OAK_WOOD = register(
      new Block("stripped_dark_oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_PALE_OAK_WOOD = register(
      new Block("stripped_pale_oak_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRIPPED_MANGROVE_WOOD = register(
      new Block("stripped_mangrove_wood", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block OAK_LEAVES = register(
      new Block(
         "oak_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_LEAVES = register(
      new Block(
         "spruce_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_LEAVES = register(
      new Block(
         "birch_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_LEAVES = register(
      new Block(
         "jungle_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_LEAVES = register(
      new Block(
         "acacia_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_LEAVES = register(
      new Block(
         "cherry_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_LEAVES = register(
      new Block(
         "dark_oak_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_LEAVES = register(
      new Block(
         "pale_oak_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_LEAVES = register(
      new Block(
         "mangrove_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block AZALEA_LEAVES = register(
      new Block(
         "azalea_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block FLOWERING_AZALEA_LEAVES = register(
      new Block(
         "flowering_azalea_leaves",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DISTANCE)
            .booleanState(Properties.PERSISTENT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPONGE = register(new Block("sponge", Block.builder().destroyTime(0.6F)));
   public static final Block WET_SPONGE = register(new Block("wet_sponge", Block.builder().destroyTime(0.6F)));
   public static final Block GLASS = register(new Block("glass", Block.builder().destroyTime(0.3F)));
   public static final Block LAPIS_ORE = register(new Block("lapis_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_LAPIS_ORE = register(new Block("deepslate_lapis_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F)));
   public static final Block LAPIS_BLOCK = register(new Block("lapis_block", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DISPENSER = register(
      new Block(
         "dispenser",
         Block.builder()
            .setBlockEntity(BlockEntityType.DISPENSER)
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.TRIGGERED)
      )
   );
   public static final Block SANDSTONE = register(new Block("sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block CHISELED_SANDSTONE = register(new Block("chiseled_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block CUT_SANDSTONE = register(new Block("cut_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block NOTE_BLOCK = register(
      new Block(
         "note_block", Block.builder().destroyTime(0.8F).enumState(Properties.NOTEBLOCK_INSTRUMENT).intState(Properties.NOTE).booleanState(Properties.POWERED)
      )
   );
   public static final Block WHITE_BED = register(
      new BedBlock(
         "white_bed",
         0,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block ORANGE_BED = register(
      new BedBlock(
         "orange_bed",
         1,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block MAGENTA_BED = register(
      new BedBlock(
         "magenta_bed",
         2,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block LIGHT_BLUE_BED = register(
      new BedBlock(
         "light_blue_bed",
         3,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block YELLOW_BED = register(
      new BedBlock(
         "yellow_bed",
         4,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block LIME_BED = register(
      new BedBlock(
         "lime_bed",
         5,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block PINK_BED = register(
      new BedBlock(
         "pink_bed",
         6,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block GRAY_BED = register(
      new BedBlock(
         "gray_bed",
         7,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block LIGHT_GRAY_BED = register(
      new BedBlock(
         "light_gray_bed",
         8,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block CYAN_BED = register(
      new BedBlock(
         "cyan_bed",
         9,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block PURPLE_BED = register(
      new BedBlock(
         "purple_bed",
         10,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block BLUE_BED = register(
      new BedBlock(
         "blue_bed",
         11,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block BROWN_BED = register(
      new BedBlock(
         "brown_bed",
         12,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block GREEN_BED = register(
      new BedBlock(
         "green_bed",
         13,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block RED_BED = register(
      new BedBlock(
         "red_bed",
         14,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block BLACK_BED = register(
      new BedBlock(
         "black_bed",
         15,
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OCCUPIED)
            .enumState(Properties.BED_PART)
      )
   );
   public static final Block POWERED_RAIL = register(
      new Block(
         "powered_rail",
         Block.builder().destroyTime(0.7F).booleanState(Properties.POWERED).enumState(Properties.RAIL_SHAPE_STRAIGHT).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DETECTOR_RAIL = register(
      new Block(
         "detector_rail",
         Block.builder().destroyTime(0.7F).booleanState(Properties.POWERED).enumState(Properties.RAIL_SHAPE_STRAIGHT).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STICKY_PISTON = register(
      new PistonBlock(
         "sticky_piston",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.BLOCK)
            .booleanState(Properties.EXTENDED)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block COBWEB = register(
      new Block("cobweb", Block.builder().requiresCorrectToolForDrops().destroyTime(4.0F).pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block SHORT_GRASS = register(new Block("short_grass", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block FERN = register(new Block("fern", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block DEAD_BUSH = register(new Block("dead_bush", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block BUSH = register(new Block("bush", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block SHORT_DRY_GRASS = register(new Block("short_dry_grass", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block TALL_DRY_GRASS = register(new Block("tall_dry_grass", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block SEAGRASS = register(new Block("seagrass", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block TALL_SEAGRASS = register(
      new Block("tall_seagrass", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block PISTON = register(
      new PistonBlock(
         "piston",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.BLOCK)
            .booleanState(Properties.EXTENDED)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block PISTON_HEAD = register(
      new Block(
         "piston_head",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.SHORT)
            .enumState(Properties.PISTON_TYPE)
      )
   );
   public static final Block WHITE_WOOL = register(new Block("white_wool", Block.builder().destroyTime(0.8F)));
   public static final Block ORANGE_WOOL = register(new Block("orange_wool", Block.builder().destroyTime(0.8F)));
   public static final Block MAGENTA_WOOL = register(new Block("magenta_wool", Block.builder().destroyTime(0.8F)));
   public static final Block LIGHT_BLUE_WOOL = register(new Block("light_blue_wool", Block.builder().destroyTime(0.8F)));
   public static final Block YELLOW_WOOL = register(new Block("yellow_wool", Block.builder().destroyTime(0.8F)));
   public static final Block LIME_WOOL = register(new Block("lime_wool", Block.builder().destroyTime(0.8F)));
   public static final Block PINK_WOOL = register(new Block("pink_wool", Block.builder().destroyTime(0.8F)));
   public static final Block GRAY_WOOL = register(new Block("gray_wool", Block.builder().destroyTime(0.8F)));
   public static final Block LIGHT_GRAY_WOOL = register(new Block("light_gray_wool", Block.builder().destroyTime(0.8F)));
   public static final Block CYAN_WOOL = register(new Block("cyan_wool", Block.builder().destroyTime(0.8F)));
   public static final Block PURPLE_WOOL = register(new Block("purple_wool", Block.builder().destroyTime(0.8F)));
   public static final Block BLUE_WOOL = register(new Block("blue_wool", Block.builder().destroyTime(0.8F)));
   public static final Block BROWN_WOOL = register(new Block("brown_wool", Block.builder().destroyTime(0.8F)));
   public static final Block GREEN_WOOL = register(new Block("green_wool", Block.builder().destroyTime(0.8F)));
   public static final Block RED_WOOL = register(new Block("red_wool", Block.builder().destroyTime(0.8F)));
   public static final Block BLACK_WOOL = register(new Block("black_wool", Block.builder().destroyTime(0.8F)));
   public static final Block MOVING_PISTON = register(
      new MovingPistonBlock(
         "moving_piston",
         Block.builder()
            .setBlockEntity(BlockEntityType.PISTON)
            .destroyTime(-1.0F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .enumState(Properties.PISTON_TYPE)
      )
   );
   public static final Block DANDELION = register(new Block("dandelion", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block GOLDEN_DANDELION = register(new Block("golden_dandelion", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block TORCHFLOWER = register(new Block("torchflower", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POPPY = register(new Block("poppy", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block BLUE_ORCHID = register(new Block("blue_orchid", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block ALLIUM = register(new Block("allium", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block AZURE_BLUET = register(new Block("azure_bluet", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block RED_TULIP = register(new Block("red_tulip", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block ORANGE_TULIP = register(new Block("orange_tulip", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block WHITE_TULIP = register(new Block("white_tulip", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block PINK_TULIP = register(new Block("pink_tulip", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block OXEYE_DAISY = register(new Block("oxeye_daisy", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CORNFLOWER = register(new Block("cornflower", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block WITHER_ROSE = register(new Block("wither_rose", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block LILY_OF_THE_VALLEY = register(new Block("lily_of_the_valley", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block BROWN_MUSHROOM = register(new Block("brown_mushroom", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block RED_MUSHROOM = register(new Block("red_mushroom", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block GOLD_BLOCK = register(new Block("gold_block", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block IRON_BLOCK = register(new Block("iron_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block BRICKS = register(new Block("bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block TNT = register(new Block("tnt", Block.builder().booleanState(Properties.UNSTABLE)));
   public static final Block BOOKSHELF = register(new Block("bookshelf", Block.builder().destroyTime(1.5F)));
   public static final Block CHISELED_BOOKSHELF = register(
      new Block(
         "chiseled_bookshelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHISELED_BOOKSHELF)
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.SLOT_0_OCCUPIED)
            .booleanState(Properties.SLOT_1_OCCUPIED)
            .booleanState(Properties.SLOT_2_OCCUPIED)
            .booleanState(Properties.SLOT_3_OCCUPIED)
            .booleanState(Properties.SLOT_4_OCCUPIED)
            .booleanState(Properties.SLOT_5_OCCUPIED)
      )
   );
   public static final Block ACACIA_SHELF = register(
      new Block(
         "acacia_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_SHELF = register(
      new Block(
         "bamboo_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_SHELF = register(
      new Block(
         "birch_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_SHELF = register(
      new Block(
         "cherry_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_SHELF = register(
      new Block(
         "crimson_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_SHELF = register(
      new Block(
         "dark_oak_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_SHELF = register(
      new Block(
         "jungle_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_SHELF = register(
      new Block(
         "mangrove_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_SHELF = register(
      new Block(
         "oak_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_SHELF = register(
      new Block(
         "pale_oak_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_SHELF = register(
      new Block(
         "spruce_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_SHELF = register(
      new Block(
         "warped_shelf",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHELF)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
            .enumState(Properties.SIDE_CHAIN_PART)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MOSSY_COBBLESTONE = register(new Block("mossy_cobblestone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block OBSIDIAN = register(new Block("obsidian", Block.builder().requiresCorrectToolForDrops().destroyTime(50.0F)));
   public static final Block TORCH = register(new Block("torch", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block WALL_TORCH = register(
      new Block(
         "wall_torch",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block FIRE = register(
      new Block(
         "fire",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.AGE_15)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block SOUL_FIRE = register(new Block("soul_fire", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block SPAWNER = register(
      new Block("spawner", Block.builder().setBlockEntity(BlockEntityType.MOB_SPAWNER).requiresCorrectToolForDrops().destroyTime(5.0F))
   );
   public static final Block CREAKING_HEART = register(
      new Block(
         "creaking_heart",
         Block.builder()
            .setBlockEntity(BlockEntityType.CREAKING_HEART)
            .destroyTime(10.0F)
            .enumState(Properties.AXIS, Axis.VALUES)
            .enumState(Properties.CREAKING_HEART_STATE)
            .booleanState(Properties.NATURAL)
      )
   );
   public static final Block OAK_STAIRS = register(
      new Block(
         "oak_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHEST = register(
      new ChestBlock(
         "chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .destroyTime(2.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block REDSTONE_WIRE = register(
      new Block(
         "redstone_wire",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.EAST_REDSTONE)
            .enumState(Properties.NORTH_REDSTONE)
            .intState(Properties.POWER)
            .enumState(Properties.SOUTH_REDSTONE)
            .enumState(Properties.WEST_REDSTONE)
      )
   );
   public static final Block DIAMOND_ORE = register(new Block("diamond_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_DIAMOND_ORE = register(
      new Block("deepslate_diamond_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F))
   );
   public static final Block DIAMOND_BLOCK = register(new Block("diamond_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block CRAFTING_TABLE = register(new Block("crafting_table", Block.builder().destroyTime(2.5F)));
   public static final Block WHEAT = register(new Block("wheat", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_7)));
   public static final Block FARMLAND = register(new Block("farmland", Block.builder().destroyTime(0.6F).intState(Properties.MOISTURE)));
   public static final Block FURNACE = register(
      new FurnaceBlock(
         "furnace",
         Block.builder()
            .setBlockEntity(BlockEntityType.FURNACE)
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
      )
   );
   public static final Block OAK_SIGN = register(
      new Block(
         "oak_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_SIGN = register(
      new Block(
         "spruce_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_SIGN = register(
      new Block(
         "birch_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_SIGN = register(
      new Block(
         "acacia_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_SIGN = register(
      new Block(
         "cherry_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_SIGN = register(
      new Block(
         "jungle_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_SIGN = register(
      new Block(
         "dark_oak_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_SIGN = register(
      new Block(
         "pale_oak_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_SIGN = register(
      new Block(
         "mangrove_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_SIGN = register(
      new Block(
         "bamboo_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_DOOR = register(
      new DoorBlock(
         "oak_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block LADDER = register(
      new Block(
         "ladder",
         Block.builder()
            .destroyTime(0.4F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RAIL = register(
      new Block("rail", Block.builder().destroyTime(0.7F).enumState(Properties.RAIL_SHAPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block COBBLESTONE_STAIRS = register(
      new Block(
         "cobblestone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_WALL_SIGN = register(
      new Block(
         "oak_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_WALL_SIGN = register(
      new Block(
         "spruce_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_WALL_SIGN = register(
      new Block(
         "birch_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_WALL_SIGN = register(
      new Block(
         "acacia_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_WALL_SIGN = register(
      new Block(
         "cherry_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_WALL_SIGN = register(
      new Block(
         "jungle_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_WALL_SIGN = register(
      new Block(
         "dark_oak_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_WALL_SIGN = register(
      new Block(
         "pale_oak_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_WALL_SIGN = register(
      new Block(
         "mangrove_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_WALL_SIGN = register(
      new Block(
         "bamboo_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_HANGING_SIGN = register(
      new Block(
         "oak_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_HANGING_SIGN = register(
      new Block(
         "spruce_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_HANGING_SIGN = register(
      new Block(
         "birch_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_HANGING_SIGN = register(
      new Block(
         "acacia_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_HANGING_SIGN = register(
      new Block(
         "cherry_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_HANGING_SIGN = register(
      new Block(
         "jungle_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_HANGING_SIGN = register(
      new Block(
         "dark_oak_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_HANGING_SIGN = register(
      new Block(
         "pale_oak_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_HANGING_SIGN = register(
      new Block(
         "crimson_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_HANGING_SIGN = register(
      new Block(
         "warped_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_HANGING_SIGN = register(
      new Block(
         "mangrove_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_HANGING_SIGN = register(
      new Block(
         "bamboo_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .booleanState(Properties.ATTACHED)
            .intState(Properties.ROTATION_16)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_WALL_HANGING_SIGN = register(
      new Block(
         "oak_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_WALL_HANGING_SIGN = register(
      new Block(
         "spruce_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_WALL_HANGING_SIGN = register(
      new Block(
         "birch_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_WALL_HANGING_SIGN = register(
      new Block(
         "acacia_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_WALL_HANGING_SIGN = register(
      new Block(
         "cherry_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_WALL_HANGING_SIGN = register(
      new Block(
         "jungle_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_WALL_HANGING_SIGN = register(
      new Block(
         "dark_oak_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_WALL_HANGING_SIGN = register(
      new Block(
         "pale_oak_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_WALL_HANGING_SIGN = register(
      new Block(
         "mangrove_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_WALL_HANGING_SIGN = register(
      new Block(
         "crimson_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_WALL_HANGING_SIGN = register(
      new Block(
         "warped_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_WALL_HANGING_SIGN = register(
      new Block(
         "bamboo_wall_hanging_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.HANGING_SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LEVER = register(
      new Block(
         "lever",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block STONE_PRESSURE_PLATE = register(
      new Block("stone_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block IRON_DOOR = register(
      new DoorBlock(
         "iron_door",
         Block.builder()
            .destroyTime(5.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block OAK_PRESSURE_PLATE = register(
      new Block("oak_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block SPRUCE_PRESSURE_PLATE = register(
      new Block("spruce_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block BIRCH_PRESSURE_PLATE = register(
      new Block("birch_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block JUNGLE_PRESSURE_PLATE = register(
      new Block("jungle_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block ACACIA_PRESSURE_PLATE = register(
      new Block("acacia_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block CHERRY_PRESSURE_PLATE = register(
      new Block("cherry_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block DARK_OAK_PRESSURE_PLATE = register(
      new Block("dark_oak_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block PALE_OAK_PRESSURE_PLATE = register(
      new Block("pale_oak_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block MANGROVE_PRESSURE_PLATE = register(
      new Block("mangrove_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block BAMBOO_PRESSURE_PLATE = register(
      new Block("bamboo_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block REDSTONE_ORE = register(
      new Block("redstone_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT))
   );
   public static final Block DEEPSLATE_REDSTONE_ORE = register(
      new Block("deepslate_redstone_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F).booleanState(Properties.LIT))
   );
   public static final Block REDSTONE_TORCH = register(
      new Block("redstone_torch", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block REDSTONE_WALL_TORCH = register(
      new Block(
         "redstone_wall_torch",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
      )
   );
   public static final Block STONE_BUTTON = register(
      new ButtonBlock(
         "stone_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SNOW = register(
      new Block("snow", Block.builder().requiresCorrectToolForDrops().destroyTime(0.1F).pushReaction(PistonBehavior.DESTROY).intState(Properties.LAYERS))
   );
   public static final Block ICE = register(new Block("ice", Block.builder().destroyTime(0.5F)));
   public static final Block SNOW_BLOCK = register(new Block("snow_block", Block.builder().requiresCorrectToolForDrops().destroyTime(0.2F)));
   public static final Block CACTUS = register(
      new Block("cactus", Block.builder().destroyTime(0.4F).pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_15))
   );
   public static final Block CACTUS_FLOWER = register(new Block("cactus_flower", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CLAY = register(new Block("clay", Block.builder().destroyTime(0.6F)));
   public static final Block SUGAR_CANE = register(new Block("sugar_cane", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_15)));
   public static final Block JUKEBOX = register(
      new Block("jukebox", Block.builder().setBlockEntity(BlockEntityType.JUKEBOX).destroyTime(2.0F).booleanState(Properties.HAS_RECORD))
   );
   public static final Block OAK_FENCE = register(
      new Block(
         "oak_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block NETHERRACK = register(new Block("netherrack", Block.builder().requiresCorrectToolForDrops().destroyTime(0.4F)));
   public static final Block SOUL_SAND = register(new Block("soul_sand", Block.builder().destroyTime(0.5F)));
   public static final Block SOUL_SOIL = register(new Block("soul_soil", Block.builder().destroyTime(0.5F)));
   public static final Block BASALT = register(
      new Block("basalt", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block POLISHED_BASALT = register(
      new Block("polished_basalt", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block SOUL_TORCH = register(new Block("soul_torch", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block SOUL_WALL_TORCH = register(
      new Block(
         "soul_wall_torch",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block COPPER_TORCH = register(new Block("copper_torch", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block COPPER_WALL_TORCH = register(
      new Block(
         "copper_wall_torch",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block GLOWSTONE = register(new Block("glowstone", Block.builder().destroyTime(0.3F)));
   public static final Block NETHER_PORTAL = register(
      new Block("nether_portal", Block.builder().destroyTime(-1.0F).pushReaction(PistonBehavior.BLOCK).enumState(Properties.HORIZONTAL_AXIS, Axis.X, Axis.Z))
   );
   public static final Block CARVED_PUMPKIN = register(
      new Block(
         "carved_pumpkin",
         Block.builder()
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block JACK_O_LANTERN = register(
      new Block(
         "jack_o_lantern",
         Block.builder()
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block CAKE = register(
      new Block("cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).intState(Properties.BITES))
   );
   public static final Block REPEATER = register(
      new Block(
         "repeater",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.DELAY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LOCKED)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WHITE_STAINED_GLASS = register(new Block("white_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block ORANGE_STAINED_GLASS = register(new Block("orange_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block MAGENTA_STAINED_GLASS = register(new Block("magenta_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block LIGHT_BLUE_STAINED_GLASS = register(new Block("light_blue_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block YELLOW_STAINED_GLASS = register(new Block("yellow_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block LIME_STAINED_GLASS = register(new Block("lime_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block PINK_STAINED_GLASS = register(new Block("pink_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block GRAY_STAINED_GLASS = register(new Block("gray_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block LIGHT_GRAY_STAINED_GLASS = register(new Block("light_gray_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block CYAN_STAINED_GLASS = register(new Block("cyan_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block PURPLE_STAINED_GLASS = register(new Block("purple_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block BLUE_STAINED_GLASS = register(new Block("blue_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block BROWN_STAINED_GLASS = register(new Block("brown_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block GREEN_STAINED_GLASS = register(new Block("green_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block RED_STAINED_GLASS = register(new Block("red_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block BLACK_STAINED_GLASS = register(new Block("black_stained_glass", Block.builder().destroyTime(0.3F)));
   public static final Block OAK_TRAPDOOR = register(
      new TrapDoorBlock(
         "oak_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SPRUCE_TRAPDOOR = register(
      new TrapDoorBlock(
         "spruce_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_TRAPDOOR = register(
      new TrapDoorBlock(
         "birch_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_TRAPDOOR = register(
      new TrapDoorBlock(
         "jungle_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACACIA_TRAPDOOR = register(
      new TrapDoorBlock(
         "acacia_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_TRAPDOOR = register(
      new TrapDoorBlock(
         "cherry_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_TRAPDOOR = register(
      new TrapDoorBlock(
         "dark_oak_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_TRAPDOOR = register(
      new TrapDoorBlock(
         "pale_oak_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_TRAPDOOR = register(
      new TrapDoorBlock(
         "mangrove_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_TRAPDOOR = register(
      new TrapDoorBlock(
         "bamboo_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STONE_BRICKS = register(new Block("stone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block MOSSY_STONE_BRICKS = register(new Block("mossy_stone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CRACKED_STONE_BRICKS = register(new Block("cracked_stone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CHISELED_STONE_BRICKS = register(
      new Block("chiseled_stone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block PACKED_MUD = register(new Block("packed_mud", Block.builder().destroyTime(1.0F)));
   public static final Block MUD_BRICKS = register(new Block("mud_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block INFESTED_STONE = register(new Block("infested_stone", Block.builder().destroyTime(0.75F)));
   public static final Block INFESTED_COBBLESTONE = register(new Block("infested_cobblestone", Block.builder().destroyTime(1.0F)));
   public static final Block INFESTED_STONE_BRICKS = register(new Block("infested_stone_bricks", Block.builder().destroyTime(0.75F)));
   public static final Block INFESTED_MOSSY_STONE_BRICKS = register(new Block("infested_mossy_stone_bricks", Block.builder().destroyTime(0.75F)));
   public static final Block INFESTED_CRACKED_STONE_BRICKS = register(new Block("infested_cracked_stone_bricks", Block.builder().destroyTime(0.75F)));
   public static final Block INFESTED_CHISELED_STONE_BRICKS = register(new Block("infested_chiseled_stone_bricks", Block.builder().destroyTime(0.75F)));
   public static final Block BROWN_MUSHROOM_BLOCK = register(
      new Block(
         "brown_mushroom_block",
         Block.builder()
            .destroyTime(0.2F)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block RED_MUSHROOM_BLOCK = register(
      new Block(
         "red_mushroom_block",
         Block.builder()
            .destroyTime(0.2F)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block MUSHROOM_STEM = register(
      new Block(
         "mushroom_stem",
         Block.builder()
            .destroyTime(0.2F)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block IRON_BARS = register(
      new Block(
         "iron_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block COPPER_BARS = register(
      new Block(
         "copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block EXPOSED_COPPER_BARS = register(
      new Block(
         "exposed_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WEATHERED_COPPER_BARS = register(
      new Block(
         "weathered_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block OXIDIZED_COPPER_BARS = register(
      new Block(
         "oxidized_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WAXED_COPPER_BARS = register(
      new Block(
         "waxed_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_BARS = register(
      new Block(
         "waxed_exposed_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_BARS = register(
      new Block(
         "waxed_weathered_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_BARS = register(
      new Block(
         "waxed_oxidized_copper_bars",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block IRON_CHAIN = register(
      new Block(
         "iron_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_CHAIN = register(
      new Block(
         "copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_COPPER_CHAIN = register(
      new Block(
         "exposed_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_COPPER_CHAIN = register(
      new Block(
         "weathered_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_COPPER_CHAIN = register(
      new Block(
         "oxidized_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_COPPER_CHAIN = register(
      new Block(
         "waxed_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_CHAIN = register(
      new Block(
         "waxed_exposed_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_CHAIN = register(
      new Block(
         "waxed_weathered_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_CHAIN = register(
      new Block(
         "waxed_oxidized_copper_chain",
         Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F).enumState(Properties.AXIS, Axis.VALUES).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block GLASS_PANE = register(
      new Block(
         "glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block PUMPKIN = register(new Block("pumpkin", Block.builder().destroyTime(1.0F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block MELON = register(new Block("melon", Block.builder().destroyTime(1.0F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block ATTACHED_PUMPKIN_STEM = register(
      new Block(
         "attached_pumpkin_stem",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block ATTACHED_MELON_STEM = register(
      new Block(
         "attached_melon_stem",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block PUMPKIN_STEM = register(new Block("pumpkin_stem", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_7)));
   public static final Block MELON_STEM = register(new Block("melon_stem", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_7)));
   public static final Block VINE = register(
      new Block(
         "vine",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block GLOW_LICHEN = register(
      new Block(
         "glow_lichen",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block RESIN_CLUMP = register(
      new Block(
         "resin_clump",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block OAK_FENCE_GATE = register(
      new Block(
         "oak_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BRICK_STAIRS = register(
      new Block(
         "brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STONE_BRICK_STAIRS = register(
      new Block(
         "stone_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MUD_BRICK_STAIRS = register(
      new Block(
         "mud_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MYCELIUM = register(new Block("mycelium", Block.builder().destroyTime(0.6F).booleanState(Properties.SNOWY)));
   public static final Block LILY_PAD = register(new Block("lily_pad", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block RESIN_BLOCK = register(new Block("resin_block", Block.builder()));
   public static final Block RESIN_BRICKS = register(new Block("resin_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block RESIN_BRICK_STAIRS = register(
      new Block(
         "resin_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RESIN_BRICK_SLAB = register(
      new Block(
         "resin_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RESIN_BRICK_WALL = register(
      new Block(
         "resin_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_RESIN_BRICKS = register(
      new Block("chiseled_resin_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block NETHER_BRICKS = register(new Block("nether_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block NETHER_BRICK_FENCE = register(
      new Block(
         "nether_brick_fence",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block NETHER_BRICK_STAIRS = register(
      new Block(
         "nether_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block NETHER_WART = register(new Block("nether_wart", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_3)));
   public static final Block ENCHANTING_TABLE = register(
      new Block("enchanting_table", Block.builder().setBlockEntity(BlockEntityType.ENCHANTING_TABLE).requiresCorrectToolForDrops().destroyTime(5.0F))
   );
   public static final Block BREWING_STAND = register(
      new Block(
         "brewing_stand",
         Block.builder()
            .setBlockEntity(BlockEntityType.BREWING_STAND)
            .destroyTime(0.5F)
            .booleanState(Properties.HAS_BOTTLE_0)
            .booleanState(Properties.HAS_BOTTLE_1)
            .booleanState(Properties.HAS_BOTTLE_2)
      )
   );
   public static final Block CAULDRON = register(new CauldronBlock("cauldron", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block WATER_CAULDRON = register(
      new CauldronBlock("water_cauldron", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).intState(Properties.LEVEL_CAULDRON))
   );
   public static final Block LAVA_CAULDRON = register(new CauldronBlock("lava_cauldron", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block POWDER_SNOW_CAULDRON = register(
      new CauldronBlock("powder_snow_cauldron", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).intState(Properties.LEVEL_CAULDRON))
   );
   public static final Block END_PORTAL = register(
      new Block("end_portal", Block.builder().setBlockEntity(BlockEntityType.END_PORTAL).destroyTime(-1.0F).pushReaction(PistonBehavior.BLOCK))
   );
   public static final Block END_PORTAL_FRAME = register(
      new Block(
         "end_portal_frame",
         Block.builder()
            .destroyTime(-1.0F)
            .booleanState(Properties.EYE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block END_STONE = register(new Block("end_stone", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DRAGON_EGG = register(new Block("dragon_egg", Block.builder().destroyTime(3.0F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block REDSTONE_LAMP = register(new Block("redstone_lamp", Block.builder().destroyTime(0.3F).booleanState(Properties.LIT)));
   public static final Block COCOA = register(
      new Block(
         "cocoa",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.AGE_2)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block SANDSTONE_STAIRS = register(
      new Block(
         "sandstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(0.8F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EMERALD_ORE = register(new Block("emerald_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_EMERALD_ORE = register(
      new Block("deepslate_emerald_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F))
   );
   public static final Block ENDER_CHEST = register(
      new Block(
         "ender_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.ENDER_CHEST)
            .destroyTime(22.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TRIPWIRE_HOOK = register(
      new Block(
         "tripwire_hook",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.ATTACHED)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block TRIPWIRE = register(
      new Block(
         "tripwire",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.ATTACHED)
            .booleanState(Properties.DISARMED)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block EMERALD_BLOCK = register(new Block("emerald_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block SPRUCE_STAIRS = register(
      new Block(
         "spruce_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIRCH_STAIRS = register(
      new Block(
         "birch_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block JUNGLE_STAIRS = register(
      new Block(
         "jungle_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COMMAND_BLOCK = register(
      new Block(
         "command_block",
         Block.builder()
            .setBlockEntity(BlockEntityType.COMMAND_BLOCK)
            .requiresCorrectToolForDrops()
            .destroyTime(-1.0F)
            .booleanState(Properties.CONDITIONAL)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block BEACON = register(new Block("beacon", Block.builder().setBlockEntity(BlockEntityType.BEACON).destroyTime(3.0F)));
   public static final Block COBBLESTONE_WALL = register(
      new Block(
         "cobblestone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block MOSSY_COBBLESTONE_WALL = register(
      new Block(
         "mossy_cobblestone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block FLOWER_POT = register(new FlowerPotBlock("flower_pot", AIR, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POTTED_TORCHFLOWER = register(
      new FlowerPotBlock("potted_torchflower", TORCHFLOWER, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_OAK_SAPLING = register(
      new FlowerPotBlock("potted_oak_sapling", OAK_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_SPRUCE_SAPLING = register(
      new FlowerPotBlock("potted_spruce_sapling", SPRUCE_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_BIRCH_SAPLING = register(
      new FlowerPotBlock("potted_birch_sapling", BIRCH_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_JUNGLE_SAPLING = register(
      new FlowerPotBlock("potted_jungle_sapling", JUNGLE_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_ACACIA_SAPLING = register(
      new FlowerPotBlock("potted_acacia_sapling", ACACIA_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_CHERRY_SAPLING = register(
      new FlowerPotBlock("potted_cherry_sapling", CHERRY_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_DARK_OAK_SAPLING = register(
      new FlowerPotBlock("potted_dark_oak_sapling", DARK_OAK_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_PALE_OAK_SAPLING = register(
      new FlowerPotBlock("potted_pale_oak_sapling", PALE_OAK_SAPLING, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_MANGROVE_PROPAGULE = register(
      new FlowerPotBlock("potted_mangrove_propagule", MANGROVE_PROPAGULE, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_FERN = register(new FlowerPotBlock("potted_fern", FERN, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POTTED_DANDELION = register(
      new FlowerPotBlock("potted_dandelion", DANDELION, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_GOLDEN_DANDELION = register(
      new FlowerPotBlock("potted_golden_dandelion", GOLDEN_DANDELION, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_POPPY = register(new FlowerPotBlock("potted_poppy", POPPY, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POTTED_BLUE_ORCHID = register(
      new FlowerPotBlock("potted_blue_orchid", BLUE_ORCHID, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_ALLIUM = register(new FlowerPotBlock("potted_allium", ALLIUM, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POTTED_AZURE_BLUET = register(
      new FlowerPotBlock("potted_azure_bluet", AZURE_BLUET, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_RED_TULIP = register(
      new FlowerPotBlock("potted_red_tulip", RED_TULIP, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_ORANGE_TULIP = register(
      new FlowerPotBlock("potted_orange_tulip", ORANGE_TULIP, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_WHITE_TULIP = register(
      new FlowerPotBlock("potted_white_tulip", WHITE_TULIP, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_PINK_TULIP = register(
      new FlowerPotBlock("potted_pink_tulip", PINK_TULIP, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_OXEYE_DAISY = register(
      new FlowerPotBlock("potted_oxeye_daisy", OXEYE_DAISY, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_CORNFLOWER = register(
      new FlowerPotBlock("potted_cornflower", CORNFLOWER, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_LILY_OF_THE_VALLEY = register(
      new FlowerPotBlock("potted_lily_of_the_valley", LILY_OF_THE_VALLEY, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_WITHER_ROSE = register(
      new FlowerPotBlock("potted_wither_rose", WITHER_ROSE, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_RED_MUSHROOM = register(
      new FlowerPotBlock("potted_red_mushroom", RED_MUSHROOM, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_BROWN_MUSHROOM = register(
      new FlowerPotBlock("potted_brown_mushroom", BROWN_MUSHROOM, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_DEAD_BUSH = register(
      new FlowerPotBlock("potted_dead_bush", DEAD_BUSH, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_CACTUS = register(new FlowerPotBlock("potted_cactus", CACTUS, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CARROTS = register(new Block("carrots", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_7)));
   public static final Block POTATOES = register(new Block("potatoes", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_7)));
   public static final Block OAK_BUTTON = register(
      new ButtonBlock(
         "oak_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SPRUCE_BUTTON = register(
      new ButtonBlock(
         "spruce_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BIRCH_BUTTON = register(
      new ButtonBlock(
         "birch_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block JUNGLE_BUTTON = register(
      new ButtonBlock(
         "jungle_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block ACACIA_BUTTON = register(
      new ButtonBlock(
         "acacia_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CHERRY_BUTTON = register(
      new ButtonBlock(
         "cherry_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block DARK_OAK_BUTTON = register(
      new ButtonBlock(
         "dark_oak_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block PALE_OAK_BUTTON = register(
      new ButtonBlock(
         "pale_oak_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block MANGROVE_BUTTON = register(
      new ButtonBlock(
         "mangrove_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BAMBOO_BUTTON = register(
      new ButtonBlock(
         "bamboo_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SKELETON_SKULL = register(
      new SkullBlock(
         "skeleton_skull",
         SkullBlock.Type.SKELETON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block SKELETON_WALL_SKULL = register(
      new WallSkullBlock(
         "skeleton_wall_skull",
         SkullBlock.Type.SKELETON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WITHER_SKELETON_SKULL = register(
      new SkullBlock(
         "wither_skeleton_skull",
         SkullBlock.Type.WITHER_SKELETON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block WITHER_SKELETON_WALL_SKULL = register(
      new WallSkullBlock(
         "wither_skeleton_wall_skull",
         SkullBlock.Type.WITHER_SKELETON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block ZOMBIE_HEAD = register(
      new SkullBlock(
         "zombie_head",
         SkullBlock.Type.ZOMBIE,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block ZOMBIE_WALL_HEAD = register(
      new WallSkullBlock(
         "zombie_wall_head",
         SkullBlock.Type.ZOMBIE,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block PLAYER_HEAD = register(
      new SkullBlock(
         "player_head",
         SkullBlock.Type.PLAYER,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block PLAYER_WALL_HEAD = register(
      new WallSkullBlock(
         "player_wall_head",
         SkullBlock.Type.PLAYER,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CREEPER_HEAD = register(
      new SkullBlock(
         "creeper_head",
         SkullBlock.Type.CREEPER,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block CREEPER_WALL_HEAD = register(
      new WallSkullBlock(
         "creeper_wall_head",
         SkullBlock.Type.CREEPER,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block DRAGON_HEAD = register(
      new SkullBlock(
         "dragon_head",
         SkullBlock.Type.DRAGON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block DRAGON_WALL_HEAD = register(
      new WallSkullBlock(
         "dragon_wall_head",
         SkullBlock.Type.DRAGON,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block PIGLIN_HEAD = register(
      new SkullBlock(
         "piglin_head",
         SkullBlock.Type.PIGLIN,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.POWERED)
            .intState(Properties.ROTATION_16)
      )
   );
   public static final Block PIGLIN_WALL_HEAD = register(
      new WallSkullBlock(
         "piglin_wall_head",
         SkullBlock.Type.PIGLIN,
         Block.builder()
            .setBlockEntity(BlockEntityType.SKULL)
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block ANVIL = register(
      new Block(
         "anvil",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block CHIPPED_ANVIL = register(
      new Block(
         "chipped_anvil",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block DAMAGED_ANVIL = register(
      new Block(
         "damaged_anvil",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block TRAPPED_CHEST = register(
      new ChestBlock(
         "trapped_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.TRAPPED_CHEST)
            .destroyTime(2.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = register(
      new Block("light_weighted_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).intState(Properties.POWER))
   );
   public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = register(
      new Block("heavy_weighted_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).intState(Properties.POWER))
   );
   public static final Block COMPARATOR = register(
      new Block(
         "comparator",
         Block.builder()
            .setBlockEntity(BlockEntityType.COMPARATOR)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.MODE_COMPARATOR)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block DAYLIGHT_DETECTOR = register(
      new Block(
         "daylight_detector",
         Block.builder().setBlockEntity(BlockEntityType.DAYLIGHT_DETECTOR).destroyTime(0.2F).booleanState(Properties.INVERTED).intState(Properties.POWER)
      )
   );
   public static final Block REDSTONE_BLOCK = register(new Block("redstone_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block NETHER_QUARTZ_ORE = register(new Block("nether_quartz_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block HOPPER = register(
      new Block(
         "hopper",
         Block.builder()
            .setBlockEntity(BlockEntityType.HOPPER)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .booleanState(Properties.ENABLED)
            .enumState(Properties.FACING_HOPPER, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block QUARTZ_BLOCK = register(new Block("quartz_block", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block CHISELED_QUARTZ_BLOCK = register(
      new Block("chiseled_quartz_block", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F))
   );
   public static final Block QUARTZ_PILLAR = register(
      new Block("quartz_pillar", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block QUARTZ_STAIRS = register(
      new Block(
         "quartz_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(0.8F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ACTIVATOR_RAIL = register(
      new Block(
         "activator_rail",
         Block.builder().destroyTime(0.7F).booleanState(Properties.POWERED).enumState(Properties.RAIL_SHAPE_STRAIGHT).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DROPPER = register(
      new Block(
         "dropper",
         Block.builder()
            .setBlockEntity(BlockEntityType.DROPPER)
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.TRIGGERED)
      )
   );
   public static final Block WHITE_TERRACOTTA = register(new Block("white_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block ORANGE_TERRACOTTA = register(new Block("orange_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block MAGENTA_TERRACOTTA = register(new Block("magenta_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block LIGHT_BLUE_TERRACOTTA = register(
      new Block("light_blue_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F))
   );
   public static final Block YELLOW_TERRACOTTA = register(new Block("yellow_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block LIME_TERRACOTTA = register(new Block("lime_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block PINK_TERRACOTTA = register(new Block("pink_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block GRAY_TERRACOTTA = register(new Block("gray_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block LIGHT_GRAY_TERRACOTTA = register(
      new Block("light_gray_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F))
   );
   public static final Block CYAN_TERRACOTTA = register(new Block("cyan_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block PURPLE_TERRACOTTA = register(new Block("purple_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block BLUE_TERRACOTTA = register(new Block("blue_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block BROWN_TERRACOTTA = register(new Block("brown_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block GREEN_TERRACOTTA = register(new Block("green_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block RED_TERRACOTTA = register(new Block("red_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block BLACK_TERRACOTTA = register(new Block("black_terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block WHITE_STAINED_GLASS_PANE = register(
      new Block(
         "white_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block ORANGE_STAINED_GLASS_PANE = register(
      new Block(
         "orange_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block MAGENTA_STAINED_GLASS_PANE = register(
      new Block(
         "magenta_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block LIGHT_BLUE_STAINED_GLASS_PANE = register(
      new Block(
         "light_blue_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block YELLOW_STAINED_GLASS_PANE = register(
      new Block(
         "yellow_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block LIME_STAINED_GLASS_PANE = register(
      new Block(
         "lime_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block PINK_STAINED_GLASS_PANE = register(
      new Block(
         "pink_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block GRAY_STAINED_GLASS_PANE = register(
      new Block(
         "gray_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block LIGHT_GRAY_STAINED_GLASS_PANE = register(
      new Block(
         "light_gray_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block CYAN_STAINED_GLASS_PANE = register(
      new Block(
         "cyan_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block PURPLE_STAINED_GLASS_PANE = register(
      new Block(
         "purple_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block BLUE_STAINED_GLASS_PANE = register(
      new Block(
         "blue_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block BROWN_STAINED_GLASS_PANE = register(
      new Block(
         "brown_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block GREEN_STAINED_GLASS_PANE = register(
      new Block(
         "green_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block RED_STAINED_GLASS_PANE = register(
      new Block(
         "red_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block BLACK_STAINED_GLASS_PANE = register(
      new Block(
         "black_stained_glass_pane",
         Block.builder()
            .destroyTime(0.3F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block ACACIA_STAIRS = register(
      new Block(
         "acacia_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CHERRY_STAIRS = register(
      new Block(
         "cherry_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_OAK_STAIRS = register(
      new Block(
         "dark_oak_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PALE_OAK_STAIRS = register(
      new Block(
         "pale_oak_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MANGROVE_STAIRS = register(
      new Block(
         "mangrove_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_STAIRS = register(
      new Block(
         "bamboo_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BAMBOO_MOSAIC_STAIRS = register(
      new Block(
         "bamboo_mosaic_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SLIME_BLOCK = register(new Block("slime_block", Block.builder()));
   public static final Block BARRIER = register(
      new Block("barrier", Block.builder().destroyTime(-1.0F).pushReaction(PistonBehavior.BLOCK).booleanState(Properties.WATERLOGGED))
   );
   public static final Block LIGHT = register(
      new Block("light", Block.builder().destroyTime(-1.0F).intState(Properties.LEVEL).booleanState(Properties.WATERLOGGED))
   );
   public static final Block IRON_TRAPDOOR = register(
      new TrapDoorBlock(
         "iron_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(5.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PRISMARINE = register(new Block("prismarine", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block PRISMARINE_BRICKS = register(new Block("prismarine_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block DARK_PRISMARINE = register(new Block("dark_prismarine", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block PRISMARINE_STAIRS = register(
      new Block(
         "prismarine_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PRISMARINE_BRICK_STAIRS = register(
      new Block(
         "prismarine_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_PRISMARINE_STAIRS = register(
      new Block(
         "dark_prismarine_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PRISMARINE_SLAB = register(
      new Block(
         "prismarine_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PRISMARINE_BRICK_SLAB = register(
      new Block(
         "prismarine_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DARK_PRISMARINE_SLAB = register(
      new Block(
         "dark_prismarine_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SEA_LANTERN = register(new Block("sea_lantern", Block.builder().destroyTime(0.3F)));
   public static final Block HAY_BLOCK = register(new Block("hay_block", Block.builder().destroyTime(0.5F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block WHITE_CARPET = register(new Block("white_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block ORANGE_CARPET = register(new Block("orange_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block MAGENTA_CARPET = register(new Block("magenta_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block LIGHT_BLUE_CARPET = register(new Block("light_blue_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block YELLOW_CARPET = register(new Block("yellow_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block LIME_CARPET = register(new Block("lime_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block PINK_CARPET = register(new Block("pink_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block GRAY_CARPET = register(new Block("gray_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block LIGHT_GRAY_CARPET = register(new Block("light_gray_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block CYAN_CARPET = register(new Block("cyan_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block PURPLE_CARPET = register(new Block("purple_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block BLUE_CARPET = register(new Block("blue_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block BROWN_CARPET = register(new Block("brown_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block GREEN_CARPET = register(new Block("green_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block RED_CARPET = register(new Block("red_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block BLACK_CARPET = register(new Block("black_carpet", Block.builder().destroyTime(0.1F)));
   public static final Block TERRACOTTA = register(new Block("terracotta", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block COAL_BLOCK = register(new Block("coal_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block PACKED_ICE = register(new Block("packed_ice", Block.builder().destroyTime(0.5F)));
   public static final Block SUNFLOWER = register(
      new Block("sunflower", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block LILAC = register(new Block("lilac", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF)));
   public static final Block ROSE_BUSH = register(
      new Block("rose_bush", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block PEONY = register(new Block("peony", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF)));
   public static final Block TALL_GRASS = register(
      new Block("tall_grass", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block LARGE_FERN = register(
      new Block("large_fern", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block WHITE_BANNER = register(
      new BannerBlock("white_banner", 0, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block ORANGE_BANNER = register(
      new BannerBlock("orange_banner", 1, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block MAGENTA_BANNER = register(
      new BannerBlock("magenta_banner", 2, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block LIGHT_BLUE_BANNER = register(
      new BannerBlock("light_blue_banner", 3, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block YELLOW_BANNER = register(
      new BannerBlock("yellow_banner", 4, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block LIME_BANNER = register(
      new BannerBlock("lime_banner", 5, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block PINK_BANNER = register(
      new BannerBlock("pink_banner", 6, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block GRAY_BANNER = register(
      new BannerBlock("gray_banner", 7, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block LIGHT_GRAY_BANNER = register(
      new BannerBlock("light_gray_banner", 8, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block CYAN_BANNER = register(
      new BannerBlock("cyan_banner", 9, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block PURPLE_BANNER = register(
      new BannerBlock("purple_banner", 10, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block BLUE_BANNER = register(
      new BannerBlock("blue_banner", 11, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block BROWN_BANNER = register(
      new BannerBlock("brown_banner", 12, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block GREEN_BANNER = register(
      new BannerBlock("green_banner", 13, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block RED_BANNER = register(
      new BannerBlock("red_banner", 14, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block BLACK_BANNER = register(
      new BannerBlock("black_banner", 15, Block.builder().setBlockEntity(BlockEntityType.BANNER).destroyTime(1.0F).intState(Properties.ROTATION_16))
   );
   public static final Block WHITE_WALL_BANNER = register(
      new BannerBlock(
         "white_wall_banner",
         0,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block ORANGE_WALL_BANNER = register(
      new BannerBlock(
         "orange_wall_banner",
         1,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block MAGENTA_WALL_BANNER = register(
      new BannerBlock(
         "magenta_wall_banner",
         2,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIGHT_BLUE_WALL_BANNER = register(
      new BannerBlock(
         "light_blue_wall_banner",
         3,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block YELLOW_WALL_BANNER = register(
      new BannerBlock(
         "yellow_wall_banner",
         4,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIME_WALL_BANNER = register(
      new BannerBlock(
         "lime_wall_banner",
         5,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block PINK_WALL_BANNER = register(
      new BannerBlock(
         "pink_wall_banner",
         6,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block GRAY_WALL_BANNER = register(
      new BannerBlock(
         "gray_wall_banner",
         7,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIGHT_GRAY_WALL_BANNER = register(
      new BannerBlock(
         "light_gray_wall_banner",
         8,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block CYAN_WALL_BANNER = register(
      new BannerBlock(
         "cyan_wall_banner",
         9,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block PURPLE_WALL_BANNER = register(
      new BannerBlock(
         "purple_wall_banner",
         10,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BLUE_WALL_BANNER = register(
      new BannerBlock(
         "blue_wall_banner",
         11,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BROWN_WALL_BANNER = register(
      new BannerBlock(
         "brown_wall_banner",
         12,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block GREEN_WALL_BANNER = register(
      new BannerBlock(
         "green_wall_banner",
         13,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block RED_WALL_BANNER = register(
      new BannerBlock(
         "red_wall_banner",
         14,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BLACK_WALL_BANNER = register(
      new BannerBlock(
         "black_wall_banner",
         15,
         Block.builder()
            .setBlockEntity(BlockEntityType.BANNER)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block RED_SANDSTONE = register(new Block("red_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block CHISELED_RED_SANDSTONE = register(
      new Block("chiseled_red_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F))
   );
   public static final Block CUT_RED_SANDSTONE = register(new Block("cut_red_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block RED_SANDSTONE_STAIRS = register(
      new Block(
         "red_sandstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(0.8F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OAK_SLAB = register(
      new Block("oak_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block SPRUCE_SLAB = register(
      new Block("spruce_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BIRCH_SLAB = register(
      new Block("birch_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block JUNGLE_SLAB = register(
      new Block("jungle_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block ACACIA_SLAB = register(
      new Block("acacia_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block CHERRY_SLAB = register(
      new Block("cherry_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block DARK_OAK_SLAB = register(
      new Block("dark_oak_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block PALE_OAK_SLAB = register(
      new Block("pale_oak_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block MANGROVE_SLAB = register(
      new Block("mangrove_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BAMBOO_SLAB = register(
      new Block("bamboo_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BAMBOO_MOSAIC_SLAB = register(
      new Block("bamboo_mosaic_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block STONE_SLAB = register(
      new Block(
         "stone_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_STONE_SLAB = register(
      new Block(
         "smooth_stone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SANDSTONE_SLAB = register(
      new Block(
         "sandstone_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CUT_SANDSTONE_SLAB = register(
      new Block(
         "cut_sandstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PETRIFIED_OAK_SLAB = register(
      new Block(
         "petrified_oak_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COBBLESTONE_SLAB = register(
      new Block(
         "cobblestone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BRICK_SLAB = register(
      new Block(
         "brick_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STONE_BRICK_SLAB = register(
      new Block(
         "stone_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MUD_BRICK_SLAB = register(
      new Block(
         "mud_brick_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block NETHER_BRICK_SLAB = register(
      new Block(
         "nether_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block QUARTZ_SLAB = register(
      new Block(
         "quartz_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RED_SANDSTONE_SLAB = register(
      new Block(
         "red_sandstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CUT_RED_SANDSTONE_SLAB = register(
      new Block(
         "cut_red_sandstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PURPUR_SLAB = register(
      new Block(
         "purpur_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_STONE = register(new Block("smooth_stone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block SMOOTH_SANDSTONE = register(new Block("smooth_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block SMOOTH_QUARTZ = register(new Block("smooth_quartz", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block SMOOTH_RED_SANDSTONE = register(new Block("smooth_red_sandstone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block SPRUCE_FENCE_GATE = register(
      new Block(
         "spruce_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BIRCH_FENCE_GATE = register(
      new Block(
         "birch_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block JUNGLE_FENCE_GATE = register(
      new Block(
         "jungle_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block ACACIA_FENCE_GATE = register(
      new Block(
         "acacia_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CHERRY_FENCE_GATE = register(
      new Block(
         "cherry_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block DARK_OAK_FENCE_GATE = register(
      new Block(
         "dark_oak_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block PALE_OAK_FENCE_GATE = register(
      new Block(
         "pale_oak_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block MANGROVE_FENCE_GATE = register(
      new Block(
         "mangrove_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BAMBOO_FENCE_GATE = register(
      new Block(
         "bamboo_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SPRUCE_FENCE = register(
      new Block(
         "spruce_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block BIRCH_FENCE = register(
      new Block(
         "birch_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block JUNGLE_FENCE = register(
      new Block(
         "jungle_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block ACACIA_FENCE = register(
      new Block(
         "acacia_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block CHERRY_FENCE = register(
      new Block(
         "cherry_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block DARK_OAK_FENCE = register(
      new Block(
         "dark_oak_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block PALE_OAK_FENCE = register(
      new Block(
         "pale_oak_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block MANGROVE_FENCE = register(
      new Block(
         "mangrove_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block BAMBOO_FENCE = register(
      new Block(
         "bamboo_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block SPRUCE_DOOR = register(
      new DoorBlock(
         "spruce_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BIRCH_DOOR = register(
      new DoorBlock(
         "birch_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block JUNGLE_DOOR = register(
      new DoorBlock(
         "jungle_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block ACACIA_DOOR = register(
      new DoorBlock(
         "acacia_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CHERRY_DOOR = register(
      new DoorBlock(
         "cherry_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block DARK_OAK_DOOR = register(
      new DoorBlock(
         "dark_oak_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block PALE_OAK_DOOR = register(
      new DoorBlock(
         "pale_oak_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block MANGROVE_DOOR = register(
      new DoorBlock(
         "mangrove_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block BAMBOO_DOOR = register(
      new DoorBlock(
         "bamboo_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block END_ROD = register(
      new Block(
         "end_rod",
         Block.builder().enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block CHORUS_PLANT = register(
      new Block(
         "chorus_plant",
         Block.builder()
            .destroyTime(0.4F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block CHORUS_FLOWER = register(
      new Block("chorus_flower", Block.builder().destroyTime(0.4F).pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_5))
   );
   public static final Block PURPUR_BLOCK = register(new Block("purpur_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block PURPUR_PILLAR = register(
      new Block("purpur_pillar", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block PURPUR_STAIRS = register(
      new Block(
         "purpur_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block END_STONE_BRICKS = register(new Block("end_stone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block TORCHFLOWER_CROP = register(
      new Block("torchflower_crop", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_1))
   );
   public static final Block PITCHER_CROP = register(
      new Block("pitcher_crop", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_4).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block PITCHER_PLANT = register(
      new Block("pitcher_plant", Block.builder().pushReaction(PistonBehavior.DESTROY).enumState(Properties.DOUBLE_BLOCK_HALF))
   );
   public static final Block BEETROOTS = register(new Block("beetroots", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_3)));
   public static final Block DIRT_PATH = register(new Block("dirt_path", Block.builder().destroyTime(0.65F)));
   public static final Block END_GATEWAY = register(
      new Block("end_gateway", Block.builder().setBlockEntity(BlockEntityType.END_GATEWAY).destroyTime(-1.0F).pushReaction(PistonBehavior.BLOCK))
   );
   public static final Block REPEATING_COMMAND_BLOCK = register(
      new Block(
         "repeating_command_block",
         Block.builder()
            .setBlockEntity(BlockEntityType.COMMAND_BLOCK)
            .requiresCorrectToolForDrops()
            .destroyTime(-1.0F)
            .booleanState(Properties.CONDITIONAL)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block CHAIN_COMMAND_BLOCK = register(
      new Block(
         "chain_command_block",
         Block.builder()
            .setBlockEntity(BlockEntityType.COMMAND_BLOCK)
            .requiresCorrectToolForDrops()
            .destroyTime(-1.0F)
            .booleanState(Properties.CONDITIONAL)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block FROSTED_ICE = register(new Block("frosted_ice", Block.builder().destroyTime(0.5F).intState(Properties.AGE_3)));
   public static final Block MAGMA_BLOCK = register(new Block("magma_block", Block.builder().requiresCorrectToolForDrops().destroyTime(0.5F)));
   public static final Block NETHER_WART_BLOCK = register(new Block("nether_wart_block", Block.builder().destroyTime(1.0F)));
   public static final Block RED_NETHER_BRICKS = register(new Block("red_nether_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block BONE_BLOCK = register(
      new Block("bone_block", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block STRUCTURE_VOID = register(new Block("structure_void", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block OBSERVER = register(
      new Block(
         "observer",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block WHITE_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "white_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block ORANGE_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "orange_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block MAGENTA_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "magenta_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block LIGHT_BLUE_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "light_blue_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block YELLOW_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "yellow_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block LIME_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "lime_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block PINK_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "pink_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block GRAY_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "gray_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block LIGHT_GRAY_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "light_gray_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block CYAN_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "cyan_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block PURPLE_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "purple_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block BLUE_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "blue_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block BROWN_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "brown_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block GREEN_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "green_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block RED_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "red_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block BLACK_SHULKER_BOX = register(
      new ShulkerBoxBlock(
         "black_shulker_box",
         Block.builder()
            .setBlockEntity(BlockEntityType.SHULKER_BOX)
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
      )
   );
   public static final Block WHITE_GLAZED_TERRACOTTA = register(
      new Block(
         "white_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block ORANGE_GLAZED_TERRACOTTA = register(
      new Block(
         "orange_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block MAGENTA_GLAZED_TERRACOTTA = register(
      new Block(
         "magenta_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIGHT_BLUE_GLAZED_TERRACOTTA = register(
      new Block(
         "light_blue_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block YELLOW_GLAZED_TERRACOTTA = register(
      new Block(
         "yellow_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIME_GLAZED_TERRACOTTA = register(
      new Block(
         "lime_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block PINK_GLAZED_TERRACOTTA = register(
      new Block(
         "pink_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block GRAY_GLAZED_TERRACOTTA = register(
      new Block(
         "gray_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LIGHT_GRAY_GLAZED_TERRACOTTA = register(
      new Block(
         "light_gray_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block CYAN_GLAZED_TERRACOTTA = register(
      new Block(
         "cyan_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block PURPLE_GLAZED_TERRACOTTA = register(
      new Block(
         "purple_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BLUE_GLAZED_TERRACOTTA = register(
      new Block(
         "blue_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BROWN_GLAZED_TERRACOTTA = register(
      new Block(
         "brown_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block GREEN_GLAZED_TERRACOTTA = register(
      new Block(
         "green_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block RED_GLAZED_TERRACOTTA = register(
      new Block(
         "red_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BLACK_GLAZED_TERRACOTTA = register(
      new Block(
         "black_glazed_terracotta",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.4F)
            .pushReaction(PistonBehavior.PUSH_ONLY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block WHITE_CONCRETE = register(new Block("white_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block ORANGE_CONCRETE = register(new Block("orange_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block MAGENTA_CONCRETE = register(new Block("magenta_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block LIGHT_BLUE_CONCRETE = register(new Block("light_blue_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block YELLOW_CONCRETE = register(new Block("yellow_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block LIME_CONCRETE = register(new Block("lime_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block PINK_CONCRETE = register(new Block("pink_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block GRAY_CONCRETE = register(new Block("gray_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block LIGHT_GRAY_CONCRETE = register(new Block("light_gray_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block CYAN_CONCRETE = register(new Block("cyan_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block PURPLE_CONCRETE = register(new Block("purple_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block BLUE_CONCRETE = register(new Block("blue_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block BROWN_CONCRETE = register(new Block("brown_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block GREEN_CONCRETE = register(new Block("green_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block RED_CONCRETE = register(new Block("red_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block BLACK_CONCRETE = register(new Block("black_concrete", Block.builder().requiresCorrectToolForDrops().destroyTime(1.8F)));
   public static final Block WHITE_CONCRETE_POWDER = register(new Block("white_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block ORANGE_CONCRETE_POWDER = register(new Block("orange_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block MAGENTA_CONCRETE_POWDER = register(new Block("magenta_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block LIGHT_BLUE_CONCRETE_POWDER = register(new Block("light_blue_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block YELLOW_CONCRETE_POWDER = register(new Block("yellow_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block LIME_CONCRETE_POWDER = register(new Block("lime_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block PINK_CONCRETE_POWDER = register(new Block("pink_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block GRAY_CONCRETE_POWDER = register(new Block("gray_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block LIGHT_GRAY_CONCRETE_POWDER = register(new Block("light_gray_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block CYAN_CONCRETE_POWDER = register(new Block("cyan_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block PURPLE_CONCRETE_POWDER = register(new Block("purple_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block BLUE_CONCRETE_POWDER = register(new Block("blue_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block BROWN_CONCRETE_POWDER = register(new Block("brown_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block GREEN_CONCRETE_POWDER = register(new Block("green_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block RED_CONCRETE_POWDER = register(new Block("red_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block BLACK_CONCRETE_POWDER = register(new Block("black_concrete_powder", Block.builder().destroyTime(0.5F)));
   public static final Block KELP = register(new Block("kelp", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_25)));
   public static final Block KELP_PLANT = register(new Block("kelp_plant", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block DRIED_KELP_BLOCK = register(new Block("dried_kelp_block", Block.builder().destroyTime(0.5F)));
   public static final Block TURTLE_EGG = register(
      new Block("turtle_egg", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).intState(Properties.EGGS).intState(Properties.HATCH))
   );
   public static final Block SNIFFER_EGG = register(new Block("sniffer_egg", Block.builder().destroyTime(0.5F).intState(Properties.HATCH)));
   public static final Block DRIED_GHAST = register(
      new Block(
         "dried_ghast",
         Block.builder()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.DRIED_GHAST_HYDRATION_LEVELS)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEAD_TUBE_CORAL_BLOCK = register(
      new Block("dead_tube_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block DEAD_BRAIN_CORAL_BLOCK = register(
      new Block("dead_brain_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block DEAD_BUBBLE_CORAL_BLOCK = register(
      new Block("dead_bubble_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block DEAD_FIRE_CORAL_BLOCK = register(
      new Block("dead_fire_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block DEAD_HORN_CORAL_BLOCK = register(
      new Block("dead_horn_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block TUBE_CORAL_BLOCK = register(new Block("tube_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block BRAIN_CORAL_BLOCK = register(new Block("brain_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block BUBBLE_CORAL_BLOCK = register(new Block("bubble_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block FIRE_CORAL_BLOCK = register(new Block("fire_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block HORN_CORAL_BLOCK = register(new Block("horn_coral_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block DEAD_TUBE_CORAL = register(
      new Block("dead_tube_coral", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_BRAIN_CORAL = register(
      new Block("dead_brain_coral", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_BUBBLE_CORAL = register(
      new Block("dead_bubble_coral", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_FIRE_CORAL = register(
      new Block("dead_fire_coral", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_HORN_CORAL = register(
      new Block("dead_horn_coral", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block TUBE_CORAL = register(
      new Block("tube_coral", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BRAIN_CORAL = register(
      new Block("brain_coral", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BUBBLE_CORAL = register(
      new Block("bubble_coral", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block FIRE_CORAL = register(
      new Block("fire_coral", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block HORN_CORAL = register(
      new Block("horn_coral", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_TUBE_CORAL_FAN = register(
      new Block("dead_tube_coral_fan", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_BRAIN_CORAL_FAN = register(
      new Block("dead_brain_coral_fan", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_BUBBLE_CORAL_FAN = register(
      new Block("dead_bubble_coral_fan", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_FIRE_CORAL_FAN = register(
      new Block("dead_fire_coral_fan", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_HORN_CORAL_FAN = register(
      new Block("dead_horn_coral_fan", Block.builder().requiresCorrectToolForDrops().booleanState(Properties.WATERLOGGED))
   );
   public static final Block TUBE_CORAL_FAN = register(
      new Block("tube_coral_fan", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BRAIN_CORAL_FAN = register(
      new Block("brain_coral_fan", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BUBBLE_CORAL_FAN = register(
      new Block("bubble_coral_fan", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block FIRE_CORAL_FAN = register(
      new Block("fire_coral_fan", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block HORN_CORAL_FAN = register(
      new Block("horn_coral_fan", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block DEAD_TUBE_CORAL_WALL_FAN = register(
      new Block(
         "dead_tube_coral_wall_fan",
         Block.builder()
            .requiresCorrectToolForDrops()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEAD_BRAIN_CORAL_WALL_FAN = register(
      new Block(
         "dead_brain_coral_wall_fan",
         Block.builder()
            .requiresCorrectToolForDrops()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEAD_BUBBLE_CORAL_WALL_FAN = register(
      new Block(
         "dead_bubble_coral_wall_fan",
         Block.builder()
            .requiresCorrectToolForDrops()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEAD_FIRE_CORAL_WALL_FAN = register(
      new Block(
         "dead_fire_coral_wall_fan",
         Block.builder()
            .requiresCorrectToolForDrops()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEAD_HORN_CORAL_WALL_FAN = register(
      new Block(
         "dead_horn_coral_wall_fan",
         Block.builder()
            .requiresCorrectToolForDrops()
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUBE_CORAL_WALL_FAN = register(
      new Block(
         "tube_coral_wall_fan",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BRAIN_CORAL_WALL_FAN = register(
      new Block(
         "brain_coral_wall_fan",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BUBBLE_CORAL_WALL_FAN = register(
      new Block(
         "bubble_coral_wall_fan",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block FIRE_CORAL_WALL_FAN = register(
      new Block(
         "fire_coral_wall_fan",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block HORN_CORAL_WALL_FAN = register(
      new Block(
         "horn_coral_wall_fan",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SEA_PICKLE = register(
      new Block("sea_pickle", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.PICKLES).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BLUE_ICE = register(new Block("blue_ice", Block.builder().destroyTime(2.8F)));
   public static final Block CONDUIT = register(
      new Block("conduit", Block.builder().setBlockEntity(BlockEntityType.CONDUIT).destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block BAMBOO_SAPLING = register(new Block("bamboo_sapling", Block.builder().destroyTime(1.0F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block BAMBOO = register(
      new Block(
         "bamboo",
         Block.builder()
            .destroyTime(1.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.AGE_1)
            .enumState(Properties.BAMBOO_LEAVES)
            .intState(Properties.STAGE)
      )
   );
   public static final Block POTTED_BAMBOO = register(new FlowerPotBlock("potted_bamboo", BAMBOO, Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block VOID_AIR = register(new Block("void_air", Block.builder()));
   public static final Block CAVE_AIR = register(new Block("cave_air", Block.builder()));
   public static final Block BUBBLE_COLUMN = register(
      new Block("bubble_column", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.DRAG))
   );
   public static final Block POLISHED_GRANITE_STAIRS = register(
      new Block(
         "polished_granite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_RED_SANDSTONE_STAIRS = register(
      new Block(
         "smooth_red_sandstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MOSSY_STONE_BRICK_STAIRS = register(
      new Block(
         "mossy_stone_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_DIORITE_STAIRS = register(
      new Block(
         "polished_diorite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MOSSY_COBBLESTONE_STAIRS = register(
      new Block(
         "mossy_cobblestone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block END_STONE_BRICK_STAIRS = register(
      new Block(
         "end_stone_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STONE_STAIRS = register(
      new Block(
         "stone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_SANDSTONE_STAIRS = register(
      new Block(
         "smooth_sandstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_QUARTZ_STAIRS = register(
      new Block(
         "smooth_quartz_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block GRANITE_STAIRS = register(
      new Block(
         "granite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ANDESITE_STAIRS = register(
      new Block(
         "andesite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RED_NETHER_BRICK_STAIRS = register(
      new Block(
         "red_nether_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_ANDESITE_STAIRS = register(
      new Block(
         "polished_andesite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DIORITE_STAIRS = register(
      new Block(
         "diorite_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_GRANITE_SLAB = register(
      new Block(
         "polished_granite_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_RED_SANDSTONE_SLAB = register(
      new Block(
         "smooth_red_sandstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MOSSY_STONE_BRICK_SLAB = register(
      new Block(
         "mossy_stone_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_DIORITE_SLAB = register(
      new Block(
         "polished_diorite_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MOSSY_COBBLESTONE_SLAB = register(
      new Block(
         "mossy_cobblestone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block END_STONE_BRICK_SLAB = register(
      new Block(
         "end_stone_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_SANDSTONE_SLAB = register(
      new Block(
         "smooth_sandstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMOOTH_QUARTZ_SLAB = register(
      new Block(
         "smooth_quartz_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block GRANITE_SLAB = register(
      new Block(
         "granite_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ANDESITE_SLAB = register(
      new Block(
         "andesite_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RED_NETHER_BRICK_SLAB = register(
      new Block(
         "red_nether_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_ANDESITE_SLAB = register(
      new Block(
         "polished_andesite_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DIORITE_SLAB = register(
      new Block(
         "diorite_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BRICK_WALL = register(
      new Block(
         "brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block PRISMARINE_WALL = register(
      new Block(
         "prismarine_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block RED_SANDSTONE_WALL = register(
      new Block(
         "red_sandstone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(0.8F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block MOSSY_STONE_BRICK_WALL = register(
      new Block(
         "mossy_stone_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block GRANITE_WALL = register(
      new Block(
         "granite_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block STONE_BRICK_WALL = register(
      new Block(
         "stone_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block MUD_BRICK_WALL = register(
      new Block(
         "mud_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block NETHER_BRICK_WALL = register(
      new Block(
         "nether_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block ANDESITE_WALL = register(
      new Block(
         "andesite_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block RED_NETHER_BRICK_WALL = register(
      new Block(
         "red_nether_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block SANDSTONE_WALL = register(
      new Block(
         "sandstone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(0.8F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block END_STONE_BRICK_WALL = register(
      new Block(
         "end_stone_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block DIORITE_WALL = register(
      new Block(
         "diorite_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block SCAFFOLDING = register(
      new Block(
         "scaffolding",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.BOTTOM)
            .intState(Properties.STABILITY_DISTANCE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LOOM = register(
      new Block(
         "loom", Block.builder().destroyTime(2.5F).enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BARREL = register(
      new Block(
         "barrel",
         Block.builder()
            .setBlockEntity(BlockEntityType.BARREL)
            .destroyTime(2.5F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.OPEN)
      )
   );
   public static final Block SMOKER = register(
      new Block(
         "smoker",
         Block.builder()
            .setBlockEntity(BlockEntityType.SMOKER)
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
      )
   );
   public static final Block BLAST_FURNACE = register(
      new Block(
         "blast_furnace",
         Block.builder()
            .setBlockEntity(BlockEntityType.BLAST_FURNACE)
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
      )
   );
   public static final Block CARTOGRAPHY_TABLE = register(new Block("cartography_table", Block.builder().destroyTime(2.5F)));
   public static final Block FLETCHING_TABLE = register(new Block("fletching_table", Block.builder().destroyTime(2.5F)));
   public static final Block GRINDSTONE = register(
      new Block(
         "grindstone",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .pushReaction(PistonBehavior.BLOCK)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block LECTERN = register(
      new LecternBlock(
         "lectern",
         Block.builder()
            .setBlockEntity(BlockEntityType.LECTERN)
            .destroyTime(2.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.HAS_BOOK)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block SMITHING_TABLE = register(new Block("smithing_table", Block.builder().destroyTime(2.5F)));
   public static final Block STONECUTTER = register(
      new Block(
         "stonecutter",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
      )
   );
   public static final Block BELL = register(
      new Block(
         "bell",
         Block.builder()
            .setBlockEntity(BlockEntityType.BELL)
            .destroyTime(5.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.BELL_ATTACHMENT)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block LANTERN = register(
      new Block(
         "lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SOUL_LANTERN = register(
      new Block(
         "soul_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_LANTERN = register(
      new Block(
         "copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_COPPER_LANTERN = register(
      new Block(
         "exposed_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_COPPER_LANTERN = register(
      new Block(
         "weathered_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_COPPER_LANTERN = register(
      new Block(
         "oxidized_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_COPPER_LANTERN = register(
      new Block(
         "waxed_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_LANTERN = register(
      new Block(
         "waxed_exposed_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_LANTERN = register(
      new Block(
         "waxed_weathered_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_LANTERN = register(
      new Block(
         "waxed_oxidized_copper_lantern",
         Block.builder().destroyTime(3.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.HANGING).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CAMPFIRE = register(
      new Block(
         "campfire",
         Block.builder()
            .setBlockEntity(BlockEntityType.CAMPFIRE)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
            .booleanState(Properties.SIGNAL_FIRE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SOUL_CAMPFIRE = register(
      new Block(
         "soul_campfire",
         Block.builder()
            .setBlockEntity(BlockEntityType.CAMPFIRE)
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.LIT)
            .booleanState(Properties.SIGNAL_FIRE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SWEET_BERRY_BUSH = register(
      new Block("sweet_berry_bush", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_3))
   );
   public static final Block WARPED_STEM = register(new Block("warped_stem", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_WARPED_STEM = register(
      new Block("stripped_warped_stem", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block WARPED_HYPHAE = register(new Block("warped_hyphae", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_WARPED_HYPHAE = register(
      new Block("stripped_warped_hyphae", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block WARPED_NYLIUM = register(new Block("warped_nylium", Block.builder().requiresCorrectToolForDrops().destroyTime(0.4F)));
   public static final Block WARPED_FUNGUS = register(new Block("warped_fungus", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block WARPED_WART_BLOCK = register(new Block("warped_wart_block", Block.builder().destroyTime(1.0F)));
   public static final Block WARPED_ROOTS = register(new Block("warped_roots", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block NETHER_SPROUTS = register(new Block("nether_sprouts", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CRIMSON_STEM = register(new Block("crimson_stem", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_CRIMSON_STEM = register(
      new Block("stripped_crimson_stem", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block CRIMSON_HYPHAE = register(new Block("crimson_hyphae", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block STRIPPED_CRIMSON_HYPHAE = register(
      new Block("stripped_crimson_hyphae", Block.builder().destroyTime(2.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block CRIMSON_NYLIUM = register(new Block("crimson_nylium", Block.builder().requiresCorrectToolForDrops().destroyTime(0.4F)));
   public static final Block CRIMSON_FUNGUS = register(new Block("crimson_fungus", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block SHROOMLIGHT = register(new Block("shroomlight", Block.builder().destroyTime(1.0F)));
   public static final Block WEEPING_VINES = register(
      new Block("weeping_vines", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_25))
   );
   public static final Block WEEPING_VINES_PLANT = register(new Block("weeping_vines_plant", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block TWISTING_VINES = register(
      new Block("twisting_vines", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_25))
   );
   public static final Block TWISTING_VINES_PLANT = register(new Block("twisting_vines_plant", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CRIMSON_ROOTS = register(new Block("crimson_roots", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CRIMSON_PLANKS = register(new Block("crimson_planks", Block.builder().destroyTime(2.0F)));
   public static final Block WARPED_PLANKS = register(new Block("warped_planks", Block.builder().destroyTime(2.0F)));
   public static final Block CRIMSON_SLAB = register(
      new Block("crimson_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WARPED_SLAB = register(
      new Block("warped_slab", Block.builder().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED))
   );
   public static final Block CRIMSON_PRESSURE_PLATE = register(
      new Block("crimson_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block WARPED_PRESSURE_PLATE = register(
      new Block("warped_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block CRIMSON_FENCE = register(
      new Block(
         "crimson_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block WARPED_FENCE = register(
      new Block(
         "warped_fence",
         Block.builder()
            .destroyTime(2.0F)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block CRIMSON_TRAPDOOR = register(
      new TrapDoorBlock(
         "crimson_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_TRAPDOOR = register(
      new TrapDoorBlock(
         "warped_trapdoor",
         Block.builder()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_FENCE_GATE = register(
      new Block(
         "crimson_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WARPED_FENCE_GATE = register(
      new Block(
         "warped_fence_gate",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.IN_WALL)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CRIMSON_STAIRS = register(
      new Block(
         "crimson_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_STAIRS = register(
      new Block(
         "warped_stairs",
         Block.builder()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_BUTTON = register(
      new ButtonBlock(
         "crimson_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WARPED_BUTTON = register(
      new ButtonBlock(
         "warped_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CRIMSON_DOOR = register(
      new DoorBlock(
         "crimson_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WARPED_DOOR = register(
      new DoorBlock(
         "warped_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block CRIMSON_SIGN = register(
      new Block(
         "crimson_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_SIGN = register(
      new Block(
         "warped_sign",
         Block.builder().setBlockEntity(BlockEntityType.SIGN).destroyTime(1.0F).intState(Properties.ROTATION_16).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRIMSON_WALL_SIGN = register(
      new Block(
         "crimson_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WARPED_WALL_SIGN = register(
      new Block(
         "warped_wall_sign",
         Block.builder()
            .setBlockEntity(BlockEntityType.SIGN)
            .destroyTime(1.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block STRUCTURE_BLOCK = register(
      new Block(
         "structure_block",
         Block.builder()
            .setBlockEntity(BlockEntityType.STRUCTURE_BLOCK)
            .requiresCorrectToolForDrops()
            .destroyTime(-1.0F)
            .enumState(Properties.STRUCTUREBLOCK_MODE)
      )
   );
   public static final Block JIGSAW = register(
      new Block(
         "jigsaw",
         Block.builder()
            .setBlockEntity(BlockEntityType.JIGSAW)
            .requiresCorrectToolForDrops()
            .destroyTime(-1.0F)
            .enumState(Properties.ORIENTATION, FrontAndTop.VALUES)
      )
   );
   public static final Block TEST_BLOCK = register(
      new Block("test_block", Block.builder().setBlockEntity(BlockEntityType.TEST_BLOCK).destroyTime(-1.0F).enumState(Properties.TEST_BLOCK_MODE))
   );
   public static final Block TEST_INSTANCE_BLOCK = register(
      new Block("test_instance_block", Block.builder().setBlockEntity(BlockEntityType.TEST_INSTANCE_BLOCK).destroyTime(-1.0F))
   );
   public static final Block COMPOSTER = register(new Block("composter", Block.builder().destroyTime(0.6F).intState(Properties.LEVEL_COMPOSTER)));
   public static final Block TARGET = register(new Block("target", Block.builder().destroyTime(0.5F).intState(Properties.POWER)));
   public static final Block BEE_NEST = register(
      new Block(
         "bee_nest",
         Block.builder()
            .setBlockEntity(BlockEntityType.BEEHIVE)
            .destroyTime(0.3F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.LEVEL_HONEY)
      )
   );
   public static final Block BEEHIVE = register(
      new Block(
         "beehive",
         Block.builder()
            .setBlockEntity(BlockEntityType.BEEHIVE)
            .destroyTime(0.6F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.LEVEL_HONEY)
      )
   );
   public static final Block HONEY_BLOCK = register(new Block("honey_block", Block.builder()));
   public static final Block HONEYCOMB_BLOCK = register(new Block("honeycomb_block", Block.builder().destroyTime(0.6F)));
   public static final Block NETHERITE_BLOCK = register(new Block("netherite_block", Block.builder().requiresCorrectToolForDrops().destroyTime(50.0F)));
   public static final Block ANCIENT_DEBRIS = register(new Block("ancient_debris", Block.builder().requiresCorrectToolForDrops().destroyTime(30.0F)));
   public static final Block CRYING_OBSIDIAN = register(new Block("crying_obsidian", Block.builder().requiresCorrectToolForDrops().destroyTime(50.0F)));
   public static final Block RESPAWN_ANCHOR = register(
      new Block("respawn_anchor", Block.builder().requiresCorrectToolForDrops().destroyTime(50.0F).intState(Properties.RESPAWN_ANCHOR_CHARGES))
   );
   public static final Block POTTED_CRIMSON_FUNGUS = register(
      new FlowerPotBlock("potted_crimson_fungus", CRIMSON_FUNGUS, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_WARPED_FUNGUS = register(
      new FlowerPotBlock("potted_warped_fungus", WARPED_FUNGUS, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_CRIMSON_ROOTS = register(
      new FlowerPotBlock("potted_crimson_roots", CRIMSON_ROOTS, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_WARPED_ROOTS = register(
      new FlowerPotBlock("potted_warped_roots", WARPED_ROOTS, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block LODESTONE = register(
      new Block("lodestone", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F).pushReaction(PistonBehavior.BLOCK))
   );
   public static final Block BLACKSTONE = register(new Block("blackstone", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block BLACKSTONE_STAIRS = register(
      new Block(
         "blackstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BLACKSTONE_WALL = register(
      new Block(
         "blackstone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block BLACKSTONE_SLAB = register(
      new Block(
         "blackstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_BLACKSTONE = register(new Block("polished_blackstone", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F)));
   public static final Block POLISHED_BLACKSTONE_BRICKS = register(
      new Block("polished_blackstone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block CRACKED_POLISHED_BLACKSTONE_BRICKS = register(
      new Block("cracked_polished_blackstone_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block CHISELED_POLISHED_BLACKSTONE = register(
      new Block("chiseled_polished_blackstone", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F))
   );
   public static final Block POLISHED_BLACKSTONE_BRICK_SLAB = register(
      new Block(
         "polished_blackstone_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_BLACKSTONE_BRICK_STAIRS = register(
      new Block(
         "polished_blackstone_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_BLACKSTONE_BRICK_WALL = register(
      new Block(
         "polished_blackstone_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block GILDED_BLACKSTONE = register(new Block("gilded_blackstone", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_BLACKSTONE_STAIRS = register(
      new Block(
         "polished_blackstone_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_BLACKSTONE_SLAB = register(
      new Block(
         "polished_blackstone_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_BLACKSTONE_PRESSURE_PLATE = register(
      new Block("polished_blackstone_pressure_plate", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.POWERED))
   );
   public static final Block POLISHED_BLACKSTONE_BUTTON = register(
      new ButtonBlock(
         "polished_blackstone_button",
         Block.builder()
            .destroyTime(0.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.ATTACH_FACE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block POLISHED_BLACKSTONE_WALL = register(
      new Block(
         "polished_blackstone_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(2.0F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_NETHER_BRICKS = register(
      new Block("chiseled_nether_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F))
   );
   public static final Block CRACKED_NETHER_BRICKS = register(
      new Block("cracked_nether_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(2.0F))
   );
   public static final Block QUARTZ_BRICKS = register(new Block("quartz_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(0.8F)));
   public static final Block CANDLE = register(
      new Block(
         "candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WHITE_CANDLE = register(
      new Block(
         "white_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block ORANGE_CANDLE = register(
      new Block(
         "orange_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MAGENTA_CANDLE = register(
      new Block(
         "magenta_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LIGHT_BLUE_CANDLE = register(
      new Block(
         "light_blue_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block YELLOW_CANDLE = register(
      new Block(
         "yellow_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LIME_CANDLE = register(
      new Block(
         "lime_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PINK_CANDLE = register(
      new Block(
         "pink_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block GRAY_CANDLE = register(
      new Block(
         "gray_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LIGHT_GRAY_CANDLE = register(
      new Block(
         "light_gray_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CYAN_CANDLE = register(
      new Block(
         "cyan_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block PURPLE_CANDLE = register(
      new Block(
         "purple_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BLUE_CANDLE = register(
      new Block(
         "blue_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BROWN_CANDLE = register(
      new Block(
         "brown_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block GREEN_CANDLE = register(
      new Block(
         "green_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block RED_CANDLE = register(
      new Block(
         "red_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BLACK_CANDLE = register(
      new Block(
         "black_candle",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .intState(Properties.CANDLES)
            .booleanState(Properties.LIT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CANDLE_CAKE = register(
      new Block("candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block WHITE_CANDLE_CAKE = register(
      new Block("white_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block ORANGE_CANDLE_CAKE = register(
      new Block("orange_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block MAGENTA_CANDLE_CAKE = register(
      new Block("magenta_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block LIGHT_BLUE_CANDLE_CAKE = register(
      new Block("light_blue_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block YELLOW_CANDLE_CAKE = register(
      new Block("yellow_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block LIME_CANDLE_CAKE = register(
      new Block("lime_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block PINK_CANDLE_CAKE = register(
      new Block("pink_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block GRAY_CANDLE_CAKE = register(
      new Block("gray_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block LIGHT_GRAY_CANDLE_CAKE = register(
      new Block("light_gray_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block CYAN_CANDLE_CAKE = register(
      new Block("cyan_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block PURPLE_CANDLE_CAKE = register(
      new Block("purple_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block BLUE_CANDLE_CAKE = register(
      new Block("blue_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block BROWN_CANDLE_CAKE = register(
      new Block("brown_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block GREEN_CANDLE_CAKE = register(
      new Block("green_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block RED_CANDLE_CAKE = register(
      new Block("red_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block BLACK_CANDLE_CAKE = register(
      new Block("black_candle_cake", Block.builder().destroyTime(0.5F).pushReaction(PistonBehavior.DESTROY).booleanState(Properties.LIT))
   );
   public static final Block AMETHYST_BLOCK = register(new Block("amethyst_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block BUDDING_AMETHYST = register(
      new Block("budding_amethyst", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block AMETHYST_CLUSTER = register(
      new Block(
         "amethyst_cluster",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LARGE_AMETHYST_BUD = register(
      new Block(
         "large_amethyst_bud",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block MEDIUM_AMETHYST_BUD = register(
      new Block(
         "medium_amethyst_bud",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMALL_AMETHYST_BUD = register(
      new Block(
         "small_amethyst_bud",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUFF = register(new Block("tuff", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block TUFF_SLAB = register(
      new Block(
         "tuff_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUFF_STAIRS = register(
      new Block(
         "tuff_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUFF_WALL = register(
      new Block(
         "tuff_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block POLISHED_TUFF = register(new Block("polished_tuff", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_TUFF_SLAB = register(
      new Block(
         "polished_tuff_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_TUFF_STAIRS = register(
      new Block(
         "polished_tuff_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_TUFF_WALL = register(
      new Block(
         "polished_tuff_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_TUFF = register(new Block("chiseled_tuff", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block TUFF_BRICKS = register(new Block("tuff_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block TUFF_BRICK_SLAB = register(
      new Block(
         "tuff_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUFF_BRICK_STAIRS = register(
      new Block(
         "tuff_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block TUFF_BRICK_WALL = register(
      new Block(
         "tuff_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_TUFF_BRICKS = register(new Block("chiseled_tuff_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block SULFUR = register(new Block("sulfur", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POTENT_SULFUR = register(
      new Block(
         "potent_sulfur",
         Block.builder()
            .setBlockEntity(BlockEntityType.POTENT_SULFUR)
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.POTENT_SULFUR_STATE)
      )
   );
   public static final Block SULFUR_SLAB = register(
      new Block(
         "sulfur_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SULFUR_STAIRS = register(
      new Block(
         "sulfur_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SULFUR_WALL = register(
      new Block(
         "sulfur_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block POLISHED_SULFUR = register(new Block("polished_sulfur", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_SULFUR_SLAB = register(
      new Block(
         "polished_sulfur_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_SULFUR_STAIRS = register(
      new Block(
         "polished_sulfur_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_SULFUR_WALL = register(
      new Block(
         "polished_sulfur_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block SULFUR_BRICKS = register(new Block("sulfur_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block SULFUR_BRICK_SLAB = register(
      new Block(
         "sulfur_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SULFUR_BRICK_STAIRS = register(
      new Block(
         "sulfur_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SULFUR_BRICK_WALL = register(
      new Block(
         "sulfur_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_SULFUR = register(new Block("chiseled_sulfur", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CINNABAR = register(new Block("cinnabar", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CINNABAR_SLAB = register(
      new Block(
         "cinnabar_slab", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CINNABAR_STAIRS = register(
      new Block(
         "cinnabar_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CINNABAR_WALL = register(
      new Block(
         "cinnabar_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block POLISHED_CINNABAR = register(new Block("polished_cinnabar", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POLISHED_CINNABAR_SLAB = register(
      new Block(
         "polished_cinnabar_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_CINNABAR_STAIRS = register(
      new Block(
         "polished_cinnabar_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_CINNABAR_WALL = register(
      new Block(
         "polished_cinnabar_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CINNABAR_BRICKS = register(new Block("cinnabar_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CINNABAR_BRICK_SLAB = register(
      new Block(
         "cinnabar_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CINNABAR_BRICK_STAIRS = register(
      new Block(
         "cinnabar_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CINNABAR_BRICK_WALL = register(
      new Block(
         "cinnabar_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(1.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_CINNABAR = register(new Block("chiseled_cinnabar", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block CALCITE = register(new Block("calcite", Block.builder().requiresCorrectToolForDrops().destroyTime(0.75F)));
   public static final Block TINTED_GLASS = register(new Block("tinted_glass", Block.builder().destroyTime(0.3F)));
   public static final Block POWDER_SNOW = register(new Block("powder_snow", Block.builder().destroyTime(0.25F)));
   public static final Block SCULK_SENSOR = register(
      new Block(
         "sculk_sensor",
         Block.builder()
            .setBlockEntity(BlockEntityType.SCULK_SENSOR)
            .destroyTime(1.5F)
            .intState(Properties.POWER)
            .enumState(Properties.SCULK_SENSOR_PHASE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CALIBRATED_SCULK_SENSOR = register(
      new Block(
         "calibrated_sculk_sensor",
         Block.builder()
            .setBlockEntity(BlockEntityType.CALIBRATED_SCULK_SENSOR)
            .destroyTime(1.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.POWER)
            .enumState(Properties.SCULK_SENSOR_PHASE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SCULK = register(new Block("sculk", Block.builder().destroyTime(0.2F)));
   public static final Block SCULK_VEIN = register(
      new Block(
         "sculk_vein",
         Block.builder()
            .destroyTime(0.2F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.DOWN)
            .booleanState(Properties.EAST)
            .booleanState(Properties.NORTH)
            .booleanState(Properties.SOUTH)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .booleanState(Properties.WEST)
      )
   );
   public static final Block SCULK_CATALYST = register(
      new Block("sculk_catalyst", Block.builder().setBlockEntity(BlockEntityType.SCULK_CATALYST).destroyTime(3.0F).booleanState(Properties.BLOOM))
   );
   public static final Block SCULK_SHRIEKER = register(
      new Block(
         "sculk_shrieker",
         Block.builder()
            .setBlockEntity(BlockEntityType.SCULK_SHRIEKER)
            .destroyTime(3.0F)
            .booleanState(Properties.CAN_SUMMON)
            .booleanState(Properties.SHRIEKING)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_BLOCK = register(new Block("copper_block", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block EXPOSED_COPPER = register(new Block("exposed_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WEATHERED_COPPER = register(new Block("weathered_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block OXIDIZED_COPPER = register(new Block("oxidized_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WAXED_COPPER_BLOCK = register(new Block("waxed_copper_block", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WAXED_EXPOSED_COPPER = register(new Block("waxed_exposed_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WAXED_WEATHERED_COPPER = register(
      new Block("waxed_weathered_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_OXIDIZED_COPPER = register(
      new Block("waxed_oxidized_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block COPPER_ORE = register(new Block("copper_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block DEEPSLATE_COPPER_ORE = register(new Block("deepslate_copper_ore", Block.builder().requiresCorrectToolForDrops().destroyTime(4.5F)));
   public static final Block CUT_COPPER = register(new Block("cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block EXPOSED_CUT_COPPER = register(new Block("exposed_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WEATHERED_CUT_COPPER = register(new Block("weathered_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block OXIDIZED_CUT_COPPER = register(new Block("oxidized_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WAXED_CUT_COPPER = register(new Block("waxed_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block WAXED_EXPOSED_CUT_COPPER = register(
      new Block("waxed_exposed_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_WEATHERED_CUT_COPPER = register(
      new Block("waxed_weathered_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_OXIDIZED_CUT_COPPER = register(
      new Block("waxed_oxidized_cut_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block CHISELED_COPPER = register(new Block("chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F)));
   public static final Block EXPOSED_CHISELED_COPPER = register(
      new Block("exposed_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WEATHERED_CHISELED_COPPER = register(
      new Block("weathered_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block OXIDIZED_CHISELED_COPPER = register(
      new Block("oxidized_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_CHISELED_COPPER = register(
      new Block("waxed_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_EXPOSED_CHISELED_COPPER = register(
      new Block("waxed_exposed_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_WEATHERED_CHISELED_COPPER = register(
      new Block("waxed_weathered_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block WAXED_OXIDIZED_CHISELED_COPPER = register(
      new Block("waxed_oxidized_chiseled_copper", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F))
   );
   public static final Block CUT_COPPER_STAIRS = register(
      new Block(
         "cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_CUT_COPPER_STAIRS = register(
      new Block(
         "exposed_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_CUT_COPPER_STAIRS = register(
      new Block(
         "weathered_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_CUT_COPPER_STAIRS = register(
      new Block(
         "oxidized_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_CUT_COPPER_STAIRS = register(
      new Block(
         "waxed_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_CUT_COPPER_STAIRS = register(
      new Block(
         "waxed_exposed_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_CUT_COPPER_STAIRS = register(
      new Block(
         "waxed_weathered_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_CUT_COPPER_STAIRS = register(
      new Block(
         "waxed_oxidized_cut_copper_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CUT_COPPER_SLAB = register(
      new Block(
         "cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_CUT_COPPER_SLAB = register(
      new Block(
         "exposed_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_CUT_COPPER_SLAB = register(
      new Block(
         "weathered_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_CUT_COPPER_SLAB = register(
      new Block(
         "oxidized_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_CUT_COPPER_SLAB = register(
      new Block(
         "waxed_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_CUT_COPPER_SLAB = register(
      new Block(
         "waxed_exposed_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_CUT_COPPER_SLAB = register(
      new Block(
         "waxed_weathered_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_CUT_COPPER_SLAB = register(
      new Block(
         "waxed_oxidized_cut_copper_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_DOOR = register(
      new DoorBlock(
         "copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block EXPOSED_COPPER_DOOR = register(
      new DoorBlock(
         "exposed_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WEATHERED_COPPER_DOOR = register(
      new DoorBlock(
         "weathered_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block OXIDIZED_COPPER_DOOR = register(
      new DoorBlock(
         "oxidized_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_COPPER_DOOR = register(
      new DoorBlock(
         "waxed_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_DOOR = register(
      new DoorBlock(
         "waxed_exposed_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_DOOR = register(
      new DoorBlock(
         "waxed_weathered_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_DOOR = register(
      new DoorBlock(
         "waxed_oxidized_copper_door",
         Block.builder()
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .enumState(Properties.DOOR_HINGE)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
      )
   );
   public static final Block COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "exposed_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "weathered_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "oxidized_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "waxed_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "waxed_exposed_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "waxed_weathered_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_TRAPDOOR = register(
      new TrapDoorBlock(
         "waxed_oxidized_copper_trapdoor",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .booleanState(Properties.OPEN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_GRATE = register(
      new Block("copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block EXPOSED_COPPER_GRATE = register(
      new Block("exposed_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WEATHERED_COPPER_GRATE = register(
      new Block("weathered_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block OXIDIZED_COPPER_GRATE = register(
      new Block("oxidized_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WAXED_COPPER_GRATE = register(
      new Block("waxed_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WAXED_EXPOSED_COPPER_GRATE = register(
      new Block("waxed_exposed_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WAXED_WEATHERED_COPPER_GRATE = register(
      new Block("waxed_weathered_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block WAXED_OXIDIZED_COPPER_GRATE = register(
      new Block("waxed_oxidized_copper_grate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.WATERLOGGED))
   );
   public static final Block COPPER_BULB = register(
      new Block("copper_bulb", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED))
   );
   public static final Block EXPOSED_COPPER_BULB = register(
      new Block(
         "exposed_copper_bulb", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block WEATHERED_COPPER_BULB = register(
      new Block(
         "weathered_copper_bulb", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block OXIDIZED_COPPER_BULB = register(
      new Block(
         "oxidized_copper_bulb", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_COPPER_BULB = register(
      new Block(
         "waxed_copper_bulb", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_BULB = register(
      new Block(
         "waxed_exposed_copper_bulb",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_BULB = register(
      new Block(
         "waxed_weathered_copper_bulb",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_BULB = register(
      new Block(
         "waxed_oxidized_copper_bulb",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).booleanState(Properties.LIT).booleanState(Properties.POWERED)
      )
   );
   public static final Block COPPER_CHEST = register(
      new ChestBlock(
         "copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_COPPER_CHEST = register(
      new ChestBlock(
         "exposed_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_COPPER_CHEST = register(
      new ChestBlock(
         "weathered_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_COPPER_CHEST = register(
      new ChestBlock(
         "oxidized_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_COPPER_CHEST = register(
      new ChestBlock(
         "waxed_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_CHEST = register(
      new ChestBlock(
         "waxed_exposed_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_CHEST = register(
      new ChestBlock(
         "waxed_weathered_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_CHEST = register(
      new ChestBlock(
         "waxed_oxidized_copper_chest",
         Block.builder()
            .setBlockEntity(BlockEntityType.CHEST)
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.CHEST_TYPE, ChestType.VALUES)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COPPER_GOLEM_STATUE = register(
      new Block(
         "copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_COPPER_GOLEM_STATUE = register(
      new Block(
         "exposed_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_COPPER_GOLEM_STATUE = register(
      new Block(
         "weathered_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_COPPER_GOLEM_STATUE = register(
      new Block(
         "oxidized_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_COPPER_GOLEM_STATUE = register(
      new Block(
         "waxed_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_COPPER_GOLEM_STATUE = register(
      new Block(
         "waxed_exposed_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_COPPER_GOLEM_STATUE = register(
      new Block(
         "waxed_weathered_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_COPPER_GOLEM_STATUE = register(
      new Block(
         "waxed_oxidized_copper_golem_statue",
         Block.builder()
            .setBlockEntity(BlockEntityType.COPPER_GOLEM_STATUE)
            .destroyTime(3.0F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.COPPER_GOLEM_POSE)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block LIGHTNING_ROD = register(
      new Block(
         "lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block EXPOSED_LIGHTNING_ROD = register(
      new Block(
         "exposed_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WEATHERED_LIGHTNING_ROD = register(
      new Block(
         "weathered_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block OXIDIZED_LIGHTNING_ROD = register(
      new Block(
         "oxidized_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_LIGHTNING_ROD = register(
      new Block(
         "waxed_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_EXPOSED_LIGHTNING_ROD = register(
      new Block(
         "waxed_exposed_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_WEATHERED_LIGHTNING_ROD = register(
      new Block(
         "waxed_weathered_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block WAXED_OXIDIZED_LIGHTNING_ROD = register(
      new Block(
         "waxed_oxidized_lightning_rod",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.0F)
            .enumState(Properties.FACING, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN)
            .booleanState(Properties.POWERED)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DRIPSTONE_BLOCK = register(new Block("dripstone_block", Block.builder().requiresCorrectToolForDrops().destroyTime(1.5F)));
   public static final Block POINTED_DRIPSTONE = register(
      new Block(
         "pointed_dripstone",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.SPELEOTHEM_THICKNESS)
            .enumState(Properties.VERTICAL_DIRECTION, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SULFUR_SPIKE = register(
      new Block(
         "sulfur_spike",
         Block.builder()
            .destroyTime(1.5F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.SPELEOTHEM_THICKNESS)
            .enumState(Properties.VERTICAL_DIRECTION, Direction.UP, Direction.DOWN)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CAVE_VINES = register(
      new Block("cave_vines", Block.builder().pushReaction(PistonBehavior.DESTROY).intState(Properties.AGE_25).booleanState(Properties.BERRIES))
   );
   public static final Block CAVE_VINES_PLANT = register(
      new Block("cave_vines_plant", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.BERRIES))
   );
   public static final Block SPORE_BLOSSOM = register(new Block("spore_blossom", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block AZALEA = register(new Block("azalea", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block FLOWERING_AZALEA = register(new Block("flowering_azalea", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block MOSS_CARPET = register(new Block("moss_carpet", Block.builder().destroyTime(0.1F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block PINK_PETALS = register(
      new Block(
         "pink_petals",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.FLOWER_AMOUNT)
      )
   );
   public static final Block WILDFLOWERS = register(
      new Block(
         "wildflowers",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.FLOWER_AMOUNT)
      )
   );
   public static final Block LEAF_LITTER = register(
      new Block(
         "leaf_litter",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .intState(Properties.SEGMENT_AMOUNT)
      )
   );
   public static final Block MOSS_BLOCK = register(new Block("moss_block", Block.builder().destroyTime(0.1F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block BIG_DRIPLEAF = register(
      new Block(
         "big_dripleaf",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.TILT)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block BIG_DRIPLEAF_STEM = register(
      new Block(
         "big_dripleaf_stem",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block SMALL_DRIPLEAF = register(
      new Block(
         "small_dripleaf",
         Block.builder()
            .pushReaction(PistonBehavior.DESTROY)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.DOUBLE_BLOCK_HALF)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block HANGING_ROOTS = register(
      new Block("hanging_roots", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.WATERLOGGED))
   );
   public static final Block ROOTED_DIRT = register(new Block("rooted_dirt", Block.builder().destroyTime(0.5F)));
   public static final Block MUD = register(new Block("mud", Block.builder().destroyTime(0.5F)));
   public static final Block DEEPSLATE = register(
      new Block("deepslate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.0F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block COBBLED_DEEPSLATE = register(new Block("cobbled_deepslate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F)));
   public static final Block COBBLED_DEEPSLATE_STAIRS = register(
      new Block(
         "cobbled_deepslate_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COBBLED_DEEPSLATE_SLAB = register(
      new Block(
         "cobbled_deepslate_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block COBBLED_DEEPSLATE_WALL = register(
      new Block(
         "cobbled_deepslate_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block POLISHED_DEEPSLATE = register(new Block("polished_deepslate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F)));
   public static final Block POLISHED_DEEPSLATE_STAIRS = register(
      new Block(
         "polished_deepslate_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_DEEPSLATE_SLAB = register(
      new Block(
         "polished_deepslate_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block POLISHED_DEEPSLATE_WALL = register(
      new Block(
         "polished_deepslate_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block DEEPSLATE_TILES = register(new Block("deepslate_tiles", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F)));
   public static final Block DEEPSLATE_TILE_STAIRS = register(
      new Block(
         "deepslate_tile_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEEPSLATE_TILE_SLAB = register(
      new Block(
         "deepslate_tile_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEEPSLATE_TILE_WALL = register(
      new Block(
         "deepslate_tile_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block DEEPSLATE_BRICKS = register(new Block("deepslate_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F)));
   public static final Block DEEPSLATE_BRICK_STAIRS = register(
      new Block(
         "deepslate_brick_stairs",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .enumState(Properties.HALF)
            .enumState(Properties.STAIRS_SHAPE)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEEPSLATE_BRICK_SLAB = register(
      new Block(
         "deepslate_brick_slab",
         Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F).enumState(Properties.SLAB_TYPE).booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block DEEPSLATE_BRICK_WALL = register(
      new Block(
         "deepslate_brick_wall",
         Block.builder()
            .requiresCorrectToolForDrops()
            .destroyTime(3.5F)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .booleanState(Properties.UP)
            .booleanState(Properties.WATERLOGGED)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block CHISELED_DEEPSLATE = register(new Block("chiseled_deepslate", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F)));
   public static final Block CRACKED_DEEPSLATE_BRICKS = register(
      new Block("cracked_deepslate_bricks", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F))
   );
   public static final Block CRACKED_DEEPSLATE_TILES = register(
      new Block("cracked_deepslate_tiles", Block.builder().requiresCorrectToolForDrops().destroyTime(3.5F))
   );
   public static final Block INFESTED_DEEPSLATE = register(
      new Block("infested_deepslate", Block.builder().destroyTime(1.5F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block SMOOTH_BASALT = register(new Block("smooth_basalt", Block.builder().requiresCorrectToolForDrops().destroyTime(1.25F)));
   public static final Block RAW_IRON_BLOCK = register(new Block("raw_iron_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block RAW_COPPER_BLOCK = register(new Block("raw_copper_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block RAW_GOLD_BLOCK = register(new Block("raw_gold_block", Block.builder().requiresCorrectToolForDrops().destroyTime(5.0F)));
   public static final Block POTTED_AZALEA_BUSH = register(
      new FlowerPotBlock("potted_azalea_bush", AZALEA, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_FLOWERING_AZALEA_BUSH = register(
      new FlowerPotBlock("potted_flowering_azalea_bush", FLOWERING_AZALEA, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block OCHRE_FROGLIGHT = register(new Block("ochre_froglight", Block.builder().destroyTime(0.3F).enumState(Properties.AXIS, Axis.VALUES)));
   public static final Block VERDANT_FROGLIGHT = register(
      new Block("verdant_froglight", Block.builder().destroyTime(0.3F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block PEARLESCENT_FROGLIGHT = register(
      new Block("pearlescent_froglight", Block.builder().destroyTime(0.3F).enumState(Properties.AXIS, Axis.VALUES))
   );
   public static final Block FROGSPAWN = register(new Block("frogspawn", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block REINFORCED_DEEPSLATE = register(new Block("reinforced_deepslate", Block.builder().destroyTime(55.0F)));
   public static final Block DECORATED_POT = register(
      new Block(
         "decorated_pot",
         Block.builder()
            .setBlockEntity(BlockEntityType.DECORATED_POT)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.CRACKED)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.WATERLOGGED)
      )
   );
   public static final Block CRAFTER = register(
      new Block(
         "crafter",
         Block.builder()
            .setBlockEntity(BlockEntityType.CRAFTER)
            .destroyTime(1.5F)
            .booleanState(Properties.CRAFTING)
            .enumState(Properties.ORIENTATION, FrontAndTop.VALUES)
            .booleanState(Properties.TRIGGERED)
      )
   );
   public static final Block TRIAL_SPAWNER = register(
      new Block(
         "trial_spawner",
         Block.builder()
            .setBlockEntity(BlockEntityType.TRIAL_SPAWNER)
            .destroyTime(50.0F)
            .booleanState(Properties.OMINOUS)
            .enumState(Properties.TRIAL_SPAWNER_STATE)
      )
   );
   public static final Block VAULT = register(
      new Block(
         "vault",
         Block.builder()
            .setBlockEntity(BlockEntityType.VAULT)
            .destroyTime(50.0F)
            .enumState(Properties.HORIZONTAL_FACING, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST)
            .booleanState(Properties.OMINOUS)
            .enumState(Properties.VAULT_STATE)
      )
   );
   public static final Block HEAVY_CORE = register(new Block("heavy_core", Block.builder().destroyTime(10.0F).booleanState(Properties.WATERLOGGED)));
   public static final Block PALE_MOSS_BLOCK = register(new Block("pale_moss_block", Block.builder().destroyTime(0.1F).pushReaction(PistonBehavior.DESTROY)));
   public static final Block PALE_MOSS_CARPET = register(
      new Block(
         "pale_moss_carpet",
         Block.builder()
            .destroyTime(0.1F)
            .pushReaction(PistonBehavior.DESTROY)
            .booleanState(Properties.BOTTOM)
            .enumState(Properties.EAST_WALL)
            .enumState(Properties.NORTH_WALL)
            .enumState(Properties.SOUTH_WALL)
            .enumState(Properties.WEST_WALL)
      )
   );
   public static final Block PALE_HANGING_MOSS = register(
      new Block("pale_hanging_moss", Block.builder().pushReaction(PistonBehavior.DESTROY).booleanState(Properties.TIP))
   );
   public static final Block OPEN_EYEBLOSSOM = register(new Block("open_eyeblossom", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block CLOSED_EYEBLOSSOM = register(new Block("closed_eyeblossom", Block.builder().pushReaction(PistonBehavior.DESTROY)));
   public static final Block POTTED_OPEN_EYEBLOSSOM = register(
      new FlowerPotBlock("potted_open_eyeblossom", OPEN_EYEBLOSSOM, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block POTTED_CLOSED_EYEBLOSSOM = register(
      new FlowerPotBlock("potted_closed_eyeblossom", CLOSED_EYEBLOSSOM, Block.builder().pushReaction(PistonBehavior.DESTROY))
   );
   public static final Block FIREFLY_BUSH = register(new Block("firefly_bush", Block.builder().pushReaction(PistonBehavior.DESTROY)));

   private static <T extends Block> T register(T block) {
      block.setJavaId(BlockRegistries.JAVA_BLOCKS.get().size());
      BlockRegistries.JAVA_BLOCKS.get().add(block);
      return block;
   }

   private Blocks() {
   }
}
