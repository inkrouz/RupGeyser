package org.geysermc.geyser.event.type;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineCustomItemsEvent;
import org.geysermc.geyser.api.item.custom.CustomItemData;
import org.geysermc.geyser.api.item.custom.NonVanillaCustomItemData;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinitionRegisterException;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.GeyserCustomItemData;
import org.geysermc.geyser.item.GeyserNonVanillaCustomItemData;

public abstract class GeyserDefineCustomItemsEventImpl implements GeyserDefineCustomItemsEvent {
   @Deprecated
   private final Multimap<String, CustomItemData> deprecatedCustomItems = MultimapBuilder.hashKeys().arrayListValues().build();
   private final Multimap<Identifier, CustomItemDefinition> customItems;
   @Deprecated
   private final List<NonVanillaCustomItemData> deprecatedNonVanillaCustomItems = new ArrayList<>();
   private final Multimap<Identifier, NonVanillaCustomItemDefinition> nonVanillaCustomItems;

   public GeyserDefineCustomItemsEventImpl(
      Multimap<Identifier, CustomItemDefinition> customItems, Multimap<Identifier, NonVanillaCustomItemDefinition> nonVanillaCustomItems
   ) {
      this.customItems = customItems;
      this.nonVanillaCustomItems = nonVanillaCustomItems;
   }

   @Deprecated
   @NonNull
   @Override
   public Map<String, Collection<CustomItemData>> getExistingCustomItems() {
      return Collections.unmodifiableMap(this.deprecatedCustomItems.asMap());
   }

   @NonNull
   @Override
   public Map<Identifier, Collection<CustomItemDefinition>> customItemDefinitions() {
      return Collections.unmodifiableMap(this.customItems.asMap());
   }

   @Deprecated
   @NonNull
   @Override
   public List<NonVanillaCustomItemData> getExistingNonVanillaCustomItems() {
      return Collections.unmodifiableList(this.deprecatedNonVanillaCustomItems);
   }

   @NonNull
   @Override
   public Map<Identifier, Collection<NonVanillaCustomItemDefinition>> nonVanillaCustomItemDefinitions() {
      return Collections.unmodifiableMap(this.nonVanillaCustomItems.asMap());
   }

   @Deprecated
   @Override
   public boolean register(@NonNull String identifier, @NonNull CustomItemData customItemData) {
      try {
         Identifier vanillaItemIdentifier = Identifier.of(identifier);
         this.register(vanillaItemIdentifier, ((GeyserCustomItemData)customItemData).toDefinition(vanillaItemIdentifier).build());
         this.deprecatedCustomItems.put(identifier, customItemData);
         return true;
      } catch (CustomItemDefinitionRegisterException var4) {
         GeyserImpl.getInstance().getLogger().error("Not registering deprecated custom item: " + customItemData, var4);
         return false;
      }
   }

   @Deprecated
   @Override
   public boolean register(@NonNull NonVanillaCustomItemData customItemData) {
      try {
         this.register(((GeyserNonVanillaCustomItemData)customItemData).toDefinition().build());
         this.deprecatedNonVanillaCustomItems.add(customItemData);
         return true;
      } catch (CustomItemDefinitionRegisterException var3) {
         GeyserImpl.getInstance().getLogger().error("Not registering deprecated non-vanilla custom item: " + customItemData, var3);
         return false;
      }
   }
}
