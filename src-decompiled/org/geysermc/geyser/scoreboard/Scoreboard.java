package org.geysermc.geyser.scoreboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumConstraint;
import org.cloudburstmc.protocol.bedrock.packet.RemoveObjectivePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetScorePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetScorePacket.Action;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.scoreboard.display.slot.BelownameDisplaySlot;
import org.geysermc.geyser.scoreboard.display.slot.DisplaySlot;
import org.geysermc.geyser.scoreboard.display.slot.PlayerlistDisplaySlot;
import org.geysermc.geyser.scoreboard.display.slot.SidebarDisplaySlot;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.NameTagVisibility;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.ScoreboardPosition;
import org.geysermc.mcprotocollib.protocol.data.game.scoreboard.TeamColor;
import org.jetbrains.annotations.Contract;

public final class Scoreboard {
   private static final boolean SHOW_SCOREBOARD_LOGS = Boolean.parseBoolean(System.getProperty("Geyser.ShowScoreboardLogs", "true"));
   private static final boolean ADD_TEAM_SUGGESTIONS = Boolean.parseBoolean(
      System.getProperty("Geyser.AddTeamSuggestions", String.valueOf(GeyserImpl.getInstance().config().advanced().addTeamSuggestions()))
   );
   private final GeyserSession session;
   private final GeyserLogger logger;
   private final AtomicLong nextDisplaySlotId = new AtomicLong(0L);
   private final AtomicLong nextUpdateId = new AtomicLong(0L);
   private final Map<String, Objective> objectives = new ConcurrentHashMap<>();
   private final Map<ScoreboardPosition, DisplaySlot> objectiveSlots = Collections.synchronizedMap(new EnumMap<>(ScoreboardPosition.class));
   private final List<DisplaySlot> removedSlots = Collections.synchronizedList(new ArrayList<>());
   private final Map<String, Team> teams = new ConcurrentHashMap<>();
   private final Map<String, Team> playerToTeam = new Object2ObjectOpenHashMap<>();
   private final AtomicBoolean updateLockActive = new AtomicBoolean(false);
   private int lastAddScoreCount = 0;
   private int lastRemoveScoreCount = 0;
   @Nullable
   private TeamColor lastDisplayedSidebarColor = null;
   @Nullable
   private String lastDisplayedSidebarId = null;

   public Scoreboard(GeyserSession session) {
      this.session = session;
      this.logger = GeyserImpl.getInstance().getLogger();
   }

   public void removeScoreboard() {
      HashMap<ScoreboardPosition, DisplaySlot> copy = new HashMap<>(this.objectiveSlots);
      this.objectiveSlots.clear();

      for (DisplaySlot slot : copy.values()) {
         slot.remove();
      }
   }

   @Nullable
   public Objective registerNewObjective(String objectiveId) {
      Objective objective = this.objectives.get(objectiveId);
      if (objective != null) {
         if (SHOW_SCOREBOARD_LOGS) {
            this.logger.warning("An objective with the same name '" + objectiveId + "' already exists! Ignoring new objective!");
         }

         return null;
      } else {
         objective = new Objective(this, objectiveId);
         this.objectives.put(objectiveId, objective);
         return objective;
      }
   }

   public void displayObjective(String objectiveId, ScoreboardPosition slot) {
      if (objectiveId.isEmpty()) {
         DisplaySlot display = this.objectiveSlots.get(slot);
         if (display != null) {
            this.removedSlots.add(display);
            this.objectiveSlots.remove(slot, display);
            Objective objective = display.objective();
            objective.removeDisplaySlot(display);
         }
      } else {
         Objective objective = this.objectives.get(objectiveId);
         if (objective != null) {
            DisplaySlot display = this.objectiveSlots.get(slot);
            if (display != null && display.objective() != objective) {
               this.removedSlots.add(display);
            }
            display = (DisplaySlot)(switch (DisplaySlot.slotCategory(slot)) {
               case SIDEBAR -> new SidebarDisplaySlot(this.session, objective, slot);
               case BELOW_NAME -> new BelownameDisplaySlot(this.session, objective);
               case PLAYER_LIST -> new PlayerlistDisplaySlot(this.session, objective);
               default -> throw new IllegalStateException("Unexpected value: " + slot);
            });
            this.objectiveSlots.put(slot, display);
            objective.addDisplaySlot(display);
         }
      }
   }

   public void registerNewTeam(String teamName, String[] players, Component prefix, Component suffix, NameTagVisibility visibility, @Nullable TeamColor color) {
      Team team = this.teams.get(teamName);
      if (team != null) {
         if (SHOW_SCOREBOARD_LOGS) {
            this.logger.info("Ignoring team %s for %s. It overrides without removing old team.".formatted(teamName, this.session.javaUsername()));
         }
      } else {
         team = new Team(this, teamName, players, prefix, suffix, visibility, color);
         this.teams.put(teamName, team);
         if (ADD_TEAM_SUGGESTIONS) {
            this.session.addCommandEnum("Geyser_Teams", team.id());
         }
      }
   }

