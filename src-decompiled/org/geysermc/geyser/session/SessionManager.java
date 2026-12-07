package org.geysermc.geyser.session;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.text.GeyserLocale;

public final class SessionManager {
   private final Set<GeyserSession> pendingSessions = ConcurrentHashMap.newKeySet();
   private final Map<UUID, GeyserSession> sessions = new ConcurrentHashMap<>();

   public void addPendingSession(GeyserSession session) {
      this.pendingSessions.add(session);
   }

   public void addSession(UUID uuid, GeyserSession session) {
      this.pendingSessions.remove(session);
      this.sessions.put(uuid, session);
   }

   public void removeSession(GeyserSession session) {
      UUID uuid = session.getPlayerEntity().uuid();
      if (uuid == null || this.sessions.remove(uuid) == null) {
         this.pendingSessions.remove(session);
      }
   }

   public boolean isXuidAlreadyPending(String xuid) {
      for (GeyserSession session : this.pendingSessions) {
         if (session.xuid().equals(xuid)) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public GeyserSession sessionByXuid(@NonNull String xuid) {
      Objects.requireNonNull(xuid);

      for (GeyserSession session : this.sessions.values()) {
         if (session.xuid().equals(xuid)) {
            return session;
         }
      }

      return null;
   }

   public List<GeyserSession> getAllSessions() {
      return ImmutableList.builder().addAll(this.pendingSessions).addAll(this.sessions.values()).build();
   }

   public void disconnectAll(String message) {
      for (GeyserSession session : this.getAllSessions()) {
         session.disconnect(GeyserLocale.getPlayerLocaleString(message, session.locale()));
      }
   }

   public int size() {
      return this.pendingSessions.size() + this.sessions.size();
   }

   @Generated
   Set<GeyserSession> getPendingSessions() {
      return this.pendingSessions;
   }

   @Generated
   public Map<UUID, GeyserSession> getSessions() {
      return this.sessions;
   }
}
