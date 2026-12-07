package org.geysermc.geyser.event.type;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePacksInfoPacket.Entry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.bedrock.SessionLoadResourcePacksEvent;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.ResourcePackManifest;
import org.geysermc.geyser.api.pack.UrlPackCodec;
import org.geysermc.geyser.api.pack.exception.ResourcePackException;
import org.geysermc.geyser.api.pack.option.PriorityOption;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;
import org.geysermc.geyser.pack.GeyserResourcePack;
import org.geysermc.geyser.pack.ResourcePackHolder;
import org.geysermc.geyser.pack.option.OptionHolder;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.GeyserIntegratedPackUtil;

public class SessionLoadResourcePacksEventImpl extends SessionLoadResourcePacksEvent implements GeyserIntegratedPackUtil {
   private final Map<UUID, ResourcePackHolder> packs;
   private final Map<UUID, OptionHolder> sessionPackOptionOverrides;
   private final GeyserSession session;

   public SessionLoadResourcePacksEventImpl(GeyserSession session) {
      super(session);
      this.session = session;
      this.packs = new Object2ObjectLinkedOpenHashMap<>((Map<? extends UUID, ? extends ResourcePackHolder>)Registries.RESOURCE_PACKS.get());
      this.sessionPackOptionOverrides = new Object2ObjectOpenHashMap<>();
   }

   @NonNull
   @Override
   public List<ResourcePack> resourcePacks() {
      return this.packs.values().stream().map(ResourcePackHolder::resourcePack).toList();
   }

   @Override
   public boolean register(@NonNull ResourcePack resourcePack) {
      try {
         this.register(resourcePack, PriorityOption.NORMAL);
         return true;
      } catch (ResourcePackException var3) {
         GeyserImpl.getInstance().getLogger().error("An exception occurred while registering resource pack: " + var3.getMessage(), var3);
         return false;
      }
   }

   @Override
   public void register(@NonNull ResourcePack resourcePack, ResourcePackOption<?>... options) {
      Objects.requireNonNull(resourcePack);
      if (resourcePack instanceof GeyserResourcePack pack) {
         this.preProcessPack(pack);
         UUID uuid = resourcePack.uuid();
         if (this.packs.containsKey(uuid)) {
            throw new ResourcePackException(ResourcePackException.Cause.DUPLICATE);
         } else {
            this.attemptRegisterOptions(pack, options);
            this.packs.put(uuid, ResourcePackHolder.of(pack));
         }
      } else {
         throw new ResourcePackException(ResourcePackException.Cause.UNKNOWN_IMPLEMENTATION);
      }
   }

   @Override
   public void registerOptions(@NonNull UUID uuid, ResourcePackOption<?>... options) {
      Objects.requireNonNull(uuid, "uuid cannot be null");
      Objects.requireNonNull(options, "options cannot be null");
      ResourcePackHolder holder = this.packs.get(uuid);
      if (holder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         this.attemptRegisterOptions(holder.pack(), options);
      }
   }

   @Override
   public Collection<ResourcePackOption<?>> options(@NonNull UUID uuid) {
      Objects.requireNonNull(uuid);
      ResourcePackHolder packHolder = this.packs.get(uuid);
      if (packHolder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         OptionHolder optionHolder = this.sessionPackOptionOverrides.get(uuid);
         return optionHolder == null ? packHolder.optionHolder().immutableValues() : optionHolder.immutableValues(packHolder.optionHolder());
      }
   }

   @Override
   public ResourcePackOption<?> option(UUID uuid, ResourcePackOption.Type type) {
      Objects.requireNonNull(uuid);
      Objects.requireNonNull(type);
      ResourcePackHolder packHolder = this.packs.get(uuid);
      if (packHolder == null) {
         throw new ResourcePackException(ResourcePackException.Cause.PACK_NOT_FOUND);
      } else {
         OptionHolder additionalOptions = this.sessionPackOptionOverrides.get(uuid);
         OptionHolder defaultHolder = packHolder.optionHolder();
         Objects.requireNonNull(defaultHolder);
         return OptionHolder.optionByType(type, additionalOptions, defaultHolder);
      }
   }

   @Override
   public boolean unregister(@NonNull UUID uuid) {
      this.sessionPackOptionOverrides.remove(uuid);
      return this.packs.remove(uuid) != null;
   }

   @Override
   public void allowVibrantVisuals(boolean enabled) {
      this.session.setAllowVibrantVisuals(enabled);
   }

   private void attemptRegisterOptions(@NonNull GeyserResourcePack pack, ResourcePackOption<?>... options) {
      if (options != null) {
         OptionHolder holder = this.sessionPackOptionOverrides.computeIfAbsent(pack.uuid(), $ -> new OptionHolder());
         holder.validateAndAdd(pack, options);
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

   public List<org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket.Entry> orderedPacks() {
      return this.packs
         .values()
         .stream()
         .map(holder -> new SimpleEntry<>(holder.pack(), this.priority(holder.pack())))
         .sorted(java.util.Map.Entry.comparingByValue(Comparator.reverseOrder()))
         .map(
            entry -> {
               ResourcePackManifest.Header header = entry.getKey().manifest().header();
               return new org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket.Entry(
                  header.uuid().toString(), header.version().toString(), this.subpackName(entry.getKey())
               );
            }
         )
         .toList();
   }

   public List<Entry> infoPacketEntries() {
      List<Entry> entries = new ArrayList<>();
      boolean anyCdn = this.packs.values().stream().anyMatch(holderx -> holderx.codec() instanceof UrlPackCodec);
      boolean warned = false;

      for (ResourcePackHolder holder : this.packs.values()) {
         if (!warned && anyCdn && !(holder.codec() instanceof UrlPackCodec)) {
            GeyserImpl.getInstance()
               .getLogger()
               .warning("Mixing pack codecs will result in all UrlPackCodec delivered packs to fall back to non-cdn delivery!");
            warned = true;
         }

         GeyserResourcePack pack = holder.pack();
         ResourcePackManifest.Header header = pack.manifest().header();
         entries.add(
            new Entry(
               header.uuid(),
               header.version().toString(),
               pack.codec().size(),
               pack.contentKey(),
               this.subpackName(pack),
               header.uuid().toString(),
               false,
               false,
               false,
               this.cdnUrl(pack)
            )
         );
      }

      return entries;
   }

   public <T> T value(UUID uuid, ResourcePackOption.Type type, T defaultValue) {
      OptionHolder holder = this.sessionPackOptionOverrides.get(uuid);
      OptionHolder defaultHolder = this.packs.get(uuid).optionHolder();
      Objects.requireNonNull(defaultHolder);
      return OptionHolder.valueOrFallback(type, holder, defaultHolder, defaultValue);
   }

   private double priority(GeyserResourcePack pack) {
      return (double)this.value(pack.uuid(), ResourcePackOption.Type.PRIORITY, PriorityOption.NORMAL.value()).intValue();
   }

   private String subpackName(GeyserResourcePack pack) {
      return this.value(pack.uuid(), ResourcePackOption.Type.SUBPACK, "");
   }

   private String cdnUrl(GeyserResourcePack pack) {
      return pack.codec() instanceof UrlPackCodec urlPackCodec ? urlPackCodec.url() : "";
   }

   @Generated
   public Map<UUID, ResourcePackHolder> getPacks() {
      return this.packs;
   }
}
