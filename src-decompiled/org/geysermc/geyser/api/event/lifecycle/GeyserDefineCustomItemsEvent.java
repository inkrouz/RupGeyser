package org.geysermc.geyser.api.event.lifecycle;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.geysermc.event.Event;
import org.geysermc.geyser.api.item.custom.CustomItemData;
import org.geysermc.geyser.api.item.custom.NonVanillaCustomItemData;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface GeyserDefineCustomItemsEvent extends Event {
   @Deprecated
   Map<String, Collection<CustomItemData>> getExistingCustomItems();

   Map<Identifier, Collection<CustomItemDefinition>> customItemDefinitions();

   @Deprecated
   List<NonVanillaCustomItemData> getExistingNonVanillaCustomItems();

   Map<Identifier, Collection<NonVanillaCustomItemDefinition>> nonVanillaCustomItemDefinitions();

   @Deprecated
   boolean register(String identifier, CustomItemData customItemData);

   void register(Identifier identifier, CustomItemDefinition customItemDefinition);

   @Deprecated
   boolean register(NonVanillaCustomItemData customItemData);

   void register(NonVanillaCustomItemDefinition customItemDefinition);
}
