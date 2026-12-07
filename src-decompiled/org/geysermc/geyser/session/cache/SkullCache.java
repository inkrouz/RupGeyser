package org.geysermc.geyser.session.cache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.player.SkullPlayerEntity;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.WallSkullBlock;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.type.CustomSkull;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;

public class SkullCache {
   private final int maxVisibleSkulls;
   private final boolean cullingEnabled;
   private final int skullRenderDistanceSquared;
   private final Map<Vector3i, SkullCache.Skull> skulls = new Object2ObjectOpenHashMap<>();
   private final List<SkullCache.Skull> inRangeSkulls = new ArrayList<>();
   private int totalSkullEntities = 0;
   private final GeyserSession session;
   private Vector3f lastPlayerPosition;

   public SkullCache(GeyserSession session) {
      this.session = session;
      this.maxVisibleSkulls = session.getGeyser().config().gameplay().maxVisibleCustomSkulls();
      this.cullingEnabled = this.maxVisibleSkulls != -1;
      int distance = Math.min(session.getGeyser().config().gameplay().customSkullRenderDistance(), 64);
      this.skullRenderDistanceSquared = distance * distance;
   }

   @Nullable
   public SkullCache.Skull putSkull(Vector3i position, GameProfile resolved, BlockState blockState) {
      Texture texture;
      try {
         texture = resolved.getTexture(TextureType.SKIN, false);
      } catch (IllegalStateException var6) {
         this.session
            .getGeyser()
            .getLogger()
            .debug("Player skull with invalid skin found at " + position + " with texture payload " + resolved.getProperty("textures"));
         return null;
      }

      return texture != null ? this.putSkull(position, resolved.getId(), texture.getURL(), texture.getHash(), blockState) : null;
   }

   public SkullCache.Skull putSkull(Vector3i position, UUID uuid, String skinUrl, String skinHash, BlockState blockState) {
      SkullCache.Skull skull = this.skulls.computeIfAbsent(position, SkullCache.Skull::new);
      skull.uuid = uuid;
      skull.skinUrl = skinUrl;
      skull.skinHash = skinHash;
      skull.blockState = blockState;
      skull.blockDefinition = this.translateCustomSkull(skull.skinHash, blockState);
      if (skull.blockDefinition != null) {
         this.reassignSkullEntity(skull);
         return skull;
      } else {
         if (skull.entity != null) {
            skull.entity.updateSkull(skull);
         } else {
            if (!this.cullingEnabled) {
               this.assignSkullEntity(skull);
               return skull;
            }

            if (this.lastPlayerPosition == null) {
               return skull;
            }

            skull.distanceSquared = position.distanceSquared(
               (double)this.lastPlayerPosition.getX(), (double)this.lastPlayerPosition.getY(), (double)this.lastPlayerPosition.getZ()
            );
            if (skull.distanceSquared < this.skullRenderDistanceSquared) {
               int i = Collections.binarySearch(this.inRangeSkulls, skull, Comparator.comparingInt(SkullCache.Skull::getDistanceSquared));
               if (i < 0) {
                  i = -i - 1;
               }

               this.inRangeSkulls.add(i, skull);
               if (i < this.maxVisibleSkulls) {
                  if (this.inRangeSkulls.size() > this.maxVisibleSkulls) {
                     this.freeSkullEntity(this.inRangeSkulls.get(this.maxVisibleSkulls));
                  }

                  this.assignSkullEntity(skull);
               }
            }
         }

         return skull;
      }
   }

   public void removeSkull(Vector3i position) {
      SkullCache.Skull skull = this.skulls.remove(position);
      if (skull != null) {
         this.reassignSkullEntity(skull);
      }
   }

   public SkullCache.Skull updateSkull(Vector3i position, BlockState blockState) {
      SkullCache.Skull skull = this.skulls.get(position);
      if (skull != null) {
         this.putSkull(position, skull.uuid, skull.skinUrl, skull.skinHash, blockState);
      }

      return skull;
   }

