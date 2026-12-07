package org.geysermc.geyser.level.block.type;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket.Flag;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.BasicEnumProperty;
import org.geysermc.geyser.level.block.property.IntegerProperty;
import org.geysermc.geyser.level.block.property.Property;
import org.geysermc.geyser.level.physics.PistonBehavior;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.translator.level.block.entity.BedrockChunkWantsBlockEntityTag;
import org.geysermc.geyser.util.BlockEntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;
import org.intellij.lang.annotations.Subst;

public class Block {
   public static final int JAVA_AIR_ID = 0;
   private final Key javaIdentifier;
   private final boolean requiresCorrectToolForDrops;
   @Nullable
   private final BlockEntityType blockEntityType;
   private final float destroyTime;
   @NonNull
   private final PistonBehavior pushReaction;
   protected Item item = null;
   private int javaId = -1;
   private final Property<?>[] propertyKeys;
   private final BlockState defaultState;

   public Block(@Subst("empty") String javaIdentifier, Block.Builder builder) {
      this.javaIdentifier = Key.key(javaIdentifier);
      this.requiresCorrectToolForDrops = builder.requiresCorrectToolForDrops;
      this.blockEntityType = builder.blockEntityType;
      this.destroyTime = builder.destroyTime;
      this.pushReaction = builder.pushReaction;
      BlockState firstState = builder.build(this).getFirst();
      this.propertyKeys = builder.propertyKeys;
      this.defaultState = this.setDefaultState(firstState);
   }

   public void updateBlock(GeyserSession session, BlockState state, Vector3i position) {
      this.checkForEmptySkull(session, state, position);
      BlockDefinition definition = session.getBlockMappings().getBedrockBlock(state);
      this.sendBlockUpdatePacket(session, state, definition, position);
      if (this instanceof BedrockChunkWantsBlockEntityTag blockEntity) {
         BlockEntityUtils.updateBlockEntity(session, blockEntity.createTag(session, position, state), position);
      }
   }

   protected void sendBlockUpdatePacket(GeyserSession session, BlockState state, BlockDefinition definition, Vector3i position) {
      UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
      updateBlockPacket.setDataLayer(0);
      updateBlockPacket.setBlockPosition(position);
      updateBlockPacket.setDefinition(definition);
      updateBlockPacket.getFlags().add(Flag.NEIGHBORS);
      updateBlockPacket.getFlags().add(Flag.NETWORK);
      session.sendUpstreamPacket(updateBlockPacket);
      UpdateBlockPacket waterPacket = new UpdateBlockPacket();
      waterPacket.setDataLayer(1);
      waterPacket.setBlockPosition(position);
      if (BlockRegistries.WATERLOGGED.get().get(state.javaId())) {
         waterPacket.setDefinition(session.getBlockMappings().getBedrockWater());
      } else {
         waterPacket.setDefinition(session.getBlockMappings().getBedrockAir());
      }

      session.sendUpstreamPacket(waterPacket);
   }

   protected void checkForEmptySkull(GeyserSession session, BlockState state, Vector3i position) {
      if (!(state.block() instanceof SkullBlock)) {
         session.getSkullCache().removeSkull(position);
      }
   }

   public Item asItem() {
      return this.item == null ? (this.item = Item.byBlock(this)) : this.item;
   }

   protected BlockState setDefaultState(BlockState firstState) {
      return firstState;
   }

   @NonNull
   public Key javaIdentifier() {
      return this.javaIdentifier;
   }

   public boolean requiresCorrectToolForDrops() {
      return this.requiresCorrectToolForDrops;
   }

   public boolean hasBlockEntity() {
      return this.blockEntityType != null;
   }

   @Nullable
   public BlockEntityType blockEntityType() {
      return this.blockEntityType;
   }

   public float destroyTime() {
      return this.destroyTime;
   }

   @NonNull
   public PistonBehavior pushReaction() {
      return this.pushReaction;
   }

   public BlockState defaultBlockState() {
      return this.defaultState;
   }

   public int javaId() {
      return this.javaId;
   }

   public void setJavaId(int javaId) {
      if (this.javaId != -1) {
         throw new RuntimeException("Block ID has already been set!");
      } else {
         this.javaId = javaId;
      }
   }

   public boolean is(GeyserSession session, Tag<Block> tag) {
      return session.getTagCache().is(tag, this.javaId);
   }

