package org.geysermc.geyser.scoreboard.display.slot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.ScoreReference;
import org.geysermc.geyser.scoreboard.Team;
import org.geysermc.geyser.scoreboard.UpdateType;
import org.geysermc.geyser.scoreboard.display.score.SidebarDisplayScore;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.ChatColor;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;

public final class SidebarDisplaySlot extends DisplaySlot {
   private static final int SCORE_DISPLAY_LIMIT = 15;
   private static final Comparator<ScoreReference> SCORE_DISPLAY_ORDER = Comparator.<ScoreReference, Integer>comparing(ScoreReference::score)
      .reversed()
      .thenComparing(ScoreReference::name, String.CASE_INSENSITIVE_ORDER);
   private List<SidebarDisplayScore> displayScores = new ArrayList<>(15);
   private final List<SidebarDisplayScore> displayScoresCopy = new ArrayList<>(15);

   public SidebarDisplaySlot(GeyserSession session, Objective objective, ScoreboardPosition position) {
      super(session, objective, position);
   }

   @Override
   protected void render0(List<ScoreInfo> addScores, List<ScoreInfo> removeScores) {
      List<SidebarDisplayScore> newDisplayScores = this.objective
         .getScores()
         .values()
         .stream()
         .filter(scorex -> !scorex.hidden())
         .sorted(SCORE_DISPLAY_ORDER)
         .limit(15L)
         .map(reference -> {
            Iterator<SidebarDisplayScore> iterator = this.displayScoresCopy.iterator();

            while (iterator.hasNext()) {
               SidebarDisplayScore scorex = iterator.next();
               if (scorex.name().equals(reference.name())) {
                  iterator.remove();
                  return scorex;
               }
            }

            return new SidebarDisplayScore(this, this.objective.getScoreboard().nextDisplayId(), reference);
         })
         .collect(Collectors.toList());
      this.displayScores = newDisplayScores;

      for (SidebarDisplayScore score : this.displayScoresCopy) {
         ScoreInfo cachedInfo = score.cachedInfo();
         removeScores.add(new ScoreInfo(cachedInfo.getScoreboardId(), cachedInfo.getObjectiveId(), 0));
      }

      this.displayScoresCopy.clear();
      this.displayScoresCopy.addAll(newDisplayScores);
      if (!this.displayScores.isEmpty()) {
         SidebarDisplayScore lastScore = null;
         int count = 0;

         for (SidebarDisplayScore score : this.displayScores) {
            if (lastScore == null) {
               lastScore = score;
            } else {
               if (score.score() == lastScore.score()) {
                  if (count == 0) {
                     lastScore.order(ChatColor.colorDisplayOrder(count++));
                  }

                  score.order(ChatColor.colorDisplayOrder(count++));
               } else {
                  if (count == 0) {
                     lastScore.order(null);
                  }

                  count = 0;
               }

               lastScore = score;
            }
         }

         if (count == 0 && lastScore != null) {
            lastScore.order(null);
         }
      }

      boolean objectiveAdd = this.updateType == UpdateType.ADD;
      boolean objectiveUpdate = this.updateType == UpdateType.UPDATE;

      for (SidebarDisplayScore scorex : this.displayScores) {
         Team team = scorex.team();
         boolean add = objectiveAdd || objectiveUpdate;
         boolean exists = scorex.exists();
         if (team != null && (team.isRemoved() || !team.hasEntity(scorex.name()))) {
            scorex.team(null);
            add = true;
         }

         if (scorex.shouldUpdate()) {
            scorex.update(this.objective);
            add = true;
         }

         if (add) {
            addScores.add(scorex.cachedInfo());
         }

         if (add && exists && !objectiveUpdate && !objectiveAdd && !scorex.onlyScoreValueChanged()) {
            ScoreInfo cachedInfo = scorex.cachedInfo();
            removeScores.add(new ScoreInfo(cachedInfo.getScoreboardId(), cachedInfo.getObjectiveId(), 0));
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
   }

   @Override
   public void playerRegistered(PlayerEntity player) {
   }

   @Override
   public void playerRemoved(PlayerEntity player) {
   }

   public void setUpdateTypeAdd() {
      this.updateType = UpdateType.ADD;
   }

   public void setTeamFor(Team team, Set<String> entities) {
      for (SidebarDisplayScore score : this.displayScores) {
         if (entities.contains(score.name())) {
            score.team(team);
         }
      }
   }
}
