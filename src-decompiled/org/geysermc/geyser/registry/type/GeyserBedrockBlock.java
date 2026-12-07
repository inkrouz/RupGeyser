package org.geysermc.geyser.registry.type;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;

public class GeyserBedrockBlock implements BlockDefinition {
   private final int runtimeId;
   private final NbtMap state;

   public GeyserBedrockBlock(int runtimeId, NbtMap state) {
      this.runtimeId = runtimeId;
      this.state = state;
   }

   @Override
   public int getRuntimeId() {
      return this.runtimeId;
   }

   public NbtMap getState() {
      return this.state;
   }

   @Override
   public String toString() {
      return "GeyserBedrockBlock{" + this.state.getString("name") + "}";
   }
}
