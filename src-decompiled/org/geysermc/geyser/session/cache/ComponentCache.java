package org.geysermc.geyser.session.cache;

import java.util.List;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponentGetter;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;

public class ComponentCache implements ResolvableComponentGetter {
   private final GeyserSession session;
   private final Reference2ObjectMap<Item, DataComponents> resolvedComponents = new Reference2ObjectOpenHashMap<>();

   public ComponentCache(GeyserSession session) {
      this.session = session;
   }

   @Override
   public DataComponents getResolvedComponents(Item item) {
      return this.resolvedComponents.get(item);
   }

   public void resolveComponents() {
      this.resolvedComponents.clear();

      for (Item item : Registries.JAVA_ITEMS.get()) {
         List<ResolvableComponent<?>> toResolve = item.resolvableComponents();
         if (!toResolve.isEmpty()) {
            DataComponents resolved = new DataComponents(new Object2ObjectOpenHashMap<>());

            for (ResolvableComponent<?> component : toResolve) {
               component.resolve(this.session.getRegistryCache(), resolved);
            }

            this.resolvedComponents.put(item, resolved);
         }
      }
   }
}