   public void updateVisibleSkulls() {
      if (this.cullingEnabled) {
         if (this.lastPlayerPosition != null && this.session.getPlayerEntity().position().distanceSquared(this.lastPlayerPosition) < 4.0F) {
            return;
         }

         this.lastPlayerPosition = this.session.getPlayerEntity().position();
         this.inRangeSkulls.clear();

         for (SkullCache.Skull skull : this.skulls.values()) {
            if (skull.blockDefinition == null) {
               skull.distanceSquared = skull.position
                  .distanceSquared((double)this.lastPlayerPosition.getX(), (double)this.lastPlayerPosition.getY(), (double)this.lastPlayerPosition.getZ());
               if (skull.distanceSquared > this.skullRenderDistanceSquared) {
                  this.freeSkullEntity(skull);
               } else {
                  this.inRangeSkulls.add(skull);
               }
            }
         }

         this.inRangeSkulls.sort(Comparator.comparingInt(SkullCache.Skull::getDistanceSquared));

         for (int i = this.inRangeSkulls.size() - 1; i >= 0; i--) {
            if (i < this.maxVisibleSkulls) {
               this.assignSkullEntity(this.inRangeSkulls.get(i));
            } else {
               this.freeSkullEntity(this.inRangeSkulls.get(i));
            }
         }
      }
   }

   private void assignSkullEntity(SkullCache.Skull skull) {
      if (skull.entity == null) {
         if (!this.cullingEnabled || this.totalSkullEntities < this.maxVisibleSkulls) {
            skull.entity = new SkullPlayerEntity(EntitySpawnContext.DUMMY_CONTEXT.apply(this.session, UUID.randomUUID(), VanillaEntities.PLAYER));
            skull.entity.spawnEntity();
            skull.entity.updateSkull(skull);
            this.totalSkullEntities++;
         }
      }
   }

   private void freeSkullEntity(SkullCache.Skull skull) {
      if (skull.entity != null) {
         skull.entity.despawnEntity();
         this.totalSkullEntities--;
         skull.entity = null;
      }
   }

   private void reassignSkullEntity(SkullCache.Skull skull) {
      boolean hadEntity = skull.entity != null;
      this.freeSkullEntity(skull);
      if (this.cullingEnabled) {
         this.inRangeSkulls.remove(skull);
         if (hadEntity && this.inRangeSkulls.size() >= this.maxVisibleSkulls) {
            this.assignSkullEntity(this.inRangeSkulls.get(this.maxVisibleSkulls - 1));
         }
      }
   }

   public void clear() {
      for (SkullCache.Skull skull : this.skulls.values()) {
         if (skull.entity != null) {
            skull.entity.despawnEntity();
         }
      }

      this.skulls.clear();
      this.inRangeSkulls.clear();
      this.totalSkullEntities = 0;
      this.lastPlayerPosition = null;
   }

   @Nullable
   private BlockDefinition translateCustomSkull(@Nullable String skinHash, BlockState blockState) {
      if (skinHash == null) {
         return null;
      } else {
         CustomSkull customSkull = BlockRegistries.CUSTOM_SKULLS.get(skinHash);
         if (customSkull != null) {
            CustomBlockState customBlockState;
            if (blockState.block() instanceof WallSkullBlock) {
               customBlockState = customSkull.getWallBlockState(WallSkullBlock.getDegrees(blockState));
            } else {
               customBlockState = customSkull.getFloorBlockState(blockState.getValue(Properties.ROTATION_16));
            }

            return this.session.getBlockMappings().getCustomBlockStateDefinitions().get(customBlockState);
         } else {
            return null;
         }
      }
   }

   @Generated
   public Map<Vector3i, SkullCache.Skull> getSkulls() {
      return this.skulls;
   }

   public static class Skull {
      private UUID uuid;
      private String skinHash;
      private String skinUrl;
      private BlockState blockState;
      private BlockDefinition blockDefinition;
      private SkullPlayerEntity entity;
      private final Vector3i position;
      private int distanceSquared;

      @Generated
      public Skull(final Vector3i position) {
         this.position = position;
      }

      @Generated
      public UUID getUuid() {
         return this.uuid;
      }

      @Generated
      public String getSkinHash() {
         return this.skinHash;
      }

      @Generated
      public String getSkinUrl() {
         return this.skinUrl;
      }

      @Generated
      public BlockState getBlockState() {
         return this.blockState;
      }

      @Generated
      public BlockDefinition getBlockDefinition() {
         return this.blockDefinition;
      }

