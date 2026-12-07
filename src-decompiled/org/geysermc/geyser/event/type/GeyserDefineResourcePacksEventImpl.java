package org.geysermc.geyser.event.type;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineResourcePacksEvent;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.exception.ResourcePackException;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.geysermc.geyser.pack.GeyserResourcePack;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.util.GeyserIntegratedPackUtil;

public class GeyserDefineResourcePacksEventImpl extends GeyserDefineResourcePacksEvent implements GeyserIntegratedPackUtil {
   private final Map<UUID, ResourcePackHolder> packs;

   public GeyserDefineResourcePacksEventImpl(Map<UUID, ResourcePackHolder> packMap) {
      this.packs = packMap;
      this.registerGeyserPack(this);
   }

   @NonNull
   @Override
   public List<ResourcePack> resourcePacks() {
      return this.packs.values().stream().map(ResourcePackHolder::resourcePack).toList();
   }

   @Override
   public void register(@NonNull ResourcePack resourcePack, ResourcePackOption<?>... options) {
      Objects.requireNonNull(resourcePack, "resource pack must not be null!");
      if (resourcePack instanceof GeyserResourcePack pack) {
         this.preProcessPack(pack);
         UUID uuid = resourcePack.uuid();
         if (this.packs.containsKey(uuid)) {
            throw new ResourcePackException(ResourcePackException.Cause.DUPLICATE);
         } else {
            ResourcePackHolder holder = ResourcePackHolder.of(pack);
            this.attemptRegisterOptions(holder, options);
            this.packs.put(uuid, holder);
         }
      } else {
         throw new ResourcePackException(ResourcePackException.Cause.UNKNOWN_IMPLEMENTATION);
      }
   }

   @Override
   public void registerOptions(@NonNull UUID uuid, ResourcePackOption<?>... options) {
      Objects.requireNonNull(uuid);
      Objects.requireNonNull(options);
      ResourcePackHolder holder = this.packs.get(uuid);
      if (holder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         this.attemptRegisterOptions(holder, options);
      }
   }

   @Override
   public Collection<ResourcePackOption<?>> options(@NonNull UUID uuid) {
      Objects.requireNonNull(uuid);
      ResourcePackHolder packHolder = this.packs.get(uuid);
      if (packHolder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         return packHolder.optionHolder().immutableValues();
      }
   }

   @Nullable
   @Override
   public ResourcePackOption<?> option(@NonNull UUID uuid, @NonNull ResourcePackOption.Type type) {
      Objects.requireNonNull(uuid);
      Objects.requireNonNull(type);
      ResourcePackHolder packHolder = this.packs.get(uuid);
      if (packHolder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         return packHolder.optionHolder().get(type);
      }
   }

   @Override
   public void unregister(@NonNull UUID uuid) {
      this.packs.remove(uuid);
   }

   private void attemptRegisterOptions(@NonNull ResourcePackHolder holder, ResourcePackOption<?>... options) {
      if (options != null) {
         holder.optionHolder().validateAndAdd(holder.pack(), options);
      }
   }

   @Override
   public void unregisterIntegratedPack() {
      this.unregister(INTEGRATED_PACK_UUID);
   }

   @Override
   public boolean integratedPackRegistered() {
      return this.packs.containsKey(INTEGRATED_PACK_UUID);
   }

   @Generated
   public Map<UUID, ResourcePackHolder> getPacks() {
      return this.packs;
   }
}
