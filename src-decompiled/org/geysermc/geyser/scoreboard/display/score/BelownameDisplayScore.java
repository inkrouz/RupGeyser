package org.geysermc.geyser.scoreboard.display.score;

import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.ScoreReference;
import org.geysermc.geyser.scoreboard.display.slot.DisplaySlot;

public class BelownameDisplayScore extends DisplayScore {
   private final PlayerEntity player;

   public BelownameDisplayScore(DisplaySlot slot, long scoreId, ScoreReference reference, PlayerEntity player) {
      super(slot, scoreId, reference);
      this.player = player;
   }

   @Override
   public void update(Objective objective) {
   }

   public PlayerEntity player() {
      return this.player;
   }

   @Override
   public void markUpdated() {
      super.markUpdated();
   }

   public ScoreReference reference() {
      return this.reference;
   }
}
