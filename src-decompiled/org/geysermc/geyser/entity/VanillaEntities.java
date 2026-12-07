package org.geysermc.geyser.entity;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.factory.EntityFactory;
import org.geysermc.geyser.entity.type.AbstractArrowEntity;
import org.geysermc.geyser.entity.type.AbstractWindChargeEntity;
import org.geysermc.geyser.entity.type.AreaEffectCloudEntity;
import org.geysermc.geyser.entity.type.ArrowEntity;
import org.geysermc.geyser.entity.type.BoatEntity;
import org.geysermc.geyser.entity.type.ChestBoatEntity;
import org.geysermc.geyser.entity.type.CommandBlockMinecartEntity;
import org.geysermc.geyser.entity.type.DisplayBaseEntity;
import org.geysermc.geyser.entity.type.EnderCrystalEntity;
import org.geysermc.geyser.entity.type.EnderEyeEntity;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.EvokerFangsEntity;
import org.geysermc.geyser.entity.type.ExpOrbEntity;
import org.geysermc.geyser.entity.type.FallingBlockEntity;
import org.geysermc.geyser.entity.type.FireballEntity;
import org.geysermc.geyser.entity.type.FireworkEntity;
import org.geysermc.geyser.entity.type.FishingHookEntity;
import org.geysermc.geyser.entity.type.FurnaceMinecartEntity;
import org.geysermc.geyser.entity.type.HangingEntity;
import org.geysermc.geyser.entity.type.InteractionEntity;
import org.geysermc.geyser.entity.type.ItemEntity;
import org.geysermc.geyser.entity.type.ItemFrameEntity;
import org.geysermc.geyser.entity.type.LeashKnotEntity;
import org.geysermc.geyser.entity.type.LightningEntity;
import org.geysermc.geyser.entity.type.LivingEntity;
import org.geysermc.geyser.entity.type.MinecartEntity;
import org.geysermc.geyser.entity.type.OminousItemSpawnerEntity;
import org.geysermc.geyser.entity.type.PaintingEntity;
import org.geysermc.geyser.entity.type.ProjectileEntity;
import org.geysermc.geyser.entity.type.SpawnerMinecartEntity;
import org.geysermc.geyser.entity.type.TNTEntity;
import org.geysermc.geyser.entity.type.TextDisplayEntity;
import org.geysermc.geyser.entity.type.ThrowableEggEntity;
import org.geysermc.geyser.entity.type.ThrowableItemEntity;
import org.geysermc.geyser.entity.type.ThrownPotionEntity;
import org.geysermc.geyser.entity.type.TridentEntity;
import org.geysermc.geyser.entity.type.WitherSkullEntity;
import org.geysermc.geyser.entity.type.living.AbstractFishEntity;
import org.geysermc.geyser.entity.type.living.AgeableEntity;
import org.geysermc.geyser.entity.type.living.AllayEntity;
import org.geysermc.geyser.entity.type.living.ArmorStandEntity;
import org.geysermc.geyser.entity.type.living.BatEntity;
import org.geysermc.geyser.entity.type.living.CopperGolemEntity;
import org.geysermc.geyser.entity.type.living.DolphinEntity;
import org.geysermc.geyser.entity.type.living.GlowSquidEntity;
import org.geysermc.geyser.entity.type.living.IronGolemEntity;
import org.geysermc.geyser.entity.type.living.MobEntity;
import org.geysermc.geyser.entity.type.living.SnowGolemEntity;
import org.geysermc.geyser.entity.type.living.SquidEntity;
import org.geysermc.geyser.entity.type.living.TadpoleEntity;
import org.geysermc.geyser.entity.type.living.animal.ArmadilloEntity;
import org.geysermc.geyser.entity.type.living.animal.AxolotlEntity;
import org.geysermc.geyser.entity.type.living.animal.BeeEntity;
import org.geysermc.geyser.entity.type.living.animal.FoxEntity;
import org.geysermc.geyser.entity.type.living.animal.FrogEntity;
import org.geysermc.geyser.entity.type.living.animal.GoatEntity;
import org.geysermc.geyser.entity.type.living.animal.HappyGhastEntity;
import org.geysermc.geyser.entity.type.living.animal.HoglinEntity;
import org.geysermc.geyser.entity.type.living.animal.MooshroomEntity;
import org.geysermc.geyser.entity.type.living.animal.OcelotEntity;
import org.geysermc.geyser.entity.type.living.animal.PandaEntity;
import org.geysermc.geyser.entity.type.living.animal.PolarBearEntity;
import org.geysermc.geyser.entity.type.living.animal.PufferFishEntity;
import org.geysermc.geyser.entity.type.living.animal.RabbitEntity;
import org.geysermc.geyser.entity.type.living.animal.SheepEntity;
import org.geysermc.geyser.entity.type.living.animal.SnifferEntity;
import org.geysermc.geyser.entity.type.living.animal.StriderEntity;
import org.geysermc.geyser.entity.type.living.animal.TemperatureVariantAnimal;
import org.geysermc.geyser.entity.type.living.animal.TropicalFishEntity;
import org.geysermc.geyser.entity.type.living.animal.TurtleEntity;
import org.geysermc.geyser.entity.type.living.animal.VariantHolder;
import org.geysermc.geyser.entity.type.living.animal.farm.ChickenEntity;
import org.geysermc.geyser.entity.type.living.animal.farm.CowEntity;
import org.geysermc.geyser.entity.type.living.animal.farm.PigEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.AbstractHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.CamelEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.CamelHuskEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.ChestedHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.HorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.LlamaEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.SkeletonHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.TraderLlamaEntity;
import org.geysermc.geyser.entity.type.living.animal.horse.ZombieHorseEntity;
import org.geysermc.geyser.entity.type.living.animal.nautilus.AbstractNautilusEntity;
import org.geysermc.geyser.entity.type.living.animal.nautilus.NautilusEntity;
import org.geysermc.geyser.entity.type.living.animal.nautilus.ZombieNautilusEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.CatEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.ParrotEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.TameableEntity;
import org.geysermc.geyser.entity.type.living.animal.tameable.WolfEntity;
import org.geysermc.geyser.entity.type.living.merchant.AbstractMerchantEntity;
import org.geysermc.geyser.entity.type.living.merchant.VillagerEntity;
import org.geysermc.geyser.entity.type.living.monster.AbstractSkeletonEntity;
import org.geysermc.geyser.entity.type.living.monster.BasePiglinEntity;
import org.geysermc.geyser.entity.type.living.monster.BlazeEntity;
import org.geysermc.geyser.entity.type.living.monster.BoggedEntity;
import org.geysermc.geyser.entity.type.living.monster.BreezeEntity;
import org.geysermc.geyser.entity.type.living.monster.CreakingEntity;
import org.geysermc.geyser.entity.type.living.monster.CreeperEntity;
import org.geysermc.geyser.entity.type.living.monster.ElderGuardianEntity;
import org.geysermc.geyser.entity.type.living.monster.EnderDragonEntity;
import org.geysermc.geyser.entity.type.living.monster.EnderDragonPartEntity;
import org.geysermc.geyser.entity.type.living.monster.EndermanEntity;
import org.geysermc.geyser.entity.type.living.monster.GhastEntity;
import org.geysermc.geyser.entity.type.living.monster.GiantEntity;
import org.geysermc.geyser.entity.type.living.monster.GuardianEntity;
import org.geysermc.geyser.entity.type.living.monster.MonsterEntity;
import org.geysermc.geyser.entity.type.living.monster.PhantomEntity;
import org.geysermc.geyser.entity.type.living.monster.PiglinEntity;
import org.geysermc.geyser.entity.type.living.monster.ShulkerEntity;
import org.geysermc.geyser.entity.type.living.monster.SkeletonEntity;
import org.geysermc.geyser.entity.type.living.monster.SpiderEntity;
import org.geysermc.geyser.entity.type.living.monster.VexEntity;
import org.geysermc.geyser.entity.type.living.monster.WardenEntity;
import org.geysermc.geyser.entity.type.living.monster.WitherEntity;
import org.geysermc.geyser.entity.type.living.monster.ZoglinEntity;
import org.geysermc.geyser.entity.type.living.monster.ZombieEntity;
import org.geysermc.geyser.entity.type.living.monster.ZombieVillagerEntity;
import org.geysermc.geyser.entity.type.living.monster.ZombifiedPiglinEntity;
import org.geysermc.geyser.entity.type.living.monster.cubemob.AbstractCubeEntity;
import org.geysermc.geyser.entity.type.living.monster.cubemob.MagmaCubeEntity;
import org.geysermc.geyser.entity.type.living.monster.cubemob.SlimeEntity;
import org.geysermc.geyser.entity.type.living.monster.cubemob.SulfurCubeEntity;
import org.geysermc.geyser.entity.type.living.monster.raid.PillagerEntity;
import org.geysermc.geyser.entity.type.living.monster.raid.RaidParticipantEntity;
import org.geysermc.geyser.entity.type.living.monster.raid.RavagerEntity;
import org.geysermc.geyser.entity.type.living.monster.raid.SpellcasterIllagerEntity;
import org.geysermc.geyser.entity.type.living.monster.raid.VindicatorEntity;
import org.geysermc.geyser.entity.type.player.AvatarEntity;
import org.geysermc.geyser.entity.type.player.MannequinEntity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataTypes;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.FloatEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public final class VanillaEntities {
   public static final VanillaEntityType<BoatEntity> ACACIA_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> ACACIA_CHEST_BOAT;
   public static final VanillaEntityType<AllayEntity> ALLAY;
   public static final VanillaEntityType<AreaEffectCloudEntity> AREA_EFFECT_CLOUD;
   public static final VanillaEntityType<ArmadilloEntity> ARMADILLO;
   public static final VanillaEntityType<ArmorStandEntity> ARMOR_STAND;
   public static final VanillaEntityType<ArrowEntity> ARROW;
   public static final VanillaEntityType<AxolotlEntity> AXOLOTL;
   public static final VanillaEntityType<BoatEntity> BAMBOO_RAFT;
   public static final VanillaEntityType<ChestBoatEntity> BAMBOO_CHEST_RAFT;
   public static final VanillaEntityType<BatEntity> BAT;
   public static final VanillaEntityType<BeeEntity> BEE;
   public static final VanillaEntityType<BoatEntity> BIRCH_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> BIRCH_CHEST_BOAT;
   public static final VanillaEntityType<BlazeEntity> BLAZE;
   public static final VanillaEntityType<BoggedEntity> BOGGED;
   public static final VanillaEntityType<BreezeEntity> BREEZE;
   public static final VanillaEntityType<AbstractWindChargeEntity> BREEZE_WIND_CHARGE;
   public static final VanillaEntityType<CamelEntity> CAMEL;
   public static final VanillaEntityType<CamelHuskEntity> CAMEL_HUSK;
   public static final VanillaEntityType<CatEntity> CAT;
   public static final VanillaEntityType<SpiderEntity> CAVE_SPIDER;
   public static final VanillaEntityType<BoatEntity> CHERRY_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> CHERRY_CHEST_BOAT;
   public static final VanillaEntityType<MinecartEntity> CHEST_MINECART;
   public static final VanillaEntityType<ChickenEntity> CHICKEN;
   public static final VanillaEntityType<AbstractFishEntity> COD;
   public static final VanillaEntityType<CopperGolemEntity> COPPER_GOLEM;
   public static final VanillaEntityType<CommandBlockMinecartEntity> COMMAND_BLOCK_MINECART;
   public static final VanillaEntityType<CowEntity> COW;
   public static final VanillaEntityType<CreakingEntity> CREAKING;
   public static final VanillaEntityType<CreeperEntity> CREEPER;
   public static final VanillaEntityType<BoatEntity> DARK_OAK_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> DARK_OAK_CHEST_BOAT;
   public static final VanillaEntityType<DolphinEntity> DOLPHIN;
   public static final VanillaEntityType<ChestedHorseEntity> DONKEY;
   public static final VanillaEntityType<FireballEntity> DRAGON_FIREBALL;
   public static final VanillaEntityType<ZombieEntity> DROWNED;
   public static final VanillaEntityType<ThrowableEggEntity> EGG;
   public static final VanillaEntityType<ElderGuardianEntity> ELDER_GUARDIAN;
   public static final VanillaEntityType<EndermanEntity> ENDERMAN;
   public static final VanillaEntityType<MonsterEntity> ENDERMITE;
   public static final VanillaEntityType<EnderDragonEntity> ENDER_DRAGON;
   public static final VanillaEntityType<ThrowableItemEntity> ENDER_PEARL;
   public static final VanillaEntityType<EnderCrystalEntity> END_CRYSTAL;
   public static final VanillaEntityType<SpellcasterIllagerEntity> EVOKER;
   public static final VanillaEntityType<EvokerFangsEntity> EVOKER_FANGS;
   public static final VanillaEntityType<ThrowableItemEntity> EXPERIENCE_BOTTLE;
   public static final VanillaEntityType<ExpOrbEntity> EXPERIENCE_ORB;
   public static final VanillaEntityType<EnderEyeEntity> EYE_OF_ENDER;
   public static final VanillaEntityType<FallingBlockEntity> FALLING_BLOCK;
   public static final VanillaEntityType<FireballEntity> FIREBALL;
   public static final VanillaEntityType<FireworkEntity> FIREWORK_ROCKET;
   public static final VanillaEntityType<FishingHookEntity> FISHING_BOBBER;
   public static final VanillaEntityType<FoxEntity> FOX;
   public static final VanillaEntityType<FrogEntity> FROG;
   public static final VanillaEntityType<FurnaceMinecartEntity> FURNACE_MINECART;
   public static final VanillaEntityType<GhastEntity> GHAST;
   public static final VanillaEntityType<GiantEntity> GIANT;
   public static final VanillaEntityType<ItemFrameEntity> GLOW_ITEM_FRAME;
   public static final VanillaEntityType<GlowSquidEntity> GLOW_SQUID;
   public static final VanillaEntityType<GoatEntity> GOAT;
   public static final VanillaEntityType<GuardianEntity> GUARDIAN;
   public static final VanillaEntityType<HappyGhastEntity> HAPPY_GHAST;
   public static final VanillaEntityType<HoglinEntity> HOGLIN;
   public static final VanillaEntityType<MinecartEntity> HOPPER_MINECART;
   public static final VanillaEntityType<HorseEntity> HORSE;
   public static final VanillaEntityType<ZombieEntity> HUSK;
   public static final VanillaEntityType<SpellcasterIllagerEntity> ILLUSIONER;
   public static final VanillaEntityType<InteractionEntity> INTERACTION;
   public static final VanillaEntityType<IronGolemEntity> IRON_GOLEM;
   public static final VanillaEntityType<ItemEntity> ITEM;
   public static final VanillaEntityType<ItemFrameEntity> ITEM_FRAME;
   public static final VanillaEntityType<BoatEntity> JUNGLE_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> JUNGLE_CHEST_BOAT;
   public static final VanillaEntityType<LeashKnotEntity> LEASH_KNOT;
   public static final VanillaEntityType<LightningEntity> LIGHTNING_BOLT;
   public static final VanillaEntityType<LlamaEntity> LLAMA;
   public static final VanillaEntityType<ProjectileEntity> LLAMA_SPIT;
   public static final VanillaEntityType<MagmaCubeEntity> MAGMA_CUBE;
   public static final VanillaEntityType<BoatEntity> MANGROVE_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> MANGROVE_CHEST_BOAT;
   public static final VanillaEntityType<MannequinEntity> MANNEQUIN;
   public static final VanillaEntityType<MinecartEntity> MINECART;
   public static final VanillaEntityType<MooshroomEntity> MOOSHROOM;
   public static final VanillaEntityType<ChestedHorseEntity> MULE;
   public static final VanillaEntityType<NautilusEntity> NAUTILUS;
   public static final VanillaEntityType<BoatEntity> OAK_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> OAK_CHEST_BOAT;
   public static final VanillaEntityType<OcelotEntity> OCELOT;
   public static final VanillaEntityType<OminousItemSpawnerEntity> OMINOUS_ITEM_SPAWNER;
   public static final VanillaEntityType<PaintingEntity> PAINTING;
   public static final VanillaEntityType<BoatEntity> PALE_OAK_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> PALE_OAK_CHEST_BOAT;
   public static final VanillaEntityType<PandaEntity> PANDA;
   public static final VanillaEntityType<AbstractSkeletonEntity> PARCHED;
   public static final VanillaEntityType<ParrotEntity> PARROT;
   public static final VanillaEntityType<PhantomEntity> PHANTOM;
   public static final VanillaEntityType<PigEntity> PIG;
   public static final VanillaEntityType<PiglinEntity> PIGLIN;
   public static final VanillaEntityType<BasePiglinEntity> PIGLIN_BRUTE;
   public static final VanillaEntityType<PillagerEntity> PILLAGER;
   public static final VanillaEntityType<PlayerEntity> PLAYER;
   public static final VanillaEntityType<PolarBearEntity> POLAR_BEAR;
   public static final VanillaEntityType<ThrownPotionEntity> SPLASH_POTION;
   public static final VanillaEntityType<ThrownPotionEntity> LINGERING_POTION;
   public static final VanillaEntityType<PufferFishEntity> PUFFERFISH;
   public static final VanillaEntityType<RabbitEntity> RABBIT;
   public static final VanillaEntityType<RavagerEntity> RAVAGER;
   public static final VanillaEntityType<AbstractFishEntity> SALMON;
   public static final VanillaEntityType<SheepEntity> SHEEP;
   public static final VanillaEntityType<ShulkerEntity> SHULKER;
   public static final VanillaEntityType<SnifferEntity> SNIFFER;
   public static final VanillaEntityType<ProjectileEntity> SHULKER_BULLET;
   public static final VanillaEntityType<MonsterEntity> SILVERFISH;
   public static final VanillaEntityType<SkeletonEntity> SKELETON;
   public static final VanillaEntityType<SkeletonHorseEntity> SKELETON_HORSE;
   public static final VanillaEntityType<SlimeEntity> SLIME;
   public static final VanillaEntityType<FireballEntity> SMALL_FIREBALL;
   public static final VanillaEntityType<ThrowableItemEntity> SNOWBALL;
   public static final VanillaEntityType<SnowGolemEntity> SNOW_GOLEM;
   public static final VanillaEntityType<SpawnerMinecartEntity> SPAWNER_MINECART;
   public static final VanillaEntityType<AbstractArrowEntity> SPECTRAL_ARROW;
   public static final VanillaEntityType<SpiderEntity> SPIDER;
   public static final VanillaEntityType<BoatEntity> SPRUCE_BOAT;
   public static final VanillaEntityType<ChestBoatEntity> SPRUCE_CHEST_BOAT;
   public static final VanillaEntityType<SquidEntity> SQUID;
   public static final VanillaEntityType<AbstractSkeletonEntity> STRAY;
   public static final VanillaEntityType<StriderEntity> STRIDER;
   public static final VanillaEntityType<SulfurCubeEntity> SULFUR_CUBE;
   public static final VanillaEntityType<TadpoleEntity> TADPOLE;
   public static final VanillaEntityType<TextDisplayEntity> TEXT_DISPLAY;
   public static final VanillaEntityType<TNTEntity> TNT;
   public static final VanillaEntityType<MinecartEntity> TNT_MINECART;
   public static final VanillaEntityType<TraderLlamaEntity> TRADER_LLAMA;
   public static final VanillaEntityType<TridentEntity> TRIDENT;
   public static final VanillaEntityType<TropicalFishEntity> TROPICAL_FISH;
   public static final VanillaEntityType<TurtleEntity> TURTLE;
   public static final VanillaEntityType<VexEntity> VEX;
   public static final VanillaEntityType<VillagerEntity> VILLAGER;
   public static final VanillaEntityType<VindicatorEntity> VINDICATOR;
   public static final VanillaEntityType<AbstractMerchantEntity> WANDERING_TRADER;
   public static final VanillaEntityType<WardenEntity> WARDEN;
   public static final VanillaEntityType<AbstractWindChargeEntity> WIND_CHARGE;
   public static final VanillaEntityType<RaidParticipantEntity> WITCH;
   public static final VanillaEntityType<WitherEntity> WITHER;
   public static final VanillaEntityType<AbstractSkeletonEntity> WITHER_SKELETON;
   public static final VanillaEntityType<WitherSkullEntity> WITHER_SKULL;
   public static final VanillaEntityType<WolfEntity> WOLF;
   public static final VanillaEntityType<ZoglinEntity> ZOGLIN;
   public static final VanillaEntityType<ZombieEntity> ZOMBIE;
   public static final VanillaEntityType<ZombieHorseEntity> ZOMBIE_HORSE;
   public static final VanillaEntityType<ZombieNautilusEntity> ZOMBIE_NAUTILUS;
   public static final VanillaEntityType<ZombieVillagerEntity> ZOMBIE_VILLAGER;
   public static final VanillaEntityType<ZombifiedPiglinEntity> ZOMBIFIED_PIGLIN;
   public static final VanillaEntityType<EnderDragonPartEntity> ENDER_DRAGON_PART = VanillaEntityType.<EnderDragonPartEntity>builder(null)
      .bedrockDefinition(BedrockEntityDefinitions.ARMOR_STAND)
      .build(false);
   public static final float PLAYER_ENTITY_OFFSET;

   private static VanillaEntityType<BoatEntity> buildBoat(EntityTypeBase<BoatEntity> base, EntityType EntityType, BoatEntity.BoatVariant variant) {
      return VanillaEntityType.<BoatEntity>inherited(context -> new BoatEntity(context, variant), base)
         .type(EntityType)
         .bedrockDefinition(BedrockEntityDefinitions.BOAT)
         .build();
   }

   private static VanillaEntityType<ChestBoatEntity> buildChestBoat(EntityTypeBase<ChestBoatEntity> base, EntityType EntityType, BoatEntity.BoatVariant variant) {
      return VanillaEntityType.<ChestBoatEntity>inherited(context -> new ChestBoatEntity(context, variant), base)
         .type(EntityType)
         .bedrockDefinition(BedrockEntityDefinitions.CHEST_BOAT)
         .build();
   }

   public static void init() {
      EntityUtils.callEntityEvents();
   }

   private VanillaEntities() {
   }

   static {
      EntityTypeBase<Entity> entityBase = EntityTypeDefinition.baseBuilder(Entity.class)
         .addTranslator(MetadataTypes.BYTE, Entity::setFlags)
         .addTranslator(MetadataTypes.INT, Entity::setAir)
         .addTranslator(MetadataTypes.OPTIONAL_COMPONENT, Entity::setCustomName)
         .addTranslator(MetadataTypes.BOOLEAN, Entity::setCustomNameVisible)
         .addTranslator(MetadataTypes.BOOLEAN, Entity::setSilent)
         .addTranslator(MetadataTypes.BOOLEAN, Entity::setGravity)
         .addTranslator(MetadataTypes.POSE, (entity, entityMetadata) -> entity.setPose((Pose)entityMetadata.getValue()))
         .addTranslator(MetadataTypes.INT, Entity::setFreezing)
         .build();
      AREA_EFFECT_CLOUD = VanillaEntityType.inherited(AreaEffectCloudEntity::new, entityBase)
         .type(EntityType.AREA_EFFECT_CLOUD)
         .height(0.5F)
         .width(1.0F)
         .addTranslator(MetadataTypes.FLOAT, AreaEffectCloudEntity::setRadius)
         .addTranslator(null)
         .addTranslator(MetadataTypes.PARTICLE, AreaEffectCloudEntity::setParticle)
         .build();
      DRAGON_FIREBALL = VanillaEntityType.inherited(FireballEntity::new, entityBase).type(EntityType.DRAGON_FIREBALL).heightAndWidth(1.0F).build();
      END_CRYSTAL = VanillaEntityType.inherited(EnderCrystalEntity::new, entityBase)
         .type(EntityType.END_CRYSTAL)
         .heightAndWidth(2.0F)
         .bedrockIdentifier("minecraft:ender_crystal")
         .addTranslator(MetadataTypes.OPTIONAL_BLOCK_POS, EnderCrystalEntity::setBlockTarget)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (enderCrystalEntity, entityMetadata) -> enderCrystalEntity.setFlag(
                  EntityFlag.SHOW_BOTTOM, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue()
               )
         )
         .build();
      EXPERIENCE_ORB = VanillaEntityType.inherited(ExpOrbEntity::new, entityBase)
         .type(EntityType.EXPERIENCE_ORB)
         .addTranslator(null)
         .bedrockIdentifier("minecraft:xp_orb")
         .build();
      EVOKER_FANGS = VanillaEntityType.inherited(EvokerFangsEntity::new, entityBase)
         .type(EntityType.EVOKER_FANGS)
         .height(0.8F)
         .width(0.5F)
         .bedrockIdentifier("minecraft:evocation_fang")
         .build();
      EYE_OF_ENDER = VanillaEntityType.inherited(EnderEyeEntity::new, entityBase)
         .type(EntityType.EYE_OF_ENDER)
         .heightAndWidth(0.25F)
         .bedrockIdentifier("minecraft:eye_of_ender_signal")
         .addTranslator(null)
         .build();
      FALLING_BLOCK = VanillaEntityType.inherited(null, entityBase).type(EntityType.FALLING_BLOCK).heightAndWidth(0.98F).addTranslator(null).build();
      FIREWORK_ROCKET = VanillaEntityType.inherited(FireworkEntity::new, entityBase)
         .type(EntityType.FIREWORK_ROCKET)
         .heightAndWidth(0.25F)
         .bedrockIdentifier("minecraft:fireworks_rocket")
         .addTranslator(MetadataTypes.ITEM_STACK, FireworkEntity::setFireworkItem)
         .addTranslator(MetadataTypes.OPTIONAL_UNSIGNED_INT, FireworkEntity::setPlayerGliding)
         .addTranslator(MetadataTypes.BOOLEAN, FireworkEntity::setShotAtAngle)
         .build();
      FISHING_BOBBER = VanillaEntityType.inherited(null, entityBase)
         .type(EntityType.FISHING_BOBBER)
         .bedrockIdentifier("minecraft:fishing_hook")
         .addTranslator(MetadataTypes.INT, FishingHookEntity::setHookedEntity)
         .addTranslator(null)
         .build();
      ITEM = VanillaEntityType.inherited(ItemEntity::new, entityBase)
         .type(EntityType.ITEM)
         .heightAndWidth(0.25F)
         .offset(0.125F)
         .addTranslator(MetadataTypes.ITEM_STACK, ItemEntity::setItem)
         .build();
      LEASH_KNOT = VanillaEntityType.inherited(LeashKnotEntity::new, entityBase).type(EntityType.LEASH_KNOT).height(0.5F).width(0.375F).build();
      LIGHTNING_BOLT = VanillaEntityType.inherited(LightningEntity::new, entityBase).type(EntityType.LIGHTNING_BOLT).build();
      LLAMA_SPIT = VanillaEntityType.inherited(ProjectileEntity::new, entityBase).type(EntityType.LLAMA_SPIT).heightAndWidth(0.25F).build();
      OMINOUS_ITEM_SPAWNER = VanillaEntityType.inherited(OminousItemSpawnerEntity::new, entityBase)
         .type(EntityType.OMINOUS_ITEM_SPAWNER)
         .heightAndWidth(0.25F)
         .addTranslator(MetadataTypes.ITEM_STACK, OminousItemSpawnerEntity::setItem)
         .build();
      SHULKER_BULLET = VanillaEntityType.inherited(ProjectileEntity::new, entityBase).type(EntityType.SHULKER_BULLET).heightAndWidth(0.3125F).build();
      TNT = VanillaEntityType.inherited(TNTEntity::new, entityBase)
         .type(EntityType.TNT)
         .heightAndWidth(0.98F)
         .offset(0.49F)
         .addTranslator(MetadataTypes.INT, TNTEntity::setFuseLength)
         .addTranslator(null)
         .build();
      EntityTypeBase<DisplayBaseEntity> displayBase = EntityTypeBase.baseInherited(DisplayBaseEntity.class, entityBase)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(MetadataTypes.VECTOR3, DisplayBaseEntity::setTranslation)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .build();
      TEXT_DISPLAY = VanillaEntityType.inherited(TextDisplayEntity::new, displayBase)
         .type(EntityType.TEXT_DISPLAY)
         .bedrockDefinition(BedrockEntityDefinitions.ARMOR_STAND)
         .addTranslator(MetadataTypes.COMPONENT, TextDisplayEntity::setText)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(null)
         .build();
      INTERACTION = VanillaEntityType.inherited(InteractionEntity::new, entityBase)
         .type(EntityType.INTERACTION)
         .heightAndWidth(1.0F)
         .bedrockDefinition(BedrockEntityDefinitions.ARMOR_STAND)
         .addTranslator(MetadataTypes.FLOAT, InteractionEntity::setWidth)
         .addTranslator(MetadataTypes.FLOAT, InteractionEntity::setHeight)
         .addTranslator(MetadataTypes.BOOLEAN, InteractionEntity::setResponse)
         .build();
      EntityTypeBase<FireballEntity> fireballBase = EntityTypeBase.baseInherited(FireballEntity.class, entityBase).addTranslator(null).build();
      FIREBALL = VanillaEntityType.inherited(FireballEntity::new, fireballBase).type(EntityType.FIREBALL).heightAndWidth(1.0F).build();
      SMALL_FIREBALL = VanillaEntityType.inherited(FireballEntity::new, fireballBase).type(EntityType.SMALL_FIREBALL).heightAndWidth(0.3125F).build();
      EntityTypeBase<ThrowableItemEntity> throwableItemBase = EntityTypeBase.baseInherited(ThrowableItemEntity.class, entityBase)
         .addTranslator(MetadataTypes.ITEM_STACK, ThrowableItemEntity::setItem)
         .build();
      EGG = VanillaEntityType.inherited(ThrowableEggEntity::new, throwableItemBase)
         .type(EntityType.EGG)
         .heightAndWidth(0.25F)
         .property(TemperatureVariantAnimal.TEMPERATE_VARIANT_PROPERTY)
         .build();
      ENDER_PEARL = VanillaEntityType.inherited(ThrowableItemEntity::new, throwableItemBase).type(EntityType.ENDER_PEARL).heightAndWidth(0.25F).build();
      EXPERIENCE_BOTTLE = VanillaEntityType.inherited(ThrowableItemEntity::new, throwableItemBase)
         .type(EntityType.EXPERIENCE_BOTTLE)
         .heightAndWidth(0.25F)
         .bedrockIdentifier("minecraft:xp_bottle")
         .build();
      SPLASH_POTION = VanillaEntityType.inherited(ThrownPotionEntity::new, throwableItemBase)
         .type(EntityType.SPLASH_POTION)
         .heightAndWidth(0.25F)
         .bedrockDefinition(BedrockEntityDefinitions.SPLASH_POTION)
         .build();
      LINGERING_POTION = VanillaEntityType.inherited(ThrownPotionEntity::new, throwableItemBase)
         .type(EntityType.LINGERING_POTION)
         .heightAndWidth(0.25F)
         .bedrockDefinition(BedrockEntityDefinitions.SPLASH_POTION)
         .build();
      SNOWBALL = VanillaEntityType.inherited(ThrowableItemEntity::new, throwableItemBase).type(EntityType.SNOWBALL).heightAndWidth(0.25F).build();
      EntityFactory<AbstractWindChargeEntity> windChargeSupplier = AbstractWindChargeEntity::new;
      BREEZE_WIND_CHARGE = VanillaEntityType.inherited(windChargeSupplier, entityBase)
         .type(EntityType.BREEZE_WIND_CHARGE)
         .bedrockIdentifier("minecraft:breeze_wind_charge_projectile")
         .heightAndWidth(0.3125F)
         .build();
      WIND_CHARGE = VanillaEntityType.inherited(windChargeSupplier, entityBase)
         .type(EntityType.WIND_CHARGE)
         .bedrockIdentifier("minecraft:wind_charge_projectile")
         .heightAndWidth(0.3125F)
         .build();
      EntityTypeBase<AbstractArrowEntity> abstractArrowBase = EntityTypeBase.baseInherited(AbstractArrowEntity.class, entityBase)
         .addTranslator(MetadataTypes.BYTE, AbstractArrowEntity::setArrowFlags)
         .addTranslator(null)
         .addTranslator(MetadataTypes.BOOLEAN, AbstractArrowEntity::setInGround)
         .build();
      ARROW = VanillaEntityType.inherited(ArrowEntity::new, abstractArrowBase)
         .type(EntityType.ARROW)
         .heightAndWidth(0.25F)
         .bedrockDefinition(BedrockEntityDefinitions.ARROW)
         .addTranslator(MetadataTypes.INT, ArrowEntity::setPotionEffectColor)
         .build();
      SPECTRAL_ARROW = VanillaEntityType.inherited(AbstractArrowEntity::new, abstractArrowBase)
         .type(EntityType.SPECTRAL_ARROW)
         .heightAndWidth(0.25F)
         .bedrockDefinition(BedrockEntityDefinitions.ARROW)
         .build();
      TRIDENT = VanillaEntityType.inherited(TridentEntity::new, abstractArrowBase)
         .type(EntityType.TRIDENT)
         .bedrockIdentifier("minecraft:thrown_trident")
         .addTranslator(null)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (tridentEntity, entityMetadata) -> tridentEntity.setFlag(EntityFlag.ENCHANTED, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .build();
      EntityTypeBase<HangingEntity> hangingEntityBase = EntityTypeBase.baseInherited(HangingEntity.class, entityBase)
         .addTranslator(MetadataTypes.DIRECTION, HangingEntity::setDirectionMetadata)
         .build();
      PAINTING = VanillaEntityType.inherited(PaintingEntity::new, hangingEntityBase)
         .type(EntityType.PAINTING)
         .addTranslator(MetadataTypes.PAINTING_VARIANT, PaintingEntity::setPaintingType)
         .build();
      ITEM_FRAME = VanillaEntityType.inherited(ItemFrameEntity::new, hangingEntityBase)
         .type(EntityType.ITEM_FRAME)
         .addTranslator(MetadataTypes.ITEM_STACK, ItemFrameEntity::setItemInFrame)
         .addTranslator(MetadataTypes.INT, ItemFrameEntity::setItemRotation)
         .build();
      GLOW_ITEM_FRAME = VanillaEntityType.inherited(ITEM_FRAME.factory(), ITEM_FRAME).type(EntityType.GLOW_ITEM_FRAME).build();
      MINECART = VanillaEntityType.inherited(MinecartEntity::new, entityBase)
         .type(EntityType.MINECART)
         .height(0.7F)
         .width(0.98F)
         .offset(0.35F)
         .bedrockDefinition(BedrockEntityDefinitions.MINECART)
         .addTranslator(
            MetadataTypes.INT,
            (minecartEntity, entityMetadata) -> minecartEntity.getMetadata().put(EntityDataTypes.STRUCTURAL_INTEGRITY, (Integer)entityMetadata.getValue())
         )
         .addTranslator(
            MetadataTypes.INT,
            (minecartEntity, entityMetadata) -> minecartEntity.getMetadata().put(EntityDataTypes.HURT_DIRECTION, (Integer)entityMetadata.getValue())
         )
         .addTranslator(
            MetadataTypes.FLOAT,
            (minecartEntity, entityMetadata) -> minecartEntity.getMetadata()
                  .put(EntityDataTypes.HURT_TICKS, Math.min((int)((FloatEntityMetadata)entityMetadata).getPrimitiveValue(), 15))
         )
         .addTranslator(MetadataTypes.OPTIONAL_BLOCK_STATE, MinecartEntity::setCustomBlock)
         .addTranslator(MetadataTypes.INT, MinecartEntity::setCustomBlockOffset)
         .build();
      CHEST_MINECART = VanillaEntityType.inherited(MINECART.factory(), MINECART).type(EntityType.CHEST_MINECART).build();
      COMMAND_BLOCK_MINECART = VanillaEntityType.inherited(CommandBlockMinecartEntity::new, MINECART)
         .type(EntityType.COMMAND_BLOCK_MINECART)
         .addTranslator(
            MetadataTypes.STRING, (entity, entityMetadata) -> entity.getMetadata().put(EntityDataTypes.COMMAND_BLOCK_NAME, (String)entityMetadata.getValue())
         )
         .addTranslator(
            MetadataTypes.COMPONENT,
            (entity, entityMetadata) -> entity.getMetadata()
                  .put(EntityDataTypes.COMMAND_BLOCK_LAST_OUTPUT, MessageTranslator.convertMessage((Component)entityMetadata.getValue()))
         )
         .build();
      FURNACE_MINECART = VanillaEntityType.inherited(FurnaceMinecartEntity::new, MINECART)
         .type(EntityType.FURNACE_MINECART)
         .bedrockDefinition(BedrockEntityDefinitions.MINECART)
         .addTranslator(MetadataTypes.BOOLEAN, FurnaceMinecartEntity::setHasFuel)
         .build();
      HOPPER_MINECART = VanillaEntityType.inherited(MINECART.factory(), MINECART).type(EntityType.HOPPER_MINECART).build();
      SPAWNER_MINECART = VanillaEntityType.inherited(SpawnerMinecartEntity::new, MINECART)
         .type(EntityType.SPAWNER_MINECART)
         .bedrockDefinition(BedrockEntityDefinitions.MINECART)
         .build();
      TNT_MINECART = VanillaEntityType.inherited(MINECART.factory(), MINECART).type(EntityType.TNT_MINECART).build();
      WITHER_SKULL = VanillaEntityType.inherited(WitherSkullEntity::new, entityBase)
         .type(EntityType.WITHER_SKULL)
         .heightAndWidth(0.3125F)
         .addTranslator(MetadataTypes.BOOLEAN, WitherSkullEntity::setDangerous)
         .build();
      Identifier dangerousSkull = Identifier.of("wither_skull_dangerous");
      BedrockEntityDefinition bedrockDefinition = BedrockEntityDefinition.builder().identifier(dangerousSkull).build();
      Registries.BEDROCK_ENTITY_DEFINITIONS.get().put(dangerousSkull, bedrockDefinition);
      displayBase = EntityTypeBase.baseInherited(BoatEntity.class, entityBase)
         .height(0.6F)
         .width(1.6F)
         .offset(0.375F)
         .addTranslator(
            MetadataTypes.INT, (boatEntity, entityMetadata) -> boatEntity.getMetadata().put(EntityDataTypes.HURT_TICKS, (Integer)entityMetadata.getValue())
         )
         .addTranslator(
            MetadataTypes.INT, (boatEntity, entityMetadata) -> boatEntity.getMetadata().put(EntityDataTypes.HURT_DIRECTION, (Integer)entityMetadata.getValue())
         )
         .addTranslator(
            MetadataTypes.FLOAT,
            (boatEntity, entityMetadata) -> boatEntity.getMetadata()
                  .put(EntityDataTypes.STRUCTURAL_INTEGRITY, 40 - (int)((FloatEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .addTranslator(MetadataTypes.BOOLEAN, BoatEntity::setPaddlingLeft)
         .addTranslator(MetadataTypes.BOOLEAN, BoatEntity::setPaddlingRight)
         .addTranslator(
            MetadataTypes.INT,
            (boatEntity, entityMetadata) -> boatEntity.getMetadata().put(EntityDataTypes.BOAT_BUBBLE_TIME, (Integer)entityMetadata.getValue())
         )
         .build();
      ACACIA_BOAT = buildBoat(displayBase, EntityType.ACACIA_BOAT, BoatEntity.BoatVariant.ACACIA);
      BAMBOO_RAFT = buildBoat(displayBase, EntityType.BAMBOO_RAFT, BoatEntity.BoatVariant.BAMBOO);
      BIRCH_BOAT = buildBoat(displayBase, EntityType.BIRCH_BOAT, BoatEntity.BoatVariant.BIRCH);
      CHERRY_BOAT = buildBoat(displayBase, EntityType.CHERRY_BOAT, BoatEntity.BoatVariant.CHERRY);
      DARK_OAK_BOAT = buildBoat(displayBase, EntityType.DARK_OAK_BOAT, BoatEntity.BoatVariant.DARK_OAK);
      JUNGLE_BOAT = buildBoat(displayBase, EntityType.JUNGLE_BOAT, BoatEntity.BoatVariant.JUNGLE);
      MANGROVE_BOAT = buildBoat(displayBase, EntityType.MANGROVE_BOAT, BoatEntity.BoatVariant.MANGROVE);
      OAK_BOAT = buildBoat(displayBase, EntityType.OAK_BOAT, BoatEntity.BoatVariant.OAK);
      SPRUCE_BOAT = buildBoat(displayBase, EntityType.SPRUCE_BOAT, BoatEntity.BoatVariant.SPRUCE);
      PALE_OAK_BOAT = buildBoat(displayBase, EntityType.PALE_OAK_BOAT, BoatEntity.BoatVariant.PALE_OAK);
      fireballBase = EntityTypeBase.baseInherited(ChestBoatEntity.class, displayBase).build();
      ACACIA_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.ACACIA_CHEST_BOAT, BoatEntity.BoatVariant.ACACIA);
      BAMBOO_CHEST_RAFT = buildChestBoat(fireballBase, EntityType.BAMBOO_CHEST_RAFT, BoatEntity.BoatVariant.BAMBOO);
      BIRCH_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.BIRCH_CHEST_BOAT, BoatEntity.BoatVariant.BIRCH);
      CHERRY_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.CHERRY_CHEST_BOAT, BoatEntity.BoatVariant.CHERRY);
      DARK_OAK_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.DARK_OAK_CHEST_BOAT, BoatEntity.BoatVariant.DARK_OAK);
      JUNGLE_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.JUNGLE_CHEST_BOAT, BoatEntity.BoatVariant.JUNGLE);
      MANGROVE_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.MANGROVE_CHEST_BOAT, BoatEntity.BoatVariant.MANGROVE);
      OAK_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.OAK_CHEST_BOAT, BoatEntity.BoatVariant.OAK);
      SPRUCE_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.SPRUCE_CHEST_BOAT, BoatEntity.BoatVariant.SPRUCE);
      PALE_OAK_CHEST_BOAT = buildChestBoat(fireballBase, EntityType.PALE_OAK_CHEST_BOAT, BoatEntity.BoatVariant.PALE_OAK);
      displayBase = EntityTypeBase.baseInherited(LivingEntity.class, entityBase)
         .addTranslator(MetadataTypes.BYTE, LivingEntity::setLivingEntityFlags)
         .addTranslator(MetadataTypes.FLOAT, LivingEntity::setHealth)
         .addTranslator(MetadataTypes.PARTICLES, LivingEntity::setParticles)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (livingEntity, entityMetadata) -> livingEntity.getMetadata()
                  .put(EntityDataTypes.EFFECT_AMBIENCE, (byte)(((BooleanEntityMetadata)entityMetadata).getPrimitiveValue() ? 1 : 0))
         )
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(MetadataTypes.OPTIONAL_BLOCK_POS, LivingEntity::setBedPosition)
         .build();
      ARMOR_STAND = VanillaEntityType.inherited(ArmorStandEntity::new, displayBase)
         .type(EntityType.ARMOR_STAND)
         .bedrockDefinition(BedrockEntityDefinitions.ARMOR_STAND)
         .height(1.975F)
         .width(0.5F)
         .addTranslator(MetadataTypes.BYTE, ArmorStandEntity::setArmorStandFlags)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setHeadRotation)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setBodyRotation)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setLeftArmRotation)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setRightArmRotation)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setLeftLegRotation)
         .addTranslator(MetadataTypes.ROTATIONS, ArmorStandEntity::setRightLegRotation)
         .build();
      fireballBase = EntityTypeBase.baseInherited(AvatarEntity.class, displayBase)
         .height(1.8F)
         .width(0.6F)
         .offset(1.62001F)
         .addTranslator(null)
         .addTranslator(MetadataTypes.BYTE, AvatarEntity::setSkinVisibility)
         .build();
      MANNEQUIN = VanillaEntityType.inherited(MannequinEntity::new, fireballBase)
         .type(EntityType.MANNEQUIN)
         .addTranslator(MetadataTypes.RESOLVABLE_PROFILE, MannequinEntity::setProfile)
         .addTranslator(null)
         .addTranslator(MetadataTypes.OPTIONAL_COMPONENT, MannequinEntity::setDescription)
         .build();
      PLAYER = VanillaEntityType.inherited(null, fireballBase)
         .type(EntityType.PLAYER)
         .addTranslator(MetadataTypes.FLOAT, PlayerEntity::setAbsorptionHearts)
         .addTranslator(null)
         .addTranslator(MetadataTypes.OPTIONAL_UNSIGNED_INT, PlayerEntity::setLeftParrot)
         .addTranslator(MetadataTypes.OPTIONAL_UNSIGNED_INT, PlayerEntity::setRightParrot)
         .build();
      throwableItemBase = EntityTypeBase.baseInherited(MobEntity.class, displayBase).addTranslator(MetadataTypes.BYTE, MobEntity::setMobFlags).build();
      ALLAY = VanillaEntityType.inherited(AllayEntity::new, throwableItemBase)
         .type(EntityType.ALLAY)
         .height(0.6F)
         .width(0.35F)
         .addTranslator(MetadataTypes.BOOLEAN, AllayEntity::setDancing)
         .addTranslator(MetadataTypes.BOOLEAN, AllayEntity::setCanDuplicate)
         .build();
      BAT = VanillaEntityType.inherited(BatEntity::new, throwableItemBase)
         .type(EntityType.BAT)
         .height(0.9F)
         .width(0.5F)
         .addTranslator(MetadataTypes.BYTE, BatEntity::setBatFlags)
         .build();
      BOGGED = VanillaEntityType.inherited(BoggedEntity::new, throwableItemBase)
         .type(EntityType.BOGGED)
         .height(1.99F)
         .width(0.6F)
         .addTranslator(MetadataTypes.BOOLEAN, BoggedEntity::setSheared)
         .build();
      BLAZE = VanillaEntityType.inherited(BlazeEntity::new, throwableItemBase)
         .type(EntityType.BLAZE)
         .height(1.8F)
         .width(0.6F)
         .addTranslator(MetadataTypes.BYTE, BlazeEntity::setBlazeFlags)
         .build();
      BREEZE = VanillaEntityType.inherited(BreezeEntity::new, throwableItemBase).type(EntityType.BREEZE).height(1.77F).width(0.6F).build();
      COPPER_GOLEM = VanillaEntityType.inherited(CopperGolemEntity::new, throwableItemBase)
         .type(EntityType.COPPER_GOLEM)
         .height(0.49F)
         .width(0.98F)
         .addTranslator(MetadataTypes.WEATHERING_COPPER_STATE, CopperGolemEntity::setWeatheringState)
         .addTranslator(MetadataTypes.COPPER_GOLEM_STATE, CopperGolemEntity::setGolemState)
         .property(CopperGolemEntity.CHEST_INTERACTION_PROPERTY)
         .property(CopperGolemEntity.HAS_FLOWER_PROPERTY)
         .property(CopperGolemEntity.OXIDATION_LEVEL_STATE_ENUM_PROPERTY)
         .build();
      CREAKING = VanillaEntityType.inherited(CreakingEntity::new, throwableItemBase)
         .type(EntityType.CREAKING)
         .height(2.7F)
         .width(0.9F)
         .addTranslator(MetadataTypes.BOOLEAN, CreakingEntity::setCanMove)
         .addTranslator(MetadataTypes.BOOLEAN, CreakingEntity::setActive)
         .addTranslator(MetadataTypes.BOOLEAN, CreakingEntity::setIsTearingDown)
         .addTranslator(MetadataTypes.OPTIONAL_BLOCK_POS, CreakingEntity::setHomePos)
         .property(CreakingEntity.STATE_PROPERTY)
         .property(CreakingEntity.SWAYING_TICKS_PROPERTY)
         .build();
      CREEPER = VanillaEntityType.inherited(CreeperEntity::new, throwableItemBase)
         .type(EntityType.CREEPER)
         .height(1.7F)
         .width(0.6F)
         .addTranslator(MetadataTypes.INT, CreeperEntity::setSwelling)
         .addTranslator(
            MetadataTypes.BOOLEAN, (entity, entityMetadata) -> entity.setFlag(EntityFlag.POWERED, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .addTranslator(MetadataTypes.BOOLEAN, CreeperEntity::setIgnited)
         .build();
      ENDERMAN = VanillaEntityType.inherited(EndermanEntity::new, throwableItemBase)
         .type(EntityType.ENDERMAN)
         .height(2.9F)
         .width(0.6F)
         .addTranslator(MetadataTypes.OPTIONAL_BLOCK_STATE, EndermanEntity::setCarriedBlock)
         .addTranslator(MetadataTypes.BOOLEAN, EndermanEntity::setScreaming)
         .addTranslator(MetadataTypes.BOOLEAN, EndermanEntity::setAngry)
         .build();
      ENDERMITE = VanillaEntityType.inherited(MonsterEntity::new, throwableItemBase).type(EntityType.ENDERMITE).height(0.3F).width(0.4F).build();
      ENDER_DRAGON = VanillaEntityType.inherited(EnderDragonEntity::new, throwableItemBase)
         .type(EntityType.ENDER_DRAGON)
         .addTranslator(MetadataTypes.INT, EnderDragonEntity::setPhase)
         .build();
      GHAST = VanillaEntityType.inherited(GhastEntity::new, throwableItemBase)
         .type(EntityType.GHAST)
         .heightAndWidth(4.0F)
         .addTranslator(MetadataTypes.BOOLEAN, GhastEntity::setGhastAttacking)
         .build();
      GIANT = VanillaEntityType.inherited(GiantEntity::new, throwableItemBase)
         .type(EntityType.GIANT)
         .height(1.8F)
         .width(1.6F)
         .bedrockDefinition(BedrockEntityDefinitions.ZOMBIE)
         .build();
      IRON_GOLEM = VanillaEntityType.inherited(IronGolemEntity::new, throwableItemBase)
         .type(EntityType.IRON_GOLEM)
         .height(2.7F)
         .width(1.4F)
         .addTranslator(null)
         .build();
      PHANTOM = VanillaEntityType.inherited(PhantomEntity::new, throwableItemBase)
         .type(EntityType.PHANTOM)
         .height(0.5F)
         .width(0.9F)
         .addTranslator(MetadataTypes.INT, PhantomEntity::setPhantomScale)
         .build();
      SILVERFISH = VanillaEntityType.inherited(MonsterEntity::new, throwableItemBase).type(EntityType.SILVERFISH).height(0.3F).width(0.4F).build();
      SHULKER = VanillaEntityType.inherited(ShulkerEntity::new, throwableItemBase)
         .type(EntityType.SHULKER)
         .heightAndWidth(1.0F)
         .addTranslator(MetadataTypes.DIRECTION, ShulkerEntity::setAttachedFace)
         .addTranslator(MetadataTypes.BYTE, ShulkerEntity::setShulkerHeight)
         .addTranslator(MetadataTypes.BYTE, ShulkerEntity::setShulkerColor)
         .build();
      SKELETON = VanillaEntityType.inherited(SkeletonEntity::new, throwableItemBase)
         .type(EntityType.SKELETON)
         .height(1.8F)
         .width(0.6F)
         .addTranslator(MetadataTypes.BOOLEAN, SkeletonEntity::setConvertingToStray)
         .build();
      SNOW_GOLEM = VanillaEntityType.inherited(SnowGolemEntity::new, throwableItemBase)
         .type(EntityType.SNOW_GOLEM)
         .height(1.9F)
         .width(0.7F)
         .addTranslator(MetadataTypes.BYTE, SnowGolemEntity::setSnowGolemFlags)
         .build();
      SPIDER = VanillaEntityType.inherited(SpiderEntity::new, throwableItemBase)
         .type(EntityType.SPIDER)
         .height(0.9F)
         .width(1.4F)
         .addTranslator(MetadataTypes.BYTE, SpiderEntity::setSpiderFlags)
         .build();
      CAVE_SPIDER = VanillaEntityType.inherited(SpiderEntity::new, SPIDER).type(EntityType.CAVE_SPIDER).height(0.5F).width(0.7F).build();
      STRAY = VanillaEntityType.inherited(AbstractSkeletonEntity::new, throwableItemBase).type(EntityType.STRAY).height(1.8F).width(0.6F).build();
      PARCHED = VanillaEntityType.inherited(AbstractSkeletonEntity::new, throwableItemBase).type(EntityType.PARCHED).height(1.8F).width(0.6F).build();
      VEX = VanillaEntityType.inherited(VexEntity::new, throwableItemBase)
         .type(EntityType.VEX)
         .height(0.8F)
         .width(0.4F)
         .addTranslator(MetadataTypes.BYTE, VexEntity::setVexFlags)
         .build();
      WARDEN = VanillaEntityType.inherited(WardenEntity::new, throwableItemBase)
         .type(EntityType.WARDEN)
         .height(2.9F)
         .width(0.9F)
         .addTranslator(MetadataTypes.INT, WardenEntity::setAngerLevel)
         .build();
      WITHER = VanillaEntityType.inherited(WitherEntity::new, throwableItemBase)
         .type(EntityType.WITHER)
         .height(3.5F)
         .width(0.9F)
         .addTranslator(MetadataTypes.INT, WitherEntity::setTarget1)
         .addTranslator(MetadataTypes.INT, WitherEntity::setTarget2)
         .addTranslator(MetadataTypes.INT, WitherEntity::setTarget3)
         .addTranslator(MetadataTypes.INT, WitherEntity::setInvulnerableTicks)
         .build();
      WITHER_SKELETON = VanillaEntityType.inherited(AbstractSkeletonEntity::new, throwableItemBase)
         .type(EntityType.WITHER_SKELETON)
         .height(2.4F)
         .width(0.7F)
         .build();
      ZOGLIN = VanillaEntityType.inherited(ZoglinEntity::new, throwableItemBase)
         .type(EntityType.ZOGLIN)
         .height(1.4F)
         .width(1.3965F)
         .addTranslator(MetadataTypes.BOOLEAN, ZoglinEntity::setBaby)
         .build();
      ZOMBIE = VanillaEntityType.inherited(ZombieEntity::new, throwableItemBase)
         .type(EntityType.ZOMBIE)
         .height(1.8F)
         .width(0.6F)
         .bedrockDefinition(BedrockEntityDefinitions.ZOMBIE)
         .addTranslator(MetadataTypes.BOOLEAN, ZombieEntity::setZombieBaby)
         .addTranslator(null)
         .addTranslator(MetadataTypes.BOOLEAN, ZombieEntity::setConvertingToDrowned)
         .build();
      ZOMBIE_VILLAGER = VanillaEntityType.inherited(ZombieVillagerEntity::new, ZOMBIE)
         .type(EntityType.ZOMBIE_VILLAGER)
         .height(1.8F)
         .width(0.6F)
         .bedrockIdentifier("minecraft:zombie_villager_v2")
         .addTranslator(MetadataTypes.BOOLEAN, ZombieVillagerEntity::setTransforming)
         .addTranslator(MetadataTypes.VILLAGER_DATA, ZombieVillagerEntity::setZombieVillagerData)
         .addTranslator(null)
         .build();
      ZOMBIFIED_PIGLIN = VanillaEntityType.inherited(ZombifiedPiglinEntity::new, ZOMBIE)
         .type(EntityType.ZOMBIFIED_PIGLIN)
         .height(1.95F)
         .width(0.6F)
         .bedrockIdentifier("minecraft:zombie_pigman")
         .build();
      DROWNED = VanillaEntityType.inherited(ZOMBIE.factory(), ZOMBIE).type(EntityType.DROWNED).height(1.95F).width(0.6F).build();
      HUSK = VanillaEntityType.inherited(ZOMBIE.factory(), ZOMBIE).type(EntityType.HUSK).build();
      GUARDIAN = VanillaEntityType.inherited(GuardianEntity::new, throwableItemBase)
         .type(EntityType.GUARDIAN)
         .heightAndWidth(0.85F)
         .addTranslator(null)
         .addTranslator(MetadataTypes.INT, GuardianEntity::setGuardianTarget)
         .build();
      ELDER_GUARDIAN = VanillaEntityType.inherited(ElderGuardianEntity::new, GUARDIAN).type(EntityType.ELDER_GUARDIAN).heightAndWidth(1.9975F).build();
      EntityTypeBase<AbstractFishEntity> abstractFishEntityBase = EntityTypeBase.baseInherited(AbstractFishEntity.class, throwableItemBase)
         .addTranslator(null)
         .build();
      COD = VanillaEntityType.inherited(AbstractFishEntity::new, abstractFishEntityBase).type(EntityType.COD).height(0.25F).width(0.5F).build();
      PUFFERFISH = VanillaEntityType.inherited(PufferFishEntity::new, abstractFishEntityBase)
         .type(EntityType.PUFFERFISH)
         .heightAndWidth(0.7F)
         .addTranslator(MetadataTypes.INT, PufferFishEntity::setPufferfishSize)
         .build();
      SALMON = VanillaEntityType.inherited(AbstractFishEntity::new, abstractFishEntityBase)
         .type(EntityType.SALMON)
         .height(0.5F)
         .width(0.7F)
         .addTranslator(null)
         .build();
      TADPOLE = VanillaEntityType.inherited(TadpoleEntity::new, abstractFishEntityBase)
         .type(EntityType.TADPOLE)
         .height(0.3F)
         .width(0.4F)
         .addTranslator(null)
         .build();
      TROPICAL_FISH = VanillaEntityType.inherited(TropicalFishEntity::new, abstractFishEntityBase)
         .type(EntityType.TROPICAL_FISH)
         .heightAndWidth(0.6F)
         .bedrockIdentifier("minecraft:tropicalfish")
         .addTranslator(MetadataTypes.INT, TropicalFishEntity::setFishVariant)
         .build();
      abstractArrowBase = EntityTypeBase.baseInherited(BasePiglinEntity.class, throwableItemBase)
         .addTranslator(MetadataTypes.BOOLEAN, BasePiglinEntity::setImmuneToZombification)
         .build();
      PIGLIN = VanillaEntityType.inherited(PiglinEntity::new, abstractArrowBase)
         .type(EntityType.PIGLIN)
         .height(1.95F)
         .width(0.6F)
         .addTranslator(MetadataTypes.BOOLEAN, PiglinEntity::setBaby)
         .addTranslator(MetadataTypes.BOOLEAN, PiglinEntity::setChargingCrossbow)
         .addTranslator(MetadataTypes.BOOLEAN, PiglinEntity::setDancing)
         .build();
      PIGLIN_BRUTE = VanillaEntityType.inherited(BasePiglinEntity::new, abstractArrowBase).type(EntityType.PIGLIN_BRUTE).height(1.95F).width(0.6F).build();
      hangingEntityBase = EntityTypeBase.baseInherited(RaidParticipantEntity.class, throwableItemBase).addTranslator(null).build();
      EntityTypeBase<SpellcasterIllagerEntity> spellcasterEntityBase = EntityTypeBase.baseInherited(SpellcasterIllagerEntity.class, hangingEntityBase)
         .addTranslator(MetadataTypes.BYTE, SpellcasterIllagerEntity::setSpellType)
         .build();
      EVOKER = VanillaEntityType.inherited(SpellcasterIllagerEntity::new, spellcasterEntityBase)
         .type(EntityType.EVOKER)
         .height(1.95F)
         .width(0.6F)
         .bedrockDefinition(BedrockEntityDefinitions.EVOCATION_ILLAGER)
         .build();
      ILLUSIONER = VanillaEntityType.inherited(SpellcasterIllagerEntity::new, spellcasterEntityBase)
         .type(EntityType.ILLUSIONER)
         .height(1.95F)
         .width(0.6F)
         .bedrockDefinition(BedrockEntityDefinitions.EVOCATION_ILLAGER)
         .build();
      PILLAGER = VanillaEntityType.inherited(PillagerEntity::new, hangingEntityBase)
         .type(EntityType.PILLAGER)
         .height(1.8F)
         .width(0.6F)
         .addTranslator(MetadataTypes.BOOLEAN, PillagerEntity::setChargingCrossbow)
         .build();
      RAVAGER = VanillaEntityType.inherited(RavagerEntity::new, hangingEntityBase).type(EntityType.RAVAGER).height(1.9F).width(1.2F).build();
      VINDICATOR = VanillaEntityType.inherited(VindicatorEntity::new, hangingEntityBase).type(EntityType.VINDICATOR).height(1.8F).width(0.6F).build();
      WITCH = VanillaEntityType.inherited(RaidParticipantEntity::new, hangingEntityBase)
         .type(EntityType.WITCH)
         .height(1.8F)
         .width(0.6F)
         .addTranslator(null)
         .build();
      EntityTypeBase<AgeableEntity> ageableEntityBase = EntityTypeBase.baseInherited(AgeableEntity.class, throwableItemBase)
         .addTranslator(MetadataTypes.BOOLEAN, AgeableEntity::setBaby)
         .addTranslator(null)
         .build();
      ARMADILLO = VanillaEntityType.inherited(ArmadilloEntity::new, ageableEntityBase)
         .type(EntityType.ARMADILLO)
         .height(0.65F)
         .width(0.7F)
         .property(ArmadilloEntity.STATE_PROPERTY)
         .addTranslator(MetadataTypes.ARMADILLO_STATE, ArmadilloEntity::setArmadilloState)
         .build();
      AXOLOTL = VanillaEntityType.inherited(AxolotlEntity::new, ageableEntityBase)
         .type(EntityType.AXOLOTL)
         .height(0.42F)
         .width(0.7F)
         .addTranslator(MetadataTypes.INT, AxolotlEntity::setVariant)
         .addTranslator(MetadataTypes.BOOLEAN, AxolotlEntity::setPlayingDead)
         .addTranslator(null)
         .build();
      BEE = VanillaEntityType.inherited(BeeEntity::new, ageableEntityBase)
         .type(EntityType.BEE)
         .heightAndWidth(0.6F)
         .property(BeeEntity.NECTAR_PROPERTY)
         .addTranslator(MetadataTypes.BYTE, BeeEntity::setBeeFlags)
         .addTranslator(MetadataTypes.LONG, BeeEntity::setAngerTime)
         .build();
      CHICKEN = VanillaEntityType.inherited(ChickenEntity::new, ageableEntityBase)
         .type(EntityType.CHICKEN)
         .height(0.7F)
         .width(0.4F)
         .property(TemperatureVariantAnimal.TEMPERATE_VARIANT_PROPERTY)
         .addTranslator(MetadataTypes.CHICKEN_VARIANT, VariantHolder::setVariant)
         .addTranslator(null)
         .build();
      COW = VanillaEntityType.inherited(CowEntity::new, ageableEntityBase)
         .type(EntityType.COW)
         .height(1.4F)
         .width(0.9F)
         .property(TemperatureVariantAnimal.TEMPERATE_VARIANT_PROPERTY)
         .addTranslator(MetadataTypes.COW_VARIANT, VariantHolder::setVariant)
         .addTranslator(null)
         .build();
      FOX = VanillaEntityType.inherited(FoxEntity::new, ageableEntityBase)
         .type(EntityType.FOX)
         .height(0.7F)
         .width(0.6F)
         .addTranslator(MetadataTypes.INT, FoxEntity::setFoxVariant)
         .addTranslator(MetadataTypes.BYTE, FoxEntity::setFoxFlags)
         .addTranslator(null)
         .addTranslator(null)
         .build();
      FROG = VanillaEntityType.inherited(FrogEntity::new, ageableEntityBase)
         .type(EntityType.FROG)
         .heightAndWidth(0.5F)
         .addTranslator(MetadataTypes.FROG_VARIANT, VariantHolder::setVariant)
         .addTranslator(MetadataTypes.OPTIONAL_UNSIGNED_INT, FrogEntity::setTongueTarget)
         .build();
      HAPPY_GHAST = VanillaEntityType.inherited(HappyGhastEntity::new, ageableEntityBase)
         .type(EntityType.HAPPY_GHAST)
         .heightAndWidth(4.0F)
         .property(HappyGhastEntity.CAN_MOVE_PROPERTY)
         .addTranslator(null)
         .addTranslator(MetadataTypes.BOOLEAN, HappyGhastEntity::setStaysStill)
         .build();
      HOGLIN = VanillaEntityType.inherited(HoglinEntity::new, ageableEntityBase)
         .type(EntityType.HOGLIN)
         .height(1.4F)
         .width(1.3965F)
         .addTranslator(MetadataTypes.BOOLEAN, HoglinEntity::setImmuneToZombification)
         .build();
      GOAT = VanillaEntityType.inherited(GoatEntity::new, ageableEntityBase)
         .type(EntityType.GOAT)
         .height(1.3F)
         .width(0.9F)
         .addTranslator(MetadataTypes.BOOLEAN, GoatEntity::setScreamer)
         .addTranslator(MetadataTypes.BOOLEAN, GoatEntity::setHasLeftHorn)
         .addTranslator(MetadataTypes.BOOLEAN, GoatEntity::setHasRightHorn)
         .build();
      MOOSHROOM = VanillaEntityType.inherited(MooshroomEntity::new, ageableEntityBase)
         .type(EntityType.MOOSHROOM)
         .height(1.4F)
         .width(0.9F)
         .addTranslator(MetadataTypes.INT, MooshroomEntity::setMooshroomVariant)
         .build();
      OCELOT = VanillaEntityType.inherited(OcelotEntity::new, ageableEntityBase)
         .type(EntityType.OCELOT)
         .height(0.7F)
         .width(0.6F)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (ocelotEntity, entityMetadata) -> ocelotEntity.setFlag(EntityFlag.TRUSTING, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .build();
      PANDA = VanillaEntityType.inherited(PandaEntity::new, ageableEntityBase)
         .type(EntityType.PANDA)
         .height(1.25F)
         .width(1.125F)
         .addTranslator(null)
         .addTranslator(null)
         .addTranslator(MetadataTypes.INT, PandaEntity::setEatingCounter)
         .addTranslator(MetadataTypes.BYTE, PandaEntity::setMainGene)
         .addTranslator(MetadataTypes.BYTE, PandaEntity::setHiddenGene)
         .addTranslator(MetadataTypes.BYTE, PandaEntity::setPandaFlags)
         .build();
      PIG = VanillaEntityType.inherited(PigEntity::new, ageableEntityBase)
         .type(EntityType.PIG)
         .heightAndWidth(0.9F)
         .property(TemperatureVariantAnimal.TEMPERATE_VARIANT_PROPERTY)
         .addTranslator(MetadataTypes.INT, PigEntity::setBoost)
         .addTranslator(MetadataTypes.PIG_VARIANT, VariantHolder::setVariant)
         .addTranslator(null)
         .build();
      POLAR_BEAR = VanillaEntityType.inherited(PolarBearEntity::new, ageableEntityBase)
         .type(EntityType.POLAR_BEAR)
         .height(1.4F)
         .width(1.3F)
         .addTranslator(
            MetadataTypes.BOOLEAN, (entity, entityMetadata) -> entity.setFlag(EntityFlag.STANDING, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .build();
      RABBIT = VanillaEntityType.inherited(RabbitEntity::new, ageableEntityBase)
         .type(EntityType.RABBIT)
         .height(0.5F)
         .width(0.4F)
         .addTranslator(MetadataTypes.INT, RabbitEntity::setRabbitVariant)
         .build();
      SHEEP = VanillaEntityType.inherited(SheepEntity::new, ageableEntityBase)
         .type(EntityType.SHEEP)
         .height(1.3F)
         .width(0.9F)
         .addTranslator(MetadataTypes.BYTE, SheepEntity::setSheepFlags)
         .build();
      SNIFFER = VanillaEntityType.inherited(SnifferEntity::new, ageableEntityBase)
         .type(EntityType.SNIFFER)
         .height(1.75F)
         .width(1.9F)
         .addTranslator(MetadataTypes.SNIFFER_STATE, SnifferEntity::setSnifferState)
         .addTranslator(null)
         .build();
      STRIDER = VanillaEntityType.inherited(StriderEntity::new, ageableEntityBase)
         .type(EntityType.STRIDER)
         .height(1.7F)
         .width(0.9F)
         .addTranslator(MetadataTypes.INT, StriderEntity::setBoost)
         .addTranslator(MetadataTypes.BOOLEAN, StriderEntity::setCold)
         .build();
      TURTLE = VanillaEntityType.inherited(TurtleEntity::new, ageableEntityBase)
         .type(EntityType.TURTLE)
         .height(0.4F)
         .width(1.2F)
         .addTranslator(MetadataTypes.BOOLEAN, TurtleEntity::setPregnant)
         .addTranslator(MetadataTypes.BOOLEAN, TurtleEntity::setLayingEgg)
         .build();
      abstractArrowBase = VanillaEntityType.baseInherited(AbstractCubeEntity.class, ageableEntityBase)
         .heightAndWidth(0.51F)
         .addTranslator(MetadataTypes.INT, AbstractCubeEntity::setCubeScale)
         .build();
      SLIME = VanillaEntityType.inherited(SlimeEntity::new, abstractArrowBase).type(EntityType.SLIME).build();
      MAGMA_CUBE = VanillaEntityType.inherited(MagmaCubeEntity::new, abstractArrowBase).type(EntityType.MAGMA_CUBE).build();
      SULFUR_CUBE = VanillaEntityType.inherited(SulfurCubeEntity::new, abstractArrowBase)
         .type(EntityType.SULFUR_CUBE)
         .property(SulfurCubeEntity.SULFUR_CUBE_ARCHETYPE_PROPERTY)
         .heightAndWidth(0.98F)
         .addTranslator(MetadataTypes.INT, SulfurCubeEntity::setMaxFuse)
         .addTranslator(null)
         .build();
      VanillaEntityType<AbstractMerchantEntity> abstractVillagerEntityBase = VanillaEntityType.inherited(AbstractMerchantEntity::new, ageableEntityBase)
         .addTranslator(null)
         .build(false);
      VILLAGER = VanillaEntityType.inherited(VillagerEntity::new, abstractVillagerEntityBase)
         .type(EntityType.VILLAGER)
         .height(1.8F)
         .width(0.6F)
         .bedrockIdentifier("minecraft:villager_v2")
         .addTranslator(MetadataTypes.VILLAGER_DATA, VillagerEntity::setVillagerData)
         .addTranslator(null)
         .build();
      WANDERING_TRADER = VanillaEntityType.inherited(abstractVillagerEntityBase.factory(), abstractVillagerEntityBase)
         .type(EntityType.WANDERING_TRADER)
         .height(1.8F)
         .width(0.6F)
         .build();
      DOLPHIN = VanillaEntityType.inherited(DolphinEntity::new, ageableEntityBase)
         .type(EntityType.DOLPHIN)
         .height(0.6F)
         .width(0.9F)
         .addTranslator(null)
         .addTranslator(null)
         .build();
      SQUID = VanillaEntityType.inherited(SquidEntity::new, ageableEntityBase).type(EntityType.SQUID).heightAndWidth(0.8F).build();
      GLOW_SQUID = VanillaEntityType.inherited(GlowSquidEntity::new, SQUID).type(EntityType.GLOW_SQUID).addTranslator(null).build();
      abstractArrowBase = EntityTypeBase.baseInherited(AbstractHorseEntity.class, ageableEntityBase)
         .addTranslator(MetadataTypes.BYTE, AbstractHorseEntity::setHorseFlags)
         .build();
      CAMEL = VanillaEntityType.inherited(CamelEntity::new, abstractArrowBase)
         .type(EntityType.CAMEL)
         .height(2.375F)
         .width(1.7F)
         .addTranslator(MetadataTypes.BOOLEAN, CamelEntity::setDashing)
         .addTranslator(MetadataTypes.LONG, CamelEntity::setLastPoseTick)
         .build();
      CAMEL_HUSK = VanillaEntityType.inherited(CamelHuskEntity::new, CAMEL).type(EntityType.CAMEL_HUSK).build();
      HORSE = VanillaEntityType.inherited(HorseEntity::new, abstractArrowBase)
         .type(EntityType.HORSE)
         .height(1.6F)
         .width(1.3965F)
         .addTranslator(MetadataTypes.INT, HorseEntity::setHorseVariant)
         .build();
      SKELETON_HORSE = VanillaEntityType.inherited(SkeletonHorseEntity::new, abstractArrowBase)
         .type(EntityType.SKELETON_HORSE)
         .height(1.6F)
         .width(1.3965F)
         .build();
      ZOMBIE_HORSE = VanillaEntityType.inherited(ZombieHorseEntity::new, abstractArrowBase).type(EntityType.ZOMBIE_HORSE).height(1.6F).width(1.3965F).build();
      hangingEntityBase = EntityTypeBase.baseInherited(ChestedHorseEntity.class, abstractArrowBase)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (horseEntity, entityMetadata) -> horseEntity.setFlag(EntityFlag.CHESTED, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .build();
      DONKEY = VanillaEntityType.inherited(ChestedHorseEntity::new, hangingEntityBase).type(EntityType.DONKEY).height(1.6F).width(1.3965F).build();
      MULE = VanillaEntityType.inherited(ChestedHorseEntity::new, hangingEntityBase).type(EntityType.MULE).height(1.6F).width(1.3965F).build();
      LLAMA = VanillaEntityType.inherited(LlamaEntity::new, hangingEntityBase)
         .type(EntityType.LLAMA)
         .height(1.87F)
         .width(0.9F)
         .bedrockDefinition(BedrockEntityDefinitions.LLAMA)
         .addTranslator(MetadataTypes.INT, LlamaEntity::setStrength)
         .addTranslator(MetadataTypes.INT, (entity, entityMetadata) -> entity.getMetadata().put(EntityDataTypes.VARIANT, (Integer)entityMetadata.getValue()))
         .build();
      TRADER_LLAMA = VanillaEntityType.inherited(TraderLlamaEntity::new, LLAMA)
         .type(EntityType.TRADER_LLAMA)
         .bedrockDefinition(BedrockEntityDefinitions.LLAMA)
         .build();
      abstractArrowBase = EntityTypeBase.baseInherited(TameableEntity.class, ageableEntityBase)
         .addTranslator(MetadataTypes.BYTE, TameableEntity::setTameableFlags)
         .addTranslator(MetadataTypes.OPTIONAL_LIVING_ENTITY_REFERENCE, TameableEntity::setOwner)
         .build();
      hangingEntityBase = EntityTypeBase.baseInherited(null, abstractArrowBase)
         .width(0.95F)
         .height(0.875F)
         .addTranslator(MetadataTypes.BOOLEAN, AbstractNautilusEntity::setDashing)
         .build();
      NAUTILUS = VanillaEntityType.inherited(NautilusEntity::new, hangingEntityBase).type(EntityType.NAUTILUS).build();
      ZOMBIE_NAUTILUS = VanillaEntityType.inherited(ZombieNautilusEntity::new, hangingEntityBase)
         .type(EntityType.ZOMBIE_NAUTILUS)
         .property(ZombieNautilusEntity.VARIANT_ENUM_PROPERTY)
         .addTranslator(MetadataTypes.ZOMBIE_NAUTILUS_VARIANT, VariantHolder::setVariant)
         .build();
      CAT = VanillaEntityType.inherited(CatEntity::new, abstractArrowBase)
         .type(EntityType.CAT)
         .height(0.35F)
         .width(0.3F)
         .addTranslator(MetadataTypes.CAT_VARIANT, VariantHolder::setVariant)
         .addTranslator(MetadataTypes.BOOLEAN, CatEntity::setResting)
         .addTranslator(null)
         .addTranslator(MetadataTypes.INT, CatEntity::setCollarColor)
         .addTranslator(null)
         .build();
      PARROT = VanillaEntityType.inherited(ParrotEntity::new, abstractArrowBase)
         .type(EntityType.PARROT)
         .height(0.9F)
         .width(0.5F)
         .addTranslator(
            MetadataTypes.INT, (parrotEntity, entityMetadata) -> parrotEntity.getMetadata().put(EntityDataTypes.VARIANT, (Integer)entityMetadata.getValue())
         )
         .build();
      WOLF = VanillaEntityType.inherited(WolfEntity::new, abstractArrowBase)
         .type(EntityType.WOLF)
         .height(0.85F)
         .width(0.6F)
         .property(WolfEntity.SOUND_VARIANT)
         .addTranslator(
            MetadataTypes.BOOLEAN,
            (wolfEntity, entityMetadata) -> wolfEntity.setFlag(EntityFlag.INTERESTED, ((BooleanEntityMetadata)entityMetadata).getPrimitiveValue())
         )
         .addTranslator(MetadataTypes.INT, WolfEntity::setCollarColor)
         .addTranslator(MetadataTypes.LONG, WolfEntity::setWolfAngerTime)
         .addTranslator(MetadataTypes.WOLF_VARIANT, VariantHolder::setVariant)
         .addTranslator(null)
         .build();
      PLAYER_ENTITY_OFFSET = PLAYER.offset();
      Registries.JAVA_ENTITY_IDENTIFIERS.get().put("minecraft:marker", null);
   }
}
