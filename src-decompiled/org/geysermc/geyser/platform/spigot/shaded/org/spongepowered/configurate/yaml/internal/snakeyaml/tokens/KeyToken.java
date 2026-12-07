package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.tokens;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.error.Mark;

public final class KeyToken extends Token {
   public KeyToken(Mark startMark, Mark endMark) {
      super(startMark, endMark);
   }

   @Override
   public Token.ID getTokenId() {
      return Token.ID.Key;
   }
}
