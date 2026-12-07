package org.geysermc.geyser.level;

import java.util.concurrent.CompletableFuture;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.erosion.packet.backendbound.BackendboundBatchBlockRequestPacket;
import org.geysermc.erosion.packet.backendbound.BackendboundBlockRequestPacket;
import org.geysermc.erosion.util.BlockPositionIterator;
import org.geysermc.geyser.erosion.ErosionCancellationException;
import org.geysermc.geyser.erosion.GeyserboundPacketHandlerImpl;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;

public class GeyserWorldManager extends WorldManager {
   @Override
   public int getBlockAt(GeyserSession session, int x, int y, int z) {
      GeyserboundPacketHandlerImpl erosionHandler = session.getErosionHandler().getAsActive();
      if (erosionHandler == null) {
         return session.getChunkCache().getBlockAt(x, y, z);
      } else if (session.isClosed()) {
         throw new ErosionCancellationException();
      } else {
         CompletableFuture<Integer> future = new CompletableFuture<>();
         erosionHandler.setPendingLookup(future);
         erosionHandler.sendPacket(new BackendboundBlockRequestPacket(0, Vector3i.from(x, y, z)));
         return future.join();
      }
   }

   @Override
   public CompletableFuture<Integer> getBlockAtAsync(GeyserSession session, int x, int y, int z) {
      GeyserboundPacketHandlerImpl erosionHandler = session.getErosionHandler().getAsActive();
      if (erosionHandler == null) {
         return super.getBlockAtAsync(session, x, y, z);
      } else if (session.isClosed()) {
         return CompletableFuture.failedFuture(new ErosionCancellationException());
      } else {
         CompletableFuture<Integer> future = new CompletableFuture<>();
         int transactionId = erosionHandler.getNextTransactionId();
         erosionHandler.getAsyncPendingLookups().put(transactionId, future);
         erosionHandler.sendPacket(new BackendboundBlockRequestPacket(transactionId, Vector3i.from(x, y, z)));
         return future;
      }
   }

   @Override
   public int[] getBlocksAt(GeyserSession session, BlockPositionIterator iter) {
      GeyserboundPacketHandlerImpl erosionHandler = session.getErosionHandler().getAsActive();
      if (erosionHandler == null) {
         return super.getBlocksAt(session, iter);
      } else if (session.isClosed()) {
         throw new ErosionCancellationException();
      } else {
         CompletableFuture<int[]> future = new CompletableFuture<>();
         erosionHandler.setPendingBatchLookup(future);
         erosionHandler.sendPacket(new BackendboundBatchBlockRequestPacket(iter));
         return future.join();
      }
   }

   @Override
   public boolean hasOwnChunkCache() {
      return false;
   }

   @Override
   public GameMode getDefaultGameMode(GeyserSession session) {
      return GameMode.SURVIVAL;
   }
}
