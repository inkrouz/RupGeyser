package org.geysermc.geyser.translator.item;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.registry.type.ItemMapping;

public final class BedrockItemBuilder {
   public static final NbtMap EMPTY_ITEM = createItemNbt("", 0, 0).build();
   @Nullable
   private String customName;
   @Nullable
   private List<String> lore;
   private OptionalInt damage = OptionalInt.empty();
   @Nullable
   private NbtMapBuilder builder;

   @Nullable
   public String getCustomName() {
      return this.customName;
   }

   public BedrockItemBuilder setCustomName(String customName) {
      this.customName = customName;
      return this;
   }

   @NonNull
   public List<String> getOrCreateLore() {
      if (this.lore == null) {
         this.lore = new ArrayList<>();
      }

      return this.lore;
   }

   public OptionalInt getDamage() {
      return this.damage;
   }

   public BedrockItemBuilder setDamage(int damage) {
      this.damage = OptionalInt.of(damage);
      return this;
   }

   public BedrockItemBuilder addEnchantmentGlint() {
      this.putList("ench", NbtType.COMPOUND, List.of());
      return this;
   }

   @NonNull
   public NbtMapBuilder getOrCreateNbt() {
      if (this.builder == null) {
         this.builder = NbtMap.builder();
      }

      return this.builder;
   }

   public NbtMapBuilder putByte(String name, byte value) {
      return this.getOrCreateNbt().putByte(name, value);
   }

   public NbtMapBuilder putByte(String name, int value) {
      return this.getOrCreateNbt().putByte(name, (byte)value);
   }

   public NbtMapBuilder putInt(String name, int value) {
      return this.getOrCreateNbt().putInt(name, value);
   }

   public <T> NbtMapBuilder putList(String name, NbtType<T> type, List<T> value) {
      return this.getOrCreateNbt().putList(name, type, value);
   }

   public NbtMapBuilder putLong(String name, long value) {
      return this.getOrCreateNbt().putLong(name, value);
   }

   public NbtMapBuilder putString(String name, String value) {
      return this.getOrCreateNbt().putString(name, value);
   }

   public NbtMapBuilder putCompound(String name, NbtMap value) {
      return this.getOrCreateNbt().putCompound(name, value);
   }

   @Nullable
   public NbtMap build() {
      boolean validLore = this.lore != null && !this.lore.isEmpty();
      if (this.customName != null || validLore) {
         NbtMapBuilder display = NbtMap.builder();
         if (this.customName != null) {
            display.putString("Name", this.customName);
         }

         if (validLore) {
            display.putList("Lore", NbtType.STRING, this.lore);
         }

         this.getOrCreateNbt().put("display", display.build());
      }

      if (this.damage.isPresent()) {
         this.getOrCreateNbt().putInt("Damage", this.damage.getAsInt());
      }

      return this.builder == null ? null : this.builder.build();
   }

   public static NbtMapBuilder createItemNbt(ItemData data) {
      NbtMapBuilder builder = createItemNbt(data.getDefinition().getIdentifier(), data.getCount(), data.getDamage());
      if (data.getTag() != null) {
         builder.putCompound("tag", data.getTag());
      }

      return builder;
   }

   public static NbtMapBuilder createItemNbt(ItemMapping mapping, int count, int damage) {
      return createItemNbt(mapping.getBedrockIdentifier(), count, damage);
   }

   public static NbtMapBuilder createItemNbt(String bedrockIdentifier, int count, int damage) {
      NbtMapBuilder builder = NbtMap.builder();
      builder.putString("Name", bedrockIdentifier);
      builder.putByte("Count", (byte)count);
      builder.putShort("Damage", (short)damage);
      return builder;
   }
}