      @Generated
      public SkullPlayerEntity getEntity() {
         return this.entity;
      }

      @Generated
      public Vector3i getPosition() {
         return this.position;
      }

      @Generated
      public int getDistanceSquared() {
         return this.distanceSquared;
      }

      @Generated
      public void setUuid(final UUID uuid) {
         this.uuid = uuid;
      }

      @Generated
      public void setSkinHash(final String skinHash) {
         this.skinHash = skinHash;
      }

      @Generated
      public void setSkinUrl(final String skinUrl) {
         this.skinUrl = skinUrl;
      }

      @Generated
      public void setBlockState(final BlockState blockState) {
         this.blockState = blockState;
      }

      @Generated
      public void setBlockDefinition(final BlockDefinition blockDefinition) {
         this.blockDefinition = blockDefinition;
      }

      @Generated
      public void setEntity(final SkullPlayerEntity entity) {
         this.entity = entity;
      }

      @Generated
      public void setDistanceSquared(final int distanceSquared) {
         this.distanceSquared = distanceSquared;
      }

      @Generated
      @Override
      public boolean equals(final Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof SkullCache.Skull other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else if (this.getDistanceSquared() != other.getDistanceSquared()) {
            return false;
         } else {
            Object this$uuid = this.getUuid();
            Object other$uuid = other.getUuid();
            if (this$uuid == null ? other$uuid == null : this$uuid.equals(other$uuid)) {
               Object this$skinHash = this.getSkinHash();
               Object other$skinHash = other.getSkinHash();
               if (this$skinHash == null ? other$skinHash == null : this$skinHash.equals(other$skinHash)) {
                  Object this$skinUrl = this.getSkinUrl();
                  Object other$skinUrl = other.getSkinUrl();
                  if (this$skinUrl == null ? other$skinUrl == null : this$skinUrl.equals(other$skinUrl)) {
                     Object this$blockState = this.getBlockState();
                     Object other$blockState = other.getBlockState();
                     if (this$blockState == null ? other$blockState == null : this$blockState.equals(other$blockState)) {
                        Object this$blockDefinition = this.getBlockDefinition();
                        Object other$blockDefinition = other.getBlockDefinition();
                        if (this$blockDefinition == null ? other$blockDefinition == null : this$blockDefinition.equals(other$blockDefinition)) {
                           Object this$entity = this.getEntity();
                           Object other$entity = other.getEntity();
                           if (this$entity == null ? other$entity == null : this$entity.equals(other$entity)) {
                              Object this$position = this.getPosition();
                              Object other$position = other.getPosition();
                              return this$position == null ? other$position == null : this$position.equals(other$position);
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      }

      @Generated
      protected boolean canEqual(final Object other) {
         return other instanceof SkullCache.Skull;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         result = result * 59 + this.getDistanceSquared();
         Object $uuid = this.getUuid();
         result = result * 59 + ($uuid == null ? 43 : $uuid.hashCode());
         Object $skinHash = this.getSkinHash();
         result = result * 59 + ($skinHash == null ? 43 : $skinHash.hashCode());
         Object $skinUrl = this.getSkinUrl();
         result = result * 59 + ($skinUrl == null ? 43 : $skinUrl.hashCode());
         Object $blockState = this.getBlockState();
         result = result * 59 + ($blockState == null ? 43 : $blockState.hashCode());
         Object $blockDefinition = this.getBlockDefinition();
         result = result * 59 + ($blockDefinition == null ? 43 : $blockDefinition.hashCode());
         Object $entity = this.getEntity();
         result = result * 59 + ($entity == null ? 43 : $entity.hashCode());
         Object $position = this.getPosition();
         return result * 59 + ($position == null ? 43 : $position.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "SkullCache.Skull(uuid="
            + this.getUuid()
            + ", skinHash="
            + this.getSkinHash()
            + ", skinUrl="
            + this.getSkinUrl()
            + ", blockState="
            + this.getBlockState()
            + ", blockDefinition="
            + this.getBlockDefinition()
            + ", entity="
            + this.getEntity()
            + ", position="
            + this.getPosition()
            + ", distanceSquared="
            + this.getDistanceSquared()
            + ")";
      }
   }
}
