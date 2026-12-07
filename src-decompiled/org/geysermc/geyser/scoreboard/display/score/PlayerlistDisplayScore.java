package org.geysermc.geyser.scoreboard.display.score;

import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo.ScorerType;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.ScoreReference;
import org.geysermc.geyser.scoreboard.display.slot.DisplaySlot;

public final class PlayerlistDisplayScore extends DisplayScore {
   private final long playerId;
   private ScoreInfo cachedInfo;

   public PlayerlistDisplayScore(DisplaySlot slot, long scoreId, ScoreReference reference, long playerId) {
      super(slot, scoreId, reference);
      this.playerId = playerId;
   }

   @Override
   public boolean shouldUpdate() {
      return this.cachedInfo == null || this.cachedInfo.getScore() != this.reference.score();
   }

   @Override
   public void update(Objective objective) {
      this.cachedInfo = new ScoreInfo(this.id, this.slot.objectiveId(), this.reference.score(), ScorerType.PLAYER, this.playerId);
   }

   public ScoreInfo cachedInfo() {
      return this.cachedInfo;
   }

   public boolean exists() {
      return this.cachedInfo != null;
   }
}
