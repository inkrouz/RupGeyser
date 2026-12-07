package org.geysermc.geyser.scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.scoreboard.display.slot.DisplaySlot;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.chat.numbers.NumberFormat;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreType;

public final class Objective {
   private final Scoreboard scoreboard;
   private final List<DisplaySlot> activeSlots = new ArrayList<>();
   private final String objectiveName;
   private final Map<String, ScoreReference> scores = new ConcurrentHashMap<>();
   private String displayName;
   private NumberFormat numberFormat;
   private ScoreType type;

   public Objective(Scoreboard scoreboard, String objectiveName) {
      this.scoreboard = scoreboard;
      this.objectiveName = objectiveName;
   }

   public void registerScore(String id, int score, Component displayName, NumberFormat numberFormat) {
      if (!this.scores.containsKey(id)) {
         ScoreReference reference = new ScoreReference(this.scoreboard, id, score, displayName, numberFormat);
         this.scores.put(id, reference);

         for (DisplaySlot slot : this.activeSlots) {
            slot.addScore(reference);
         }
      }
   }

   public void setScore(String id, int score, Component displayName, NumberFormat numberFormat) {
      ScoreReference stored = this.scores.get(id);
      if (stored != null) {
         stored.updateProperties(score, displayName, numberFormat);
      } else {
         this.registerScore(id, score, displayName, numberFormat);
      }
   }

   public void removeScore(String id) {
      ScoreReference stored = this.scores.remove(id);
      if (stored != null) {
         stored.markDeleted();
      }
   }

   public void updateProperties(Component displayNameComponent, ScoreType type, NumberFormat format) {
      String displayName = MessageTranslator.convertMessageRaw(displayNameComponent, this.scoreboard.session().locale()).replace("%", "%%");
      boolean changed = !Objects.equals(this.displayName, displayName) || this.type != type;
      this.displayName = displayName;
      this.type = type;
      if (!Objects.equals(this.numberFormat, format)) {
         this.numberFormat = format;

         for (ScoreReference score : this.scores.values()) {
            if (score.numberFormat() == null) {
               score.markChanged();
            }
         }
      }

      if (changed) {
         for (DisplaySlot slot : this.activeSlots) {
            slot.markNeedsUpdate();
         }
      }
   }

   public boolean hasDisplaySlot() {
      return !this.activeSlots.isEmpty();
   }

   public void addDisplaySlot(DisplaySlot slot) {
      this.activeSlots.add(slot);
   }

   public void removeDisplaySlot(DisplaySlot slot) {
      this.activeSlots.remove(slot);
   }

   @Generated
   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   @Generated
   public List<DisplaySlot> getActiveSlots() {
      return this.activeSlots;
   }

   @Generated
   public String getObjectiveName() {
      return this.objectiveName;
   }

   @Generated
   public Map<String, ScoreReference> getScores() {
      return this.scores;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public NumberFormat getNumberFormat() {
      return this.numberFormat;
   }

   @Generated
   public ScoreType getType() {
      return this.type;
   }
}
