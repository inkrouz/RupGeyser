package org.geysermc.geyser.session.cache;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMaps;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.scoreboard.Scoreboard;
import org.geysermc.geyser.scoreboard.ScoreboardUpdater;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.UseCooldown;
import org.geysermc.mcprotocollib.protocol.data.game.setting.Difficulty;

public final class WorldCache {
   private final GeyserSession session;
   private final ScoreboardUpdater.ScoreboardSession scoreboardSession;
   @NonNull
   private Scoreboard scoreboard;
   private Difficulty difficulty = Difficulty.EASY;
   private boolean titleTimesNeedReset = false;
   private int trueTitleFadeInTime;
   private int trueTitleStayTime;
   private int trueTitleFadeOutTime;
   private int currentSequence;
   private final Object2IntMap<Vector3i> unverifiedPredictions = new Object2IntOpenHashMap<>(1);
   private final Map<Vector3i, String> activeRecords = new Object2ObjectOpenHashMap<>(1);
   private final Object2LongMap<Vector3i> playingRecords = new Object2LongOpenHashMap<Vector3i>(1) {
      {
         this.defaultReturnValue(-1L);
      }
   };
   private long lastPlayingSoundId = 0L;
   private boolean editingSignOnFront;
   private final Object2IntMap<String> activeCooldowns = new Object2IntOpenHashMap<>(2);

   public WorldCache(GeyserSession session) {
      this.session = session;
      this.scoreboard = new Scoreboard(session);
      this.scoreboardSession = new ScoreboardUpdater.ScoreboardSession(session);
      this.resetTitleTimes(false);
   }

   public void resetScoreboard() {
      this.scoreboard.removeScoreboard();
      this.scoreboard = new Scoreboard(this.session);
   }

   public int increaseAndGetScoreboardPacketsPerSecond() {
      int pendingPps = this.scoreboardSession.getPendingPacketsPerSecond().incrementAndGet();
      int pps = this.scoreboardSession.getPacketsPerSecond();
      return Math.max(pps, pendingPps);
   }

   public boolean isTitleTimesIncorrect() {
      return this.titleTimesNeedReset;
   }

   public void markTitleTimesAsIncorrect() {
      this.titleTimesNeedReset = true;
   }

   public void setTitleTimes(int fadeInTime, int stayTime, int fadeOutTime) {
      this.trueTitleFadeInTime = fadeInTime;
      this.trueTitleStayTime = stayTime;
      this.trueTitleFadeOutTime = fadeOutTime;
      this.titleTimesNeedReset = false;
   }

   public void synchronizeCorrectTitleTimes() {
      if (this.titleTimesNeedReset) {
         this.forceSyncCorrectTitleTimes();
      }
   }

   private void forceSyncCorrectTitleTimes() {
      SetTitlePacket titlePacket = new SetTitlePacket();
      titlePacket.setType(Type.TIMES);
      titlePacket.setText("");
      int tickrateMultiplier = Math.round(this.session.getMillisecondsPerTick()) / 50;
      titlePacket.setFadeInTime(this.trueTitleFadeInTime * tickrateMultiplier);
      titlePacket.setStayTime(this.trueTitleStayTime * tickrateMultiplier);
      titlePacket.setFadeOutTime(this.trueTitleFadeOutTime * tickrateMultiplier);
      titlePacket.setPlatformOnlineId("");
      titlePacket.setXuid("");
      this.session.sendUpstreamPacket(titlePacket);
      this.titleTimesNeedReset = false;
   }

   public void resetTitleTimes(boolean clientSync) {
      this.trueTitleFadeInTime = 10;
      this.trueTitleStayTime = 70;
      this.trueTitleFadeOutTime = 20;
      if (clientSync) {
         this.forceSyncCorrectTitleTimes();
      }
   }

   public int nextPredictionSequence() {
      return ++this.currentSequence;
   }

