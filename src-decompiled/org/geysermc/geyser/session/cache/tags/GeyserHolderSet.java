package org.geysermc.geyser.session.cache.tags;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntLists;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.TagCache;
import org.geysermc.geyser.session.cache.registry.JavaRegistryKey;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;

public final class GeyserHolderSet<T> {
   private static final int[] EMPTY = new int[0];
   private final JavaRegistryKey<T> registry;
   @Nullable
   private final Tag<T> tag;
   @Nullable
   private final IntList holders;
   @Nullable
   private final List<T> inline;

   private GeyserHolderSet(JavaRegistryKey<T> registry) {
      this(registry, IntLists.emptyList());
   }

   public GeyserHolderSet(JavaRegistryKey<T> registry, @Nullable IntList holders) {
      this(registry, null, holders, null);
   }

   public GeyserHolderSet(JavaRegistryKey<T> registry, @NonNull Tag<T> tagId) {
      this(registry, tagId, null, null);
   }

   public GeyserHolderSet(JavaRegistryKey<T> registry, @NonNull List<T> inline) {
      this(registry, null, null, inline);
   }

   private GeyserHolderSet(JavaRegistryKey<T> registry, @Nullable Tag<T> tag, @Nullable IntList holders, @Nullable List<T> inline) {
      this.registry = registry;
      this.tag = tag;
      this.holders = holders;
      this.inline = inline;
   }

   public static <T> GeyserHolderSet<T> empty(JavaRegistryKey<T> registry) {
      return new GeyserHolderSet<>(registry, IntLists.emptyList());
   }

   public static <T> GeyserHolderSet<T> fromHolderSet(JavaRegistryKey<T> registry, @NonNull HolderSet holderSet) {
      Tag<T> tag = holderSet.getLocation() == null ? null : new Tag<>(registry, holderSet.getLocation());
      return new GeyserHolderSet<>(registry, tag, holderSet.getHolders(), null);
   }

   public boolean contains(@NonNull GeyserSession session, @Nullable T object) {
      return object == null ? false : session.getTagCache().is(this, object);
   }

   public List<T> resolve(GeyserSession session) {
      return this.inline != null ? this.inline : TagCache.mapRawArray(session, this.resolveRaw(session.getTagCache()), this.registry);
   }

   public IntList resolveRaw(TagCache tagCache) {
      if (this.inline != null) {
         throw new IllegalStateException("Tried to resolve network IDs of a GeyserHolderSet(registry=" + this.registry + ") with inline elements!");
      } else {
         return this.holders != null
            ? this.holders
            : tagCache.getRaw(Objects.requireNonNull(this.tag, "HolderSet must have a tag if it doesn't have a list of IDs"));
      }
   }

   public static <T> GeyserHolderSet<T> readHolderSet(GeyserSession session, JavaRegistryKey<T> registry, @Nullable Object holderSet) {
      return readHolderSet(registry, holderSet, key -> registry.networkId(session, key));
   }

   public static <T> GeyserHolderSet<T> readHolderSet(JavaRegistryKey<T> registry, @Nullable Object holderSet, ToIntFunction<Key> idMapper) {
      return readHolderSet(registry, holderSet, idMapper, null);
   }

   public static <T> GeyserHolderSet<T> readHolderSet(
      JavaRegistryKey<T> registry, @Nullable Object holderSet, ToIntFunction<Key> idMapper, @Nullable Function<NbtMap, T> reader
   ) {
      if (holderSet == null) {
         return new GeyserHolderSet<>(registry);
      } else {
         if (holderSet instanceof NbtMap singleInlineElement && reader != null) {
            return new GeyserHolderSet<>(registry, List.of(reader.apply(singleInlineElement)));
         }

         if (holderSet instanceof String elementOrTag) {
            if (elementOrTag.startsWith("#")) {
               return new GeyserHolderSet<>(registry, new Tag<>(registry, MinecraftKey.key(elementOrTag.substring(1))));
            } else {
               return elementOrTag.isEmpty()
                  ? new GeyserHolderSet<>(registry)
                  : new GeyserHolderSet<>(registry, IntList.of(idMapper.applyAsInt(MinecraftKey.key(elementOrTag))));
            }
         } else {
            if (holderSet instanceof List<?> list) {
               if (list.isEmpty()) {
                  return new GeyserHolderSet<>(registry);
               }

               if (!(list.getFirst() instanceof NbtMap)) {
                  return new GeyserHolderSet<>(registry, IntList.of(list.stream().map(o -> (String)o).map(Key::key).mapToInt(idMapper).toArray()));
               }

               if (reader != null) {
                  return new GeyserHolderSet<>(registry, list.stream().map(o -> (NbtMap)o).map(reader).toList());
               }
            }

            String expected = reader == null
               ? "either a tag, a string ID, or a list of string IDs"
               : "either a tag, a string ID, an inline registry element, a list of string IDs, or a list of inline registry elements";
            GeyserImpl.getInstance()
               .getLogger()
               .warning("Failed parsing HolderSet for registry + " + registry + "! Expected " + expected + ", found " + holderSet);
            return new GeyserHolderSet<>(registry);
         }
      }
   }

   @Generated
   public JavaRegistryKey<T> getRegistry() {
      return this.registry;
   }

   @Generated
   @Nullable
   public Tag<T> getTag() {
      return this.tag;
   }

   @Generated
   @Nullable
   public IntList getHolders() {
      return this.holders;
   }

   @Generated
   @Nullable
   public List<T> getInline() {
      return this.inline;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserHolderSet<?> other)) {
         return false;
      } else {
         Object this$registry = this.getRegistry();
         Object other$registry = other.getRegistry();
         if (this$registry == null ? other$registry == null : this$registry.equals(other$registry)) {
            Object this$tag = this.getTag();
            Object other$tag = other.getTag();
            if (this$tag == null ? other$tag == null : this$tag.equals(other$tag)) {
               Object this$holders = this.getHolders();
               Object other$holders = other.getHolders();
               if (this$holders == null ? other$holders == null : this$holders.equals(other$holders)) {
                  Object this$inline = this.getInline();
                  Object other$inline = other.getInline();
                  return this$inline == null ? other$inline == null : this$inline.equals(other$inline);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $registry = this.getRegistry();
      result = result * 59 + ($registry == null ? 43 : $registry.hashCode());
      Object $tag = this.getTag();
      result = result * 59 + ($tag == null ? 43 : $tag.hashCode());
      Object $holders = this.getHolders();
      result = result * 59 + ($holders == null ? 43 : $holders.hashCode());
      Object $inline = this.getInline();
      return result * 59 + ($inline == null ? 43 : $inline.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserHolderSet(registry="
         + this.getRegistry()
         + ", tag="
         + this.getTag()
         + ", holders="
         + this.getHolders()
         + ", inline="
         + this.getInline()
         + ")";
   }
}
