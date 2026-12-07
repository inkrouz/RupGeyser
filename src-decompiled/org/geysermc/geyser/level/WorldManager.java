package org.geysermc.geyser.level;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.erosion.util.BlockPositionIterator;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;

public abstract class WorldManager {
   @NonNull
   public final BlockState blockAt(GeyserSession session, Vector3i vector) {
      return this.blockAt(session, vector.getX(), vector.getY(), vector.getZ());
   }

   @NonNull
   public BlockState blockAt(GeyserSession session, int x, int y, int z) {
      return BlockState.of(this.getBlockAt(session, x, y, z));
   }

   public final int getBlockAt(GeyserSession session, Vector3i vector) {
      return this.getBlockAt(session, vector.getX(), vector.getY(), vector.getZ());
   }

   public abstract int getBlockAt(GeyserSession session, int x, int y, int z);

   public final CompletableFuture<Integer> getBlockAtAsync(GeyserSession session, Vector3i vector) {
      return this.getBlockAtAsync(session, vector.getX(), vector.getY(), vector.getZ());
   }

   public CompletableFuture<Integer> getBlockAtAsync(GeyserSession session, int x, int y, int z) {
      return CompletableFuture.completedFuture(this.getBlockAt(session, x, y, z));
   }

   public int[] getBlocksAt(GeyserSession session, BlockPositionIterator iter) {
      int[] blocks = new int[iter.getMaxIterations()];

      while (iter.hasNext()) {
         int networkId = this.getBlockAt(session, iter.getX(), iter.getY(), iter.getZ());
         blocks[iter.getIteration()] = networkId;
         iter.next();
      }

      return blocks;
   }

   public abstract boolean hasOwnChunkCache();

   public abstract GameMode getDefaultGameMode(GeyserSession session);

   public void setDefaultGameMode(GeyserSession session, GameMode gameMode) {
      session.sendCommandPacket("defaultgamemode " + gameMode.name().toLowerCase(Locale.ROOT));
   }

   public void setDifficulty(GeyserSession session, Difficulty difficulty) {
      session.sendCommandPacket("difficulty " + difficulty.name().toLowerCase(Locale.ROOT));
   }

   @Nullable
   public String[] getBiomeIdentifiers(boolean withTags) {
      return null;
   }

   public void getDecoratedPotData(GeyserSession session, Vector3i pos, Consumer<List<String>> apply) {
   }
}
