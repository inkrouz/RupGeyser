package org.geysermc.geyser.item.components.resolvable;

import java.util.List;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaTool;
import org.geysermc.geyser.impl.HoldersImpl;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistryProvider;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ToolData;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ToolData.Rule;

public record ResolvableToolProperties(JavaTool properties) implements ResolvableComponent<ToolData> {
   @Override
   public DataComponentType<ToolData> type() {
      return DataComponentTypes.TOOL;
   }

   public ToolData resolve(JavaRegistryProvider registries) {
      List<Rule> rules = this.properties
         .rules()
         .stream()
         .map(rule -> new Rule(((HoldersImpl)rule.blocks()).toHolderSet(registries, JavaRegistries.BLOCK), rule.speed(), null))
         .toList();
      return new ToolData(rules, this.properties.defaultMiningSpeed(), 0, this.properties.canDestroyBlocksInCreative());
   }
}
