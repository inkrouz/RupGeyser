package org.geysermc.geyser.scoreboard.display.slot;

import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.LongSet;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.scoreboard.Objective;
import org.geysermc.geyser.scoreboard.ScoreReference;
import org.geysermc.geyser.scoreboard.UpdateType;
import org.geysermc.geyser.scoreboard.display.score.BelownameDisplayScore;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.BlankFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.FixedFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.NumberFormat;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.StyledFormat;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;

public class BelownameDisplaySlot extends DisplaySlot {
   private final Long2ObjectMap<BelownameDisplayScore> displayScores = new Long2ObjectOpenHashMap<>();

   public BelownameDisplaySlot(GeyserSession session, Objective objective) {
      super(session, objective, ScoreboardPosition.BELOW_NAME);
   }

   @Override
   protected void render0(List<ScoreInfo> addScores, List<ScoreInfo> removeScores) {
      if (this.updateType == UpdateType.ADD) {
         this.updateType = UpdateType.NOTHING;
         this.session.getEntityCache().forEachPlayerEntity(this::playerRegistered);
      } else {
         LongSet skipUpdate = null;
         if (this.updateType == UpdateType.UPDATE) {
            skipUpdate = new LongOpenHashSet(this.displayScores.size());
         }

         synchronized (this.displayScores) {
            for (BelownameDisplayScore score : this.displayScores.values()) {
               if (score.shouldUpdate()) {
                  if (skipUpdate != null) {
                     skipUpdate.add(score.player().geyserId());
                  }

                  if (score.referenceRemoved()) {
                     this.setBelowNameText(score.player(), null);
                  } else {
                     score.markUpdated();
                     this.setBelowNameText(score.player(), score.reference());
                  }
               }
            }
         }

         if (skipUpdate != null) {
            LongSet finalSkipUpdate = skipUpdate;
            this.session.getEntityCache().forEachPlayerEntity(player -> {
               if (!finalSkipUpdate.contains(player.geyserId())) {
                  this.setBelowNameText(player, this.scoreFor(player.getUsername()));
               }
            });
         }

         this.updateType = UpdateType.NOTHING;
      }
   }

   @Override
   public void remove() {
      this.updateType = UpdateType.REMOVE;
      this.session.getEntityCache().forEachPlayerEntity(this::clearBelowNameText);
   }

   @Override
   public void addScore(ScoreReference reference) {
      this.addDisplayScore(reference);
   }

   @Override
   public void playerRegistered(PlayerEntity player) {
      ScoreReference reference = this.scoreFor(player.getUsername());
      this.setBelowNameText(player, reference);
      if (reference != null) {
         this.addDisplayScore(player, reference).markUpdated();
      }
   }

   @Override
   public void playerRemoved(PlayerEntity player) {
      synchronized (this.displayScores) {
         this.displayScores.remove(player.geyserId());
      }
   }

   private void addDisplayScore(ScoreReference reference) {
      for (PlayerEntity player : this.session.getEntityCache().getPlayersByName(reference.name())) {
         this.addDisplayScore(player, reference);
      }
   }

   private BelownameDisplayScore addDisplayScore(PlayerEntity player, ScoreReference reference) {
      BelownameDisplayScore score = new BelownameDisplayScore(this, this.objective.getScoreboard().nextDisplayId(), reference, player);
      synchronized (this.displayScores) {
         this.displayScores.put(player.geyserId(), score);
         return score;
      }
   }

   private void setBelowNameText(PlayerEntity player, ScoreReference reference) {
      player.setBelowNameText(this.calculateBelowNameText(reference));
      player.updateBedrockMetadata();
   }

   private void clearBelowNameText(PlayerEntity player) {
      player.setBelowNameText(null);
      player.updateBedrockMetadata();
   }

   private String calculateBelowNameText(ScoreReference reference) {
      NumberFormat numberFormat = null;
      int score = 0;
      if (reference != null) {
         score = reference.score();
         numberFormat = reference.numberFormat();
      }

      if (numberFormat == null) {
         numberFormat = this.objective.getNumberFormat();
      }

      String numberString;
      if (numberFormat instanceof BlankFormat) {
         numberString = "";
      } else if (numberFormat instanceof FixedFormat fixedFormat) {
         numberString = MessageTranslator.convertMessageRaw(fixedFormat.getValue(), this.session.locale());
      } else if (numberFormat instanceof StyledFormat styledFormat) {
         numberString = MessageTranslator.convertMessage(
            Component.text(score, MessageTranslator.getStyleFromNbtMap(styledFormat.getStyle())), this.session.locale()
         );
      } else {
         numberString = String.valueOf(score);
      }

      return numberString + " §r" + this.objective.getDisplayName();
   }

   private ScoreReference scoreFor(String username) {
      return this.objective.getScores().get(username);
   }
}
