package org.geysermc.geyser.item.hashing.data;

import org.geysermc.geyser.item.hashing.EnumMapDispatchHasher;
import org.geysermc.geyser.item.hashing.MapBuilder;
import org.geysermc.geyser.item.hashing.MinecraftHasher;
import org.geysermc.geyser.item.hashing.RegistryHasher;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect.ApplyEffects;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect.ClearAllEffects;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect.PlaySound;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect.RemoveEffects;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ConsumeEffect.TeleportRandomly;

public enum ConsumeEffectType implements EnumMapDispatchHasher<ConsumeEffectType, ConsumeEffect> {
   APPLY_EFFECTS(
      ApplyEffects.class,
      builder -> builder.acceptList("effects", RegistryHasher.MOB_EFFECT_INSTANCE, ApplyEffects::effects)
            .optional("probability", MinecraftHasher.FLOAT, ApplyEffects::probability, 1.0F)
   ),
   REMOVE_EFFECTS(RemoveEffects.class, builder -> builder.accept("effects", RegistryHasher.EFFECT_ID.holderSet(), RemoveEffects::effects)),
   CLEAR_ALL_EFFECTS(ClearAllEffects.class),
   TELEPORT_RANDOMLY(TeleportRandomly.class, builder -> builder.optional("diameter", MinecraftHasher.FLOAT, TeleportRandomly::diameter, 16.0F)),
   PLAY_SOUND(PlaySound.class, builder -> builder.accept("sound", RegistryHasher.SOUND_EVENT, PlaySound::sound));

   public static final MinecraftHasher<ConsumeEffectType> CONSUME_EFFECT_TYPE_HASHER = RegistryHasher.enumRegistry();
   public static final MinecraftHasher<ConsumeEffect> CONSUME_EFFECT_HASHER = MinecraftHasher.mapBuilder(
      EnumMapDispatchHasher.dispatch(CONSUME_EFFECT_TYPE_HASHER, ConsumeEffectType::values)
   );
   private final Class<? extends ConsumeEffect> clazz;
   private final MapBuilder<? extends ConsumeEffect> builder;

   private <T extends ConsumeEffect> ConsumeEffectType(Class<T> clazz) {
      this.clazz = clazz;
      this.builder = MapBuilder.unit();
   }

   private <T extends ConsumeEffect> ConsumeEffectType(Class<T> clazz, MapBuilder<T> builder) {
      this.clazz = clazz;
      this.builder = builder;
   }

   public ConsumeEffectType distinction() {
      return this;
   }

   @Override
   public Class<? extends ConsumeEffect> valueTypeClass() {
      return this.clazz;
   }

   @Override
   public MapBuilder<? extends ConsumeEffect> mapBuilder() {
      return this.builder;
   }
}