   public boolean is(GeyserSession session, HolderSet set) {
      return session.getTagCache().is(set, JavaRegistries.BLOCK, this.javaId);
   }

   @Override
   public String toString() {
      return "Block{javaIdentifier='" + this.javaIdentifier + "', javaId=" + this.javaId + "}";
   }

   public Property<?>[] propertyKeys() {
      return this.propertyKeys;
   }

   public static Block.Builder builder() {
      return new Block.Builder();
   }

   public static final class Builder {
      private final Map<Property<?>, List<Comparable<?>>> states = new LinkedHashMap<>();
      private boolean requiresCorrectToolForDrops = false;
      private BlockEntityType blockEntityType = null;
      private PistonBehavior pushReaction = PistonBehavior.NORMAL;
      private float destroyTime;
      private Property<?>[] propertyKeys = null;
      @Nullable
      private Integer javaId = null;

      public Block.Builder enumState(BasicEnumProperty property) {
         this.states.put(property, property.values());
         return this;
      }

      @SafeVarargs
      public final <T extends Enum<T>> Block.Builder enumState(Property<T> property, T... enums) {
         this.states.put(property, List.of(enums));
         return this;
      }

      public Block.Builder booleanState(Property<Boolean> property) {
         this.states.put(property, List.of(Boolean.TRUE, Boolean.FALSE));
         return this;
      }

      public Block.Builder intState(IntegerProperty property) {
         int low = property.low();
         int high = property.high();
         IntList list = new IntArrayList();

         for (int i = low; i <= high; i++) {
            list.add(i);
         }

         this.states.put(property, List.copyOf(list));
         return this;
      }

      public Block.Builder requiresCorrectToolForDrops() {
         this.requiresCorrectToolForDrops = true;
         return this;
      }

      public Block.Builder setBlockEntity(BlockEntityType blockEntityType) {
         this.blockEntityType = blockEntityType;
         return this;
      }

      public Block.Builder destroyTime(float destroyTime) {
         this.destroyTime = destroyTime;
         return this;
      }

      public Block.Builder pushReaction(PistonBehavior pushReaction) {
         this.pushReaction = pushReaction;
         return this;
      }

      public Block.Builder javaId(int javaId) {
         this.javaId = javaId;
         return this;
      }

      private List<BlockState> build(Block block) {
         if (this.states.isEmpty()) {
            BlockState state;
            if (this.javaId == null) {
               state = new BlockState(block, BlockRegistries.BLOCK_STATES.get().size());
               BlockRegistries.BLOCK_STATES.get().add(state);
            } else {
               state = new BlockState(block, this.javaId);
               BlockRegistries.BLOCK_STATES.registerWithAnyIndex(this.javaId, state, Blocks.AIR.defaultBlockState());
            }

            return List.of(state);
         } else if (this.states.size() == 1) {
            Entry<Property<?>, List<Comparable<?>>> property = this.states.entrySet().stream().findFirst().orElseThrow();
            List<BlockState> states = new ArrayList<>(property.getValue().size());
            property.getValue().forEach(value -> {
               BlockState state = new BlockState(block, BlockRegistries.BLOCK_STATES.get().size(), new Comparable[]{value});
               BlockRegistries.BLOCK_STATES.get().add(state);
               states.add(state);
            });
            this.propertyKeys = new Property[]{property.getKey()};
            return states;
         } else {
            Stream<List<Comparable<?>>> stream = Stream.of(Collections.emptyList());

            for (List<Comparable<?>> values : this.states.values()) {
               stream = stream.flatMap(aPreviousPropertiesList -> values.stream().map(value -> {
                     ArrayList<Comparable<?>> newProperties = new ArrayList<>(aPreviousPropertiesList);
                     newProperties.add((Comparable<?>)value);
                     return newProperties;
                  }));
            }

            List<BlockState> states = new ArrayList<>();
            List<List<Comparable<?>>> result = stream.toList();
            Property<?>[] keys = this.states.keySet().toArray(new Property[0]);
            result.forEach(properties -> {
               Comparable<?>[] values = properties.toArray(new Comparable[0]);
               BlockState state = new BlockState(block, BlockRegistries.BLOCK_STATES.get().size(), values);
               BlockRegistries.BLOCK_STATES.get().add(state);
               states.add(state);
            });
            this.propertyKeys = keys;
            return states;
         }
      }

      private Builder() {
      }
   }
}