   public void onUpdate() {
      if (!this.updateLockActive.getAndSet(true)) {
         List<ScoreInfo> addScores = new ArrayList<>(this.lastAddScoreCount);
         List<ScoreInfo> removeScores = new ArrayList<>(this.lastRemoveScoreCount);
         Team playerTeam = this.getTeamFor(this.session.getPlayerEntity().getUsername());
         DisplaySlot correctSidebarSlot = null;
         if (playerTeam != null && playerTeam.color() != null) {
            for (DisplaySlot slot : this.objectiveSlots.values()) {
               if (slot.updateType() != UpdateType.REMOVE && playerTeam.color() == slot.teamColor()) {
                  correctSidebarSlot = slot;
               }
            }
         }

         if (correctSidebarSlot == null) {
            correctSidebarSlot = this.objectiveSlots.get(ScoreboardPosition.SIDEBAR);
         }

         TeamColor sidebarColor = null;
         String sidebarObjectiveId = null;
         if (correctSidebarSlot != null) {
            sidebarColor = correctSidebarSlot.teamColor();
            sidebarObjectiveId = correctSidebarSlot.objectiveId();
         }

         if (this.lastDisplayedSidebarColor != sidebarColor) {
            if (this.lastDisplayedSidebarId != null && !this.lastDisplayedSidebarId.equals(sidebarObjectiveId)) {
               RemoveObjectivePacket packet = new RemoveObjectivePacket();
               packet.setObjectiveId(this.lastDisplayedSidebarId);
               this.session.sendUpstreamPacket(packet);
            }

            if (correctSidebarSlot instanceof SidebarDisplaySlot slotx) {
               slotx.setUpdateTypeAdd();
            }
         }

         this.lastDisplayedSidebarColor = sidebarColor;
         this.lastDisplayedSidebarId = sidebarObjectiveId;
         ArrayList<DisplaySlot> actualRemovedSlots = new ArrayList<>(this.removedSlots);

         for (DisplaySlot slotx : actualRemovedSlots) {
            slotx.remove();
         }

         this.removedSlots.removeAll(actualRemovedSlots);
         this.handleDisplaySlot(this.objectiveSlots.get(ScoreboardPosition.PLAYER_LIST), addScores, removeScores);
         this.handleDisplaySlot(correctSidebarSlot, addScores, removeScores);
         this.handleDisplaySlot(this.objectiveSlots.get(ScoreboardPosition.BELOW_NAME), addScores, removeScores);
         if (!removeScores.isEmpty()) {
            SetScorePacket packet = new SetScorePacket();
            packet.setAction(Action.REMOVE);
            packet.setInfos(removeScores);
            this.session.sendUpstreamPacket(packet);
         }

         if (!addScores.isEmpty()) {
            SetScorePacket packet = new SetScorePacket();
            packet.setAction(Action.SET);
            packet.setInfos(addScores);
            this.session.sendUpstreamPacket(packet);
         }

         this.lastAddScoreCount = addScores.size();
         this.lastRemoveScoreCount = removeScores.size();
         this.updateLockActive.set(false);
      }
   }

   private void handleDisplaySlot(DisplaySlot slot, List<ScoreInfo> addScores, List<ScoreInfo> removeScores) {
      if (slot != null) {
         slot.render(addScores, removeScores);
      }
   }

   public Objective getObjective(String objectiveName) {
      return this.objectives.get(objectiveName);
   }

   public void removeObjective(Objective objective) {
      this.objectives.remove(objective.getObjectiveName());

      for (DisplaySlot slot : objective.getActiveSlots()) {
         this.objectiveSlots.remove(slot.position(), slot);
         this.removedSlots.add(slot);
      }
   }

   public void resetPlayerScores(String playerNameOrEntityUuid) {
      for (Objective objective : this.objectives.values()) {
         objective.removeScore(playerNameOrEntityUuid);
      }
   }

   public Team getTeam(String teamName) {
      return this.teams.get(teamName);
   }

   public Team getTeamFor(String playerNameOrEntityUuid) {
      return this.playerToTeam.get(playerNameOrEntityUuid);
   }

   public void removeTeam(String teamName) {
      Team remove = this.teams.remove(teamName);
      if (remove != null) {
         remove.remove();
         this.session.removeCommandEnum("Geyser_Teams", remove.id());
      }
   }

   @Contract("-> new")
   public Map<String, Set<CommandEnumConstraint>> getTeamNames() {
      return this.teams
         .keySet()
         .stream()
         .collect(Collectors.toMap(Function.identity(), o -> EnumSet.noneOf(CommandEnumConstraint.class), (o1, o2) -> o1, LinkedHashMap::new));
   }

   public void playerRegistered(PlayerEntity player) {
      for (DisplaySlot slot : this.objectiveSlots.values()) {
         slot.playerRegistered(player);
      }
   }

   public void playerRemoved(PlayerEntity player) {
      for (DisplaySlot slot : this.objectiveSlots.values()) {
         slot.playerRemoved(player);
      }
   }

   public void entityRegistered(Entity entity) {
      Team team = this.getTeamFor(entity.teamIdentifier());
      if (team != null) {
         team.onEntitySpawn(entity);
      }
   }

   public void entityRemoved(Entity entity) {
      Team team = this.getTeamFor(entity.teamIdentifier());
      if (team != null) {
         team.onEntityRemove(entity);
      }
   }

   public void setTeamFor(Team team, Set<String> entities) {
      for (DisplaySlot slot : this.objectiveSlots.values()) {
         if (slot instanceof SidebarDisplaySlot sidebar) {
            sidebar.setTeamFor(team, entities);
         }
      }
   }

   public long nextDisplayId() {
      return this.nextDisplaySlotId.getAndIncrement();
   }

   public long nextUpdateId() {
      return this.nextUpdateId.getAndIncrement();
   }

   public GeyserSession session() {
      return this.session;
   }

   @Generated
   public Map<ScoreboardPosition, DisplaySlot> getObjectiveSlots() {
      return this.objectiveSlots;
   }

   @Generated
   public Map<String, Team> getPlayerToTeam() {
      return this.playerToTeam;
   }
}
