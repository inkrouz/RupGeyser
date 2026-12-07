package org.geysermc.geyser.registry.populator.conversion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v819.Bedrock_v819;
import org.cloudburstmc.protocol.bedrock.codec.v827.Bedrock_v827;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;

public final class BlockDowngrader {
   private static final List<BlockDowngrader.Step> STEPS = List.of(
      new BlockDowngrader.Step(Bedrock_v2168.CODEC.getProtocolVersion(), ICanHasStates::convertBlock),
      new BlockDowngrader.Step(Bedrock_v975.CODEC.getProtocolVersion(), ChaosCubedConverter::convertBlock),
      new BlockDowngrader.Step(Bedrock_v924.CODEC.getProtocolVersion(), GoldenDandelionConverter::convertBlock),
      new BlockDowngrader.Step(Bedrock_v827.CODEC.getProtocolVersion(), Conversion844_827::remapBlock),
      new BlockDowngrader.Step(Bedrock_v819.CODEC.getProtocolVersion(), Conversion827_819::remapBlock),
      new BlockDowngrader.Step(Bedrock_v786.CODEC.getProtocolVersion(), Conversion800_786::remapBlock)
   );

   private BlockDowngrader() {
   }

   public static UnaryOperator<NbtMap> forProtocol(int protocolVersion) {
      List<UnaryOperator<NbtMap>> applicable = new ArrayList<>();

      for (BlockDowngrader.Step step : STEPS) {
         if (protocolVersion <= step.maxProtocol()) {
            applicable.add(step.converter());
         }
      }

      return tag -> {
         for (UnaryOperator<NbtMap> converter : applicable) {
            tag = converter.apply(tag);
         }

         return tag;
      };
   }

   private static record Step(int maxProtocol, UnaryOperator<NbtMap> converter) {
   }
}
