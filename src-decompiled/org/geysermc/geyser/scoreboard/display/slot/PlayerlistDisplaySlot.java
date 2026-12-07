package org.geysermc.geyser.scoreboard.display.slot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.ScoreReference;
import org.geysermc.geyser.scoreboard.UpdateType;
import org.geysermc.geyser.scoreboard.display.score.PlayerlistDisplayScore;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;

public class PlayerlistDisplaySlot extends DisplaySlot {
   private final Long2ObjectMap<PlayerlistDisplayScore> displayScores = new Long2ObjectOpenHashMap<>();
   private final List<PlayerlistDisplayScore> removedScores = Collections.synchronizedList(new ArrayList<>());

   public PlayerlistDisplaySlot(GeyserSession session, Objective objective) {
      super(session, objective, ScoreboardPosition.PLAYER_LIST);
      this.registerExisting();
   }

   @Override
   protected void render0(List<ScoreInfo> addScores, List<ScoreInfo> removeScores) {
      boolean objectiveAdd = this.updateType == UpdateType.ADD;
      boolean objectiveUpdate = this.updateType == UpdateType.UPDATE;
      boolean objectiveNothing = this.updateType == UpdateType.NOTHING;
      if (objectiveNothing) {
         ArrayList<PlayerlistDisplayScore> removedScoresCopy = new ArrayList<>(this.removedScores);

         for (PlayerlistDisplayScore removedScore : removedScoresCopy) {
            if (removedScore.cachedInfo() != null) {
               ScoreInfo cachedInfo = removedScore.cachedInfo();
               removeScores.add(new ScoreInfo(cachedInfo.getScoreboardId(), cachedInfo.getObjectiveId(), 0));
            }
         }

         this.removedScores.removeAll(removedScoresCopy);
      } else {
         this.removedScores.clear();
      }

      synchronized (this.displayScores) {
         Iterator<PlayerlistDisplayScore> iterator = this.displayScores.values().iterator();

         while (iterator.hasNext()) {
            PlayerlistDisplayScore score = iterator.next();
            if (score.referenceRemoved()) {
               ScoreInfo cachedInfo = score.cachedInfo();
               if (cachedInfo != null) {
                  removeScores.add(new ScoreInfo(cachedInfo.getScoreboardId(), cachedInfo.getObjectiveId(), 0));
               }

               iterator.remove();
            } else {
               boolean add = objectiveAdd || objectiveUpdate;
               boolean exists = score.exists();
               if (score.shouldUpdate()) {
                  score.update(this.objective);
                  add = true;
               }

               if (add) {
                  addScores.add(score.cachedInfo());
               }

               if (add && exists && objectiveNothing) {
                  ScoreInfo cachedInfo = score.cachedInfo();
                  removeScores.add(new ScoreInfo(cachedInfo.getScoreboardId(), cachedInfo.getObjectiveId(), 0));
               }
            }
         }
      }

      if (objectiveUpdate) {
         this.sendRemoveObjective();
      }

      if (objectiveAdd || objectiveUpdate) {
         this.sendDisplayObjective();
      }

      this.updateType = UpdateType.NOTHING;
   }

   @Override
   public void addScore(ScoreReference reference) {
      List<PlayerEntity> players = this.session.getEntityCache().getPlayersByName(reference.name());
      SessionPlayerEntity selfPlayer = this.session.getPlayerEntity();
      if (reference.name().equals(selfPlayer.getUsername())) {
         players.add(selfPlayer);
      }

      synchronized (this.displayScores) {
         for (PlayerEntity player : players) {
            PlayerlistDisplayScore score = new PlayerlistDisplayScore(this, this.objective.getScoreboard().nextDisplayId(), reference, player.geyserId());
            this.displayScores.put(player.geyserId(), score);
         }
      }
   }

   private void registerExisting() {
      this.playerRegistered(this.session.getPlayerEntity());
      this.session.getEntityCache().forEachPlayerEntity(this::playerRegistered);
   }

   @Override
   public void playerRegistered(PlayerEntity player) {
      ScoreReference reference = this.objective.getScores().get(player.getUsername());
      if (reference != null) {
         PlayerlistDisplayScore score = new PlayerlistDisplayScore(this, this.objective.getScoreboard().nextDisplayId(), reference, player.geyserId());
         synchronized (this.displayScores) {
            this.displayScores.put(player.geyserId(), score);
         }
      }
   }

   @Override
   public void playerRemoved(PlayerEntity player) {
      PlayerlistDisplayScore score;
      synchronized (this.displayScores) {
         score = this.displayScores.remove(player.geyserId());
      }

      if (score != null) {
         this.removedScores.add(score);
      }
   }
}
