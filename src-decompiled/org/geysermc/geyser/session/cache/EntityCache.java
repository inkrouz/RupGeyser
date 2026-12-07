package org.geysermc.geyser.session.cache;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Consumer;
import lombok.Generated;
import org.geysermc.geyser.entity.EntitySpectateHelper;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.Tickable;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2LongMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.scoreboard.Scoreboard;
import org.geysermc.geyser.session.GeyserSession;

public class EntityCache {
   private final GeyserSession session;
   private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
   private final Long2ObjectMap<Entity> entities = new Long2ObjectOpenHashMap<>();
   private final List<Tickable> tickableEntities = new ObjectArrayList<>();
   private final Int2LongMap entityIdTranslations = new Int2LongOpenHashMap();
   private final Object2LongMap<UUID> entityUuidTranslations = new Object2LongOpenHashMap<>();
   private final Map<UUID, PlayerEntity> playerEntities = new Object2ObjectOpenHashMap<>();
   private final Map<UUID, BossBar> bossBars = new Object2ObjectOpenHashMap<>();
   private final Set<Entity> dirtyEntities = new ObjectOpenHashSet<>();
   private final AtomicLong nextEntityId = new AtomicLong(2L);

   public EntityCache(GeyserSession session) {
      this.session = session;
   }

   public long nextEntityId() {
      return this.nextEntityId.incrementAndGet();
   }

   public Long2ObjectMap<Entity> getEntitiesUnsafe() {
      return this.entities;
   }

   public void spawnEntity(Entity entity) {
      if (this.cacheEntity(entity)) {
         this.session.getWorldCache().getScoreboard().entityRegistered(entity);
         entity.spawnEntity();
         if (entity instanceof Tickable) {
            this.tickableEntities.add((Tickable)entity);
         }

         this.session.getWaypointCache().addEntity(entity);
      }
   }

   public boolean cacheEntity(Entity entity) {
      this.lock.writeLock().lock();

      boolean var2;
      try {
         if (this.entityIdTranslations.containsKey(entity.getEntityId())) {
            return false;
         }

         this.entityIdTranslations.put(entity.getEntityId(), entity.geyserId());
         this.entities.put(entity.geyserId(), entity);
         if (entity.uuid() != null) {
            this.entityUuidTranslations.put(entity.uuid(), entity.geyserId());
         }

         var2 = true;
      } finally {
         this.lock.writeLock().unlock();
      }

      return var2;
   }

   public long reassignGeyserId(Entity entity) {
      this.lock.writeLock().lock();

      long var4;
      try {
         long geyserId = this.nextEntityId();
         this.entities.remove(entity.geyserId());
         this.entities.put(geyserId, entity);
         this.entityIdTranslations.put(entity.getEntityId(), geyserId);
         if (entity.uuid() != null) {
            this.entityUuidTranslations.put(entity.uuid(), geyserId);
         }

         var4 = geyserId;
      } finally {
         this.lock.writeLock().unlock();
      }

      return var4;
   }

   public void removeEntity(Entity entity) {
      if (entity != null) {
         if (entity == this.session.getSpectatedEntity()) {
            EntitySpectateHelper.stop(this.session);
         }

         if (entity instanceof PlayerEntity player) {
            this.session.getPlayerWithCustomHeads().remove(player.uuid());
         }

         if (entity.isValid()) {
            entity.despawnEntity();
         }

         this.lock.writeLock().lock();

         try {
            this.entities.remove(this.entityIdTranslations.remove(entity.getEntityId()));
            if (entity.uuid() != null) {
               this.entityUuidTranslations.removeLong(entity.uuid());
            }
         } finally {
            this.lock.writeLock().unlock();
         }

         this.session.getWorldCache().getScoreboard().entityRemoved(entity);
         if (entity instanceof Tickable) {
            this.tickableEntities.remove(entity);
         }

         this.session.getWaypointCache().removeEntity(entity);
         this.dirtyEntities.remove(entity);
      }
   }

   public void markDirty(Entity entity) {
      this.dirtyEntities.add(entity);
   }

   public void removeAllEntities() {
      this.session.getWorldBorder().clearCollision();
      this.lock.writeLock().lock();

      try {
         for (Entity entity : new ArrayList<>(this.entities.values())) {
            this.removeEntity(entity);
         }
      } finally {
         this.lock.writeLock().unlock();
      }

      this.session.getPlayerWithCustomHeads().clear();
   }

