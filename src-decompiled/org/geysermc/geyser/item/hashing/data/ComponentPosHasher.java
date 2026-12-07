package org.geysermc.geyser.item.hashing.data;

import java.util.Objects;
import org.geysermc.geyser.item.hashing.MinecraftHasher;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.BlockNBTComponent;

public interface ComponentPosHasher {
   MinecraftHasher<BlockNBTComponent.LocalPos> LOCAL_POS_HASHER = MinecraftHasher.STRING.cast(BlockNBTComponent.Pos::asString);
   MinecraftHasher<BlockNBTComponent.WorldPos> WORLD_POS_HASHER = MinecraftHasher.STRING.cast(BlockNBTComponent.Pos::asString);
   MinecraftHasher<BlockNBTComponent.Pos> POS_HASHER = MinecraftHasher.dispatch(pos -> {
      Objects.requireNonNull(pos);

      return switch (pos) {
         case BlockNBTComponent.LocalPos ignored -> LOCAL_POS_HASHER.cast();
         case BlockNBTComponent.WorldPos ignoredx -> WORLD_POS_HASHER.cast();
         default -> throw new IllegalArgumentException("Unimplemented hasher for pos " + pos);
      };
   });
}
