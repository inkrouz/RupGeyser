package org.geysermc.geyser.entity.type.player;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer.Type;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket.Mode;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket.TeleportationCause;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.skin.SkinData;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.skin.SkinManager;
import org.geysermc.geyser.skin.SkinProvider;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.ResolvableProfile;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class AvatarEntity extends LivingEntity {
   public static final float SNEAKING_POSE_HEIGHT = 1.5F;
   protected static final List<AbilityLayer> BASE_ABILITY_LAYER;
   protected String username;
   @Nullable
   Map<TextureType, Texture> textures;
   private String cachedScore = "";
   private boolean scoreVisible = true;
   @Nullable
   protected Vector3i bedPosition;

   public AvatarEntity(EntitySpawnContext context, String username) {
      super(context);
      this.username = username;
      this.nametag = username;
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.MARK_VARIANT, 255);
   }

   @Override
   public void spawnEntity() {
      AddPlayerPacket addPlayerPacket = new AddPlayerPacket();
      addPlayerPacket.setUuid(this.uuid);
      addPlayerPacket.setUsername(this.username);
      addPlayerPacket.setRuntimeEntityId(this.geyserId);
      addPlayerPacket.setUniqueEntityId(this.geyserId);
      addPlayerPacket.setPosition(this.spawnPosition(this.position()));
      addPlayerPacket.setRotation(this.bedrockRotation());
      addPlayerPacket.setMotion(this.motion);
      addPlayerPacket.setHand(ItemTranslator.translateToBedrock(this.session, this.getMainHandItem()));
      addPlayerPacket.getAdventureSettings().setCommandPermission(CommandPermission.ANY);
      addPlayerPacket.getAdventureSettings().setPlayerPermission(PlayerPermission.MEMBER);
      addPlayerPacket.setDeviceId("");
      addPlayerPacket.setPlatformChatId("");
      addPlayerPacket.setGameType(GameType.SURVIVAL);
      addPlayerPacket.setAbilityLayers(BASE_ABILITY_LAYER);
      addPlayerPacket.getMetadata().putFlags(this.flags);
      this.metadata.apply(addPlayerPacket.getMetadata());
      this.setFlagsDirty(false);
      this.valid = true;
      this.session.sendUpstreamPacket(addPlayerPacket);
   }

   @Override
   public boolean shouldLerp() {
      return false;
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.setPosition(position);
      this.setYaw(yaw);
      this.setPitch(pitch);
      this.setHeadYaw(headYaw);
      this.setOnGround(isOnGround);
      MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
      movePlayerPacket.setRuntimeEntityId(this.geyserId);
      movePlayerPacket.setPosition(this.bedrockPosition());
      movePlayerPacket.setRotation(this.bedrockRotation());
      movePlayerPacket.setOnGround(isOnGround);
      movePlayerPacket.setMode(!(this instanceof SessionPlayerEntity) && !teleported ? Mode.NORMAL : Mode.TELEPORT);
      if (movePlayerPacket.getMode() == Mode.TELEPORT) {
         movePlayerPacket.setTeleportationCause(TeleportationCause.BEHAVIOR);
      }

      this.session.sendUpstreamPacket(movePlayerPacket);
      if (teleported && !(this instanceof SessionPlayerEntity)) {
         this.updateHeadLookRotation(headYaw);
      }
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      this.setYaw(yaw);
      this.setPitch(pitch);
      this.setHeadYaw(headYaw);
      this.position = this.position.add(relX, relY, relZ);
      this.setOnGround(isOnGround);
      MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
      movePlayerPacket.setRuntimeEntityId(this.geyserId);
      movePlayerPacket.setPosition(this.bedrockPosition());
      movePlayerPacket.setRotation(this.bedrockRotation());
      movePlayerPacket.setOnGround(isOnGround);
      movePlayerPacket.setMode(this instanceof SessionPlayerEntity ? Mode.TELEPORT : Mode.NORMAL);
      if (movePlayerPacket.getMode() == Mode.TELEPORT) {
         movePlayerPacket.setTeleportationCause(TeleportationCause.BEHAVIOR);
      }

      this.session.sendUpstreamPacket(movePlayerPacket);
   }

   @Nullable
   @Override
   public Vector3i setBedPosition(EntityMetadata<Optional<Vector3i>, ?> entityMetadata) {
      this.bedPosition = super.setBedPosition(entityMetadata);
      if (this.bedPosition != null) {
         this.metadata.put(EntityDataTypes.PLAYER_FLAGS, (byte)2);
         return this.bedPosition;
      } else {
         this.metadata.put(EntityDataTypes.PLAYER_FLAGS, (byte)0);
         return null;
      }
   }

   public void setSkin(ResolvableProfile profile) {
      SkinManager.resolveProfile(profile).thenAccept(resolved -> this.setSkin(resolved, null));
   }

   public void setSkin(GameProfile profile, @Nullable Runnable after) {
      Map<TextureType, Texture> textures;
      try {
         textures = profile.getTextures(false);
      } catch (IllegalStateException var5) {
         GeyserImpl.getInstance().getLogger().debug("Error loading textures for profile (%s)! Got: %s", profile, var5);
         textures = null;
      }

      this.setSkin(textures, after);
   }

   public void setSkin(@Nullable Map<TextureType, Texture> textures, @Nullable Runnable after) {
      if (!Objects.equals(textures, this.textures)) {
         this.textures = textures;
         SkinManager.requestAndHandleSkinAndCape(this, this.session, after == null ? null : skin -> after.run());
      }
   }

   public void setSkinVisibility(ByteEntityMetadata entityMetadata) {
      this.metadata.put(EntityDataTypes.MARK_VARIANT, ~entityMetadata.getPrimitiveValue() & 0xFF);
   }

   @Override
   public String getDisplayName(boolean includeStandardName) {
      return this instanceof PlayerEntity ? this.username : super.getDisplayName(includeStandardName);
   }

   @Override
   public void setCustomName(EntityMetadata<Optional<Component>, ?> entityMetadata) {
      if (!(this instanceof PlayerEntity)) {
         super.setCustomName(entityMetadata);
      }
   }

   @Override
   public void setCustomNameVisible(BooleanEntityMetadata entityMetadata) {
      if (!(this instanceof PlayerEntity)) {
         super.setCustomNameVisible(entityMetadata);
      }
   }

   public void setBelowNameText(String text) {
      if (text == null) {
         text = "";
      }

      boolean changed = !Objects.equals(this.cachedScore, text);
      this.cachedScore = text;
      if (this.scoreVisible && changed) {
         this.metadata.put(EntityDataTypes.SCORE, text);
      }
   }

   public abstract boolean isListed();

   @Override
   protected void scoreVisibility(boolean show) {
      boolean visibilityChanged = this.scoreVisible != show;
      this.scoreVisible = show;
      if (visibilityChanged) {
         if (!this.cachedScore.isEmpty()) {
            this.metadata.put(EntityDataTypes.SCORE, show ? this.cachedScore : "");
         }
      }
   }

   @Override
   public void setPose(Pose pose) {
      super.setPose(pose);
      this.setFlag(EntityFlag.SWIMMING, false);
      this.setFlag(EntityFlag.CRAWLING, false);
      if (pose == Pose.SWIMMING) {
         if (this.session.getGeyser().getWorldManager().blockAt(this.session, this.position.toInt()).is(Blocks.WATER)) {
            this.setFlag(EntityFlag.SWIMMING, true);
         } else {
            this.setFlag(EntityFlag.CRAWLING, true);
            if (!(this instanceof SessionPlayerEntity)) {
               this.updateRotation(this.yaw, 0.0F, this.onGround);
            }
         }
      }
   }

   @Override
   public void setPitch(float pitch) {
      super.setPitch(this.getFlag(EntityFlag.CRAWLING) ? 0.0F : pitch);
   }

   @Override
   public void setDimensionsFromPose(Pose pose) {
      float height;
      float width;
      switch (pose) {
         case SNEAKING:
            height = 1.5F;
            width = this.javaDefinition.width();
            break;
         case FALL_FLYING:
         case SPIN_ATTACK:
         case SWIMMING:
            height = 0.6F;
            width = this.javaDefinition.width();
            break;
         case DYING:
            height = 0.2F;
            width = 0.2F;
            break;
         default:
            super.setDimensionsFromPose(pose);
            return;
      }

      this.setBoundingBoxWidth(width);
      this.setBoundingBoxHeight(height);
   }

   @Override
   public float getOffset() {
      return this.bedPosition != null && this.getFlag(EntityFlag.SLEEPING) ? 0.2F : super.getOffset();
   }

   @Nullable
   public String getSkinId() {
      if (this.textures != null) {
         Texture texture = this.textures.get(TextureType.SKIN);
         if (texture != null) {
            return texture.getHash();
         }
      }

      SkinData fallback = SkinProvider.determineFallbackSkinData(this.uuid);
      return fallback.skin().textureUrl();
   }

   @Internal
   public void clearCachedScoreUnsafe() {
      this.cachedScore = null;
   }

   @Generated
   public String getUsername() {
      return this.username;
   }

   @Generated
   @Nullable
   public Map<TextureType, Texture> getTextures() {
      return this.textures;
   }

   @Generated
   public void setTextures(@Nullable final Map<TextureType, Texture> textures) {
      this.textures = textures;
   }

   @Generated
   @Nullable
   public Vector3i getBedPosition() {
      return this.bedPosition;
   }

   static {
      AbilityLayer abilityLayer = new AbilityLayer();
      abilityLayer.setLayerType(Type.BASE);
      Ability[] abilities = Ability.values();
      Collections.addAll(abilityLayer.getAbilitiesSet(), abilities);
      Collections.addAll(abilityLayer.getAbilityValues(), abilities);
      BASE_ABILITY_LAYER = Collections.singletonList(abilityLayer);
   }
}
