package org.geysermc.geyser.item.hashing.data;

import java.util.function.Function;
import org.geysermc.geyser.item.hashing.ComponentHasher;
import org.geysermc.geyser.item.hashing.EnumMapDispatchHasher;
import org.geysermc.geyser.item.hashing.MapBuilder;
import org.geysermc.geyser.item.hashing.MinecraftHasher;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.ObjectContents;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.SpriteObjectContents;

public enum ObjectContentsType implements EnumMapDispatchHasher<ObjectContentsType, ObjectContents> {
   ATLAS(
      SpriteObjectContents.class,
      builder -> builder.optional("atlas", MinecraftHasher.KEY, SpriteObjectContents::atlas, SpriteObjectContents.DEFAULT_ATLAS)
            .accept("sprite", MinecraftHasher.KEY, SpriteObjectContents::sprite)
   ),
   PLAYER(
      PlayerHeadObjectContents.class,
      builder -> builder.accept("player", ComponentHasher.RESOLVABLE_PROFILE, Function.identity())
            .optional("hat", MinecraftHasher.BOOL, PlayerHeadObjectContents::hat, true)
   );

   public static final MapBuilder<ObjectContents> OBJECT_CONTENTS_MAP_BUILDER = EnumMapDispatchHasher.dispatchFuzzy(ObjectContentsType::values);
   private final Class<? extends ObjectContents> clazz;
   private final MapBuilder<? extends ObjectContents> builder;

   private <T extends ObjectContents> ObjectContentsType(Class<T> clazz, MapBuilder<T> builder) {
      this.clazz = clazz;
      this.builder = builder;
   }

   public ObjectContentsType distinction() {
      return this;
   }

   @Override
   public Class<? extends ObjectContents> valueTypeClass() {
      return this.clazz;
   }

   @Override
   public MapBuilder<? extends ObjectContents> mapBuilder() {
      return this.builder;
   }
}
