package org.geysermc.geyser.level.chunk;

import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;

public record GeyserChunk(DataPalette[] sections) {
   public static GeyserChunk from(DataPalette[] sections) {
      return new GeyserChunk(sections);
   }
}