   public void markPositionInSequence(Vector3i position) {
      if (this.session.isEmulatePost1_18Logic()) {
         this.unverifiedPredictions.put(position, this.currentSequence);
      }
   }

   public void updateServerCorrectBlockState(Vector3i position, int blockState) {
      this.unverifiedPredictions.removeInt(position);
      Vector3i clientBreakPos = this.session.getBlockBreakHandler().getCurrentBlockPos();
      if (clientBreakPos != null && Objects.equals(clientBreakPos, position)) {
         this.session.getBlockBreakHandler().setUpdatedServerBlockStateId(blockState);
      }

      ChunkUtils.updateBlock(this.session, blockState, position);
   }

   public void removePrediction(Vector3i position) {
      this.unverifiedPredictions.removeInt(position);
   }

   public void endPredictionsUpTo(int sequence) {
      if (!this.unverifiedPredictions.isEmpty()) {
         Iterator<Object2IntMap.Entry<Vector3i>> it = Object2IntMaps.fastIterator(this.unverifiedPredictions);

         while (it.hasNext()) {
            Object2IntMap.Entry<Vector3i> entry = it.next();
            if (entry.getIntValue() <= sequence) {
               Vector3i position = entry.getKey();
               ChunkUtils.updateBlockClientSide(this.session, this.session.getGeyser().getWorldManager().blockAt(this.session, position), position);
               it.remove();
            }
         }
      }
   }

   public void addActiveRecord(Vector3i pos, String bedrockPlaySound) {
      this.activeRecords.put(pos, bedrockPlaySound);
   }

   public long addPlayingRecord(Vector3i pos) {
      long selectedId = this.lastPlayingSoundId++;
      this.playingRecords.put(pos, selectedId);
      return selectedId;
   }

   @Nullable
   public Long removePlayingRecord(Vector3i pos) {
      long removedId = this.playingRecords.removeLong(pos);
      return removedId == -1L ? null : removedId;
   }

   @Nullable
   public String removeActiveRecord(Vector3i pos) {
      return this.activeRecords.remove(pos);
   }

   public void setCooldown(Key cooldownGroup, int ticks) {
      if (ticks == 0) {
         this.activeCooldowns.removeInt(cooldownGroup.asString());
      } else {
         this.activeCooldowns.put(cooldownGroup.asString(), this.session.getTicks() + ticks);
      }
   }

   public boolean hasCooldown(GeyserItemStack item) {
      UseCooldown cooldown = item.getComponent(DataComponentTypes.USE_COOLDOWN);
      String cooldownGroup;
      if (cooldown != null && cooldown.cooldownGroup() != null) {
         cooldownGroup = cooldown.cooldownGroup().asString();
      } else {
         cooldownGroup = item.asItem().javaIdentifier();
      }

      return this.activeCooldowns.containsKey(cooldownGroup);
   }

   public void tick() {
      if (!this.activeCooldowns.isEmpty()) {
         int ticks = this.session.getTicks();
         Iterator<Object2IntMap.Entry<String>> it = Object2IntMaps.fastIterator(this.activeCooldowns);

         while (it.hasNext()) {
            Object2IntMap.Entry<String> entry = it.next();
            if (entry.getIntValue() <= ticks) {
               it.remove();
            }
         }
      }
   }

   @Generated
   public ScoreboardUpdater.ScoreboardSession getScoreboardSession() {
      return this.scoreboardSession;
   }

   @Generated
   @NonNull
   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   @Generated
   public Difficulty getDifficulty() {
      return this.difficulty;
   }

   @Generated
   public void setDifficulty(final Difficulty difficulty) {
      this.difficulty = difficulty;
   }

   @Generated
   public boolean isEditingSignOnFront() {
      return this.editingSignOnFront;
   }

   @Generated
   public void setEditingSignOnFront(final boolean editingSignOnFront) {
      this.editingSignOnFront = editingSignOnFront;
   }
}
