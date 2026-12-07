package org.geysermc.geyser.scoreboard;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldCache;
import org.geysermc.geyser.text.GeyserLocale;

public final class ScoreboardUpdater extends Thread {
   public static final int FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD;
   public static final int SECOND_SCORE_PACKETS_PER_SECOND_THRESHOLD = 250;
   private static final int FIRST_MILLIS_BETWEEN_UPDATES = 250;
   private static final int SECOND_MILLIS_BETWEEN_UPDATES = 1000;
   private static final boolean DEBUG_ENABLED;
   private final GeyserImpl geyser = GeyserImpl.getInstance();
   private long lastUpdate = System.currentTimeMillis();
   private long lastPacketsPerSecondUpdate = System.currentTimeMillis();
   private volatile boolean shutdown;

   public static ScoreboardUpdater init() {
      ScoreboardUpdater updater = new ScoreboardUpdater();
      updater.start();
      return updater;
   }

   public void shutdown() {
      this.shutdown = true;
      this.interrupt();
   }

   @Override
   public void run() {
      while (!this.shutdown) {
         try {
            long timeTillAction = this.getTimeTillNextAction();
            if (timeTillAction > 0L) {
               this.sleepFor(timeTillAction);
            } else {
               long currentTime = System.currentTimeMillis();
               Collection<GeyserSession> sessions = this.geyser.getSessionManager().getSessions().values();
               if (currentTime - this.lastPacketsPerSecondUpdate >= 1000L) {
                  this.lastPacketsPerSecondUpdate = currentTime;

                  for (GeyserSession session : sessions) {
                     ScoreboardUpdater.ScoreboardSession scoreboardSession = session.getWorldCache().getScoreboardSession();
                     int oldPps = scoreboardSession.getPacketsPerSecond();
                     int newPps = scoreboardSession.getPendingPacketsPerSecond().get();
                     scoreboardSession.packetsPerSecond = newPps;
                     scoreboardSession.pendingPacketsPerSecond.set(0);
                     if (oldPps >= FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD && newPps < FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD) {
                        session.getWorldCache().getScoreboard().onUpdate();
                     }
                  }
               }

               if (currentTime - this.lastUpdate >= 250L) {
                  this.lastUpdate = currentTime;

                  for (GeyserSession sessionx : sessions) {
                     WorldCache worldCache = sessionx.getWorldCache();
                     ScoreboardUpdater.ScoreboardSession scoreboardSession = worldCache.getScoreboardSession();
                     int pps = scoreboardSession.getPacketsPerSecond();
                     if (pps >= FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD) {
                        boolean reachedSecondThreshold = pps >= 250;
                        int millisBetweenUpdates = reachedSecondThreshold ? 1000 : 250;
                        if (currentTime - scoreboardSession.lastUpdate >= (long)millisBetweenUpdates) {
                           worldCache.getScoreboard().onUpdate();
                           scoreboardSession.lastUpdate = currentTime;
                           if (DEBUG_ENABLED && currentTime - scoreboardSession.lastLog >= 60000L) {
                              int threshold = reachedSecondThreshold ? 250 : FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD;
                              this.geyser
                                 .getLogger()
                                 .info(
                                    GeyserLocale.getLocaleStringLog(
                                          "geyser.scoreboard.updater.threshold_reached.log", sessionx.bedrockUsername(), threshold, pps
                                       )
                                       + GeyserLocale.getLocaleStringLog("geyser.scoreboard.updater.threshold_reached", (double)millisBetweenUpdates / 1000.0)
                                 );
                              scoreboardSession.lastLog = currentTime;
                           }
                        }
                     }
                  }
               }

               if (DEBUG_ENABLED) {
                  long timeSpent = System.currentTimeMillis() - currentTime;
                  if (timeSpent > 0L) {
                     this.geyser.getLogger().info(String.format("Scoreboard updater: took %s ms. Updated %s players", timeSpent, sessions.size()));
                  }
               }

               long timeTillNextAction = this.getTimeTillNextAction();
               this.sleepFor(timeTillNextAction);
            }
         } catch (Throwable var14) {
            this.geyser.getLogger().error("Error while translating scoreboard information!", var14);
            this.sleepFor(250L);
         }
      }
   }

   private long getTimeTillNextAction() {
      long currentTime = System.currentTimeMillis();
      long timeUntilNextUpdate = 250L - (currentTime - this.lastUpdate);
      long timeUntilPacketReset = 1000L - (currentTime - this.lastPacketsPerSecondUpdate);
      return Math.min(timeUntilNextUpdate, timeUntilPacketReset);
   }

   private void sleepFor(long millis) {
      if (millis > 0L) {
         try {
            Thread.sleep(millis);
         } catch (InterruptedException var4) {
         }
      }
   }

   static {
      GeyserConfig config = GeyserImpl.getInstance().config();
      FIRST_SCORE_PACKETS_PER_SECOND_THRESHOLD = Math.min(config.advanced().scoreboardPacketThreshold(), 250);
      DEBUG_ENABLED = config.debugMode();
   }

   public static final class ScoreboardSession {
      private final GeyserSession session;
      private final AtomicInteger pendingPacketsPerSecond = new AtomicInteger(0);
      private int packetsPerSecond;
      private long lastUpdate;
      private long lastLog;

      @Generated
      public ScoreboardSession(final GeyserSession session) {
         this.session = session;
      }

      @Generated
      public GeyserSession getSession() {
         return this.session;
      }

      @Generated
      public AtomicInteger getPendingPacketsPerSecond() {
         return this.pendingPacketsPerSecond;
      }

      @Generated
      public int getPacketsPerSecond() {
         return this.packetsPerSecond;
      }

      @Generated
      public long getLastUpdate() {
         return this.lastUpdate;
      }

      @Generated
      public long getLastLog() {
         return this.lastLog;
      }
   }
}