   public Entity getEntityByGeyserId(long geyserId) {
      if (this.session.getTickEventLoop().inEventLoop()) {
         return this.getEntityByGeyserId0(geyserId);
      } else {
         this.lock.readLock().lock();

         Entity var3;
         try {
            var3 = this.getEntityByGeyserId0(geyserId);
         } finally {
            this.lock.readLock().unlock();
         }

         return var3;
      }
   }

   private Entity getEntityByGeyserId0(long geyserId) {
      return this.entities.get(geyserId);
   }

   public Entity getEntityByJavaId(int javaId) {
      if (javaId == this.session.getPlayerEntity().getEntityId()) {
         return this.session.getPlayerEntity();
      } else if (this.session.getTickEventLoop().inEventLoop()) {
         return this.getEntityByJavaId0(javaId);
      } else {
         this.lock.readLock().lock();

         Entity var2;
         try {
            var2 = this.getEntityByJavaId0(javaId);
         } finally {
            this.lock.readLock().unlock();
         }

         return var2;
      }
   }

   private Entity getEntityByJavaId0(int javaId) {
      return this.entities.get(this.entityIdTranslations.get(javaId));
   }

   public Entity getEntityByUuid(UUID uuid) {
      if (Objects.equals(uuid, this.session.getPlayerEntity().uuid())) {
         return this.session.getPlayerEntity();
      } else if (this.session.getTickEventLoop().inEventLoop()) {
         return this.getEntityByUuid0(uuid);
      } else {
         this.lock.readLock().lock();

         Entity var2;
         try {
            var2 = this.getEntityByUuid0(uuid);
         } finally {
            this.lock.readLock().unlock();
         }

         return var2;
      }
   }

   private Entity getEntityByUuid0(UUID uuid) {
      return this.entities.get(this.entityUuidTranslations.getLong(uuid));
   }

   public void addPlayerEntity(PlayerEntity entity) {
      synchronized (this.playerEntities) {
         boolean exists = this.playerEntities.putIfAbsent(entity.uuid(), entity) != null;
         if (exists) {
            return;
         }
      }

      Scoreboard scoreboard = this.session.getWorldCache().getScoreboard();
      scoreboard.playerRegistered(entity);
   }

   public PlayerEntity getPlayerEntity(UUID uuid) {
      synchronized (this.playerEntities) {
         return this.playerEntities.get(uuid);
      }
   }

   public List<PlayerEntity> getPlayersByName(String name) {
      ArrayList<PlayerEntity> list = new ArrayList<>();
      synchronized (this.playerEntities) {
         for (PlayerEntity player : this.playerEntities.values()) {
            if (name.equals(player.getUsername())) {
               list.add(player);
            }
         }

         return list;
      }
   }

   public PlayerEntity removePlayerEntity(UUID uuid) {
      PlayerEntity player;
      synchronized (this.playerEntities) {
         player = this.playerEntities.remove(uuid);
      }

      if (player != null) {
         this.session.getWorldCache().getScoreboard().playerRemoved(player);
      }

      return player;
   }

   public void forEachPlayerEntity(Consumer<PlayerEntity> player) {
      synchronized (this.playerEntities) {
         this.playerEntities.values().forEach(player);
      }
   }

   public void removeAllPlayerEntities() {
      synchronized (this.playerEntities) {
         this.playerEntities.clear();
      }
   }

   public void addBossBar(UUID uuid, BossBar bossBar) {
      this.bossBars.put(uuid, bossBar);
      bossBar.addBossBar();
   }

   public BossBar getBossBar(UUID uuid) {
      return this.bossBars.get(uuid);
   }

   public void removeBossBar(UUID uuid) {
      BossBar bossBar = this.bossBars.remove(uuid);
      if (bossBar != null) {
         bossBar.removeBossBar();
      }
   }

   public void updateBossBars() {
      this.bossBars.values().forEach(BossBar::updateBossBar);
   }

   public void removeAllBossBars() {
      this.bossBars.values().forEach(BossBar::removeBossBar);
      this.bossBars.clear();
   }

   @Generated
   public List<Tickable> getTickableEntities() {
      return this.tickableEntities;
   }

   @Generated
   public Set<Entity> getDirtyEntities() {
      return this.dirtyEntities;
   }

   @Generated
   public AtomicLong getNextEntityId() {
      return this.nextEntityId;
   }
}
