package org.geysermc.geyser.inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData.Builder;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.item.DyeColor;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponentGetter;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.BundleCache;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.util.ColorUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.CompositeSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.DyedSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.EmptySlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.OnlyWithComponentSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.TagSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithAnyPotionSlotDisplay;

public class GeyserItemStack {
   public static final GeyserItemStack EMPTY = new GeyserItemStack(null, Items.AIR_ID, 0, null);
   private final ResolvableComponentGetter resolvableComponentGetter;
   private final int javaId;
   private int amount;
   private DataComponents components;
   private int netId;
   private BundleCache.BundleData bundleData;
   private Item item;

   private GeyserItemStack(@Nullable GeyserSession session, int javaId, int amount, DataComponents components) {
      this((ResolvableComponentGetter)(session == null ? ResolvableComponentGetter.EMPTY : session.getComponentCache()), javaId, amount, components, 1, null);
   }

   private GeyserItemStack(
      @NonNull ResolvableComponentGetter componentGetter, int javaId, int amount, DataComponents components, int netId, BundleCache.BundleData bundleData
   ) {
      this.resolvableComponentGetter = componentGetter;
      this.javaId = javaId;
      this.amount = amount;
      this.components = components;
      this.netId = netId;
      this.bundleData = bundleData;
   }

   @NonNull
   public static GeyserItemStack of(@NonNull GeyserSession session, int javaId, int amount) {
      return of(session, javaId, amount, null);
   }

   @NonNull
   public static GeyserItemStack of(@NonNull GeyserSession session, int javaId, int amount, @Nullable DataComponents components) {
      return new GeyserItemStack(session, javaId, amount, components);
   }

   @NonNull
   public static GeyserItemStack from(@NonNull GeyserSession session, @Nullable ItemStack itemStack) {
      return itemStack == null ? EMPTY : new GeyserItemStack(session, itemStack.getId(), itemStack.getAmount(), itemStack.getDataComponentsPatch());
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @NonNull
   public static GeyserItemStack from(@NonNull GeyserSession session, @NonNull SlotDisplay slotDisplay) {
      Objects.requireNonNull(slotDisplay);
      Throwable var45;
      switch (slotDisplay) {
         case EmptySlotDisplay ignored:
            return EMPTY;
         case ItemSlotDisplay var5:
            ItemSlotDisplay var61 = var5;

            try {
               var62 = var61.item();
            } catch (Throwable var30) {
               var45 = var30;
               boolean var70 = false;
               break;
            }

            int var31 = var62;
            return of(session, var31, 1);
         case ItemStackSlotDisplay var7:
            ItemStackSlotDisplay var59 = var7;

            try {
               var60 = var59.itemStack();
            } catch (Throwable var29) {
               var45 = var29;
               boolean var69 = false;
               break;
            }

            ItemStack var32 = var60;
            return from(session, var32);
         case CompositeSlotDisplay var9:
            CompositeSlotDisplay var57 = var9;

            try {
               var58 = var57.contents();
            } catch (Throwable var28) {
               var45 = var28;
               boolean var68 = false;
               break;
            }

            List var33 = var58;
            return var33.isEmpty() ? EMPTY : from(session, (SlotDisplay)var33.getFirst());
         case TagSlotDisplay var11:
            TagSlotDisplay var55 = var11;

            try {
               var56 = var55.tag();
            } catch (Throwable var27) {
               var45 = var27;
               boolean var67 = false;
               break;
            }

            Key var34 = var56;
            IntList itemTagx = session.getTagCache().getRaw(new Tag<>(JavaRegistries.ITEM, var34));
            return itemTagx.isEmpty() ? EMPTY : of(session, itemTagx.getFirst(), 1);
         case DyedSlotDisplay itemTag:
            DyedSlotDisplay var51 = itemTag;

            try {
               var52 = var51.dye();
            } catch (Throwable var26) {
               var45 = var26;
               boolean var65 = false;
               break;
            }

            SlotDisplay var36 = var52;
            DyedSlotDisplay var53 = itemTag;

            try {
               var54 = var53.target();
            } catch (Throwable var25) {
               var45 = var25;
               boolean var66 = false;
               break;
            }

            SlotDisplay var37 = var54;
            DyeColor dyeColorx = DyeColor.getOrDefault(from(session, var36).getComponent(DataComponentTypes.DYE), DyeColor.WHITE);
            GeyserItemStack targetStack = from(session, var37);
            targetStack.getOrCreateComponents()
               .put(DataComponentTypes.DYED_COLOR, ColorUtils.mixDyes(targetStack.getComponent(DataComponentTypes.DYED_COLOR), List.of(dyeColorx)));
            return targetStack;
         case OnlyWithComponentSlotDisplay dyeColor:
            OnlyWithComponentSlotDisplay var47 = dyeColor;

            try {
               var48 = var47.source();
            } catch (Throwable var24) {
               var45 = var24;
               boolean var63 = false;
               break;
            }

            SlotDisplay var40 = var48;
            OnlyWithComponentSlotDisplay var49 = dyeColor;

            try {
               var50 = var49.component();
            } catch (Throwable var23) {
               var45 = var23;
               boolean var64 = false;
               break;
            }

            DataComponentType var41 = var50;
            GeyserItemStack stackx = from(session, var40);
            return stackx.has(var41) ? stackx : EMPTY;
         case WithAnyPotionSlotDisplay stack:
            WithAnyPotionSlotDisplay var44 = stack;

            try {
               var46 = var44.display();
            } catch (Throwable var22) {
               var45 = var22;
               boolean var10001 = false;
               break;
            }

            SlotDisplay stackx = var46;
            GeyserItemStack stackxx = from(session, stackx);
            stackxx.getOrCreateComponents().put(DataComponentTypes.POTION_CONTENTS, Potion.WATER.toComponent());
            return stackxx;
         default:
            GeyserImpl.getInstance().getLogger().warning("Unsure how to convert to ItemStack: " + slotDisplay);
            return EMPTY;
      }

      Throwable var2 = var45;
      throw new MatchException(var2.toString(), var2);
   }

   public int getJavaId() {
      return this.isEmpty() ? 0 : this.javaId;
   }

   public int getAmount() {
      return this.isEmpty() ? 0 : this.amount;
   }

   public boolean is(Item item) {
      return this.javaId == item.javaId();
   }

   public boolean is(GeyserSession session, Tag<Item> tag) {
      return session.getTagCache().is(tag, this.javaId);
   }

   public boolean is(GeyserSession session, HolderSet set) {
      return session.getTagCache().is(set, JavaRegistries.ITEM, this.javaId);
   }

   public boolean isSameItem(GeyserItemStack other) {
      return this.javaId == other.javaId;
   }

   @Nullable
   public DataComponents getAllComponents() {
      return this.isEmpty() ? null : this.asItem().gatherComponents(this.resolvableComponentGetter, this.components);
   }

   @Nullable
   public DataComponents getComponents() {
      return this.isEmpty() ? null : this.components;
   }

   public boolean has(DataComponentType<?> component) {
      return !this.isEmpty() && this.asItem().gatherComponents(this.resolvableComponentGetter, this.components).contains(component);
   }

   public boolean hasNonBaseComponents() {
      return this.components != null;
   }

   @NonNull
   public DataComponents getOrCreateComponents() {
      return this.components == null ? (this.components = new DataComponents(new HashMap<>())) : this.components;
   }

   @Nullable
   public <T> T getComponent(@NonNull DataComponentType<T> type) {
      return this.components != null && this.components.contains(type)
         ? this.components.get(type)
         : this.asItem().getComponent(this.resolvableComponentGetter, type);
   }

   public <T> T getComponentElseGet(@NonNull DataComponentType<T> type, Supplier<T> supplier) {
      T value = this.getComponent(type);
      return value == null ? supplier.get() : value;
   }

   public int getNetId() {
      return this.isEmpty() ? 0 : this.netId;
   }

   public int getBundleId() {
      if (this.isEmpty()) {
         return -1;
      } else {
         return this.bundleData == null ? -1 : this.bundleData.bundleId();
      }
   }

   public void mergeBundleData(GeyserSession session, BundleCache.BundleData oldBundleData) {
      if (oldBundleData != null && this.bundleData != null) {
         this.bundleData.updateNetIds(session, oldBundleData);
      } else if (this.bundleData != null) {
         session.getBundleCache().markNewBundle(this.bundleData);
      }
   }

   public void add(int add) {
      this.amount += add;
   }

   public void sub(int sub) {
      this.amount -= sub;
   }

   public ItemStack getItemStack() {
      return this.getItemStack(this.amount);
   }

   @Nullable
   public ItemStack getItemStack(int newAmount) {
      if (this.isEmpty()) {
         return null;
      } else {
         if (this.bundleData != null && !this.bundleData.freshFromServer()) {
            if (!this.bundleData.contents().isEmpty()) {
               this.getOrCreateComponents().put(DataComponentTypes.BUNDLE_CONTENTS, this.bundleData.toComponent());
            } else if (this.components != null) {
               this.components.getDataComponents().remove(DataComponentTypes.BUNDLE_CONTENTS);
            }
         }

         return this.isEmpty() ? null : new ItemStack(this.javaId, newAmount, this.components);
      }
   }

   public ItemData getItemData(GeyserSession session) {
      if (this.isEmpty()) {
         return ItemData.AIR;
      } else {
         Builder itemData = ItemTranslator.translateToBedrock(session, this.javaId, this.amount, this.components);
         itemData.netId(this.getNetId());
         itemData.usingNetId(true);
         return session.getBundleCache().checkForBundle(this, itemData);
      }
   }

   public ItemMapping getMapping(GeyserSession session) {
      return session.getItemMappings().getMapping(this.javaId);
   }

   public SlotDisplay asIngredient() {
      ItemStack itemStack = this.getItemStack(1);
      if (itemStack == null) {
         return EmptySlotDisplay.INSTANCE;
      } else {
         return (SlotDisplay)(itemStack.getDataComponentsPatch() == null ? new ItemSlotDisplay(itemStack.getId()) : new ItemStackSlotDisplay(itemStack));
      }
   }

   public int getMaxStackSize() {
      return this.getComponentElseGet(DataComponentTypes.MAX_STACK_SIZE, () -> 1);
   }

   public int getMaxDamage() {
      return this.getComponentElseGet(DataComponentTypes.MAX_DAMAGE, () -> 0);
   }

   public int getDamage() {
      int damage = Math.max(this.getComponentElseGet(DataComponentTypes.DAMAGE, () -> 0), 0);
      return Math.min(damage, this.getMaxDamage());
   }

   public boolean nextDamageWillBreak() {
      return this.isDamageable() && this.getDamage() >= this.getMaxDamage() - 1;
   }

   public boolean isDamageable() {
      return this.getComponent(DataComponentTypes.MAX_DAMAGE) != null
         && this.getComponent(DataComponentTypes.UNBREAKABLE) == null
         && this.getComponent(DataComponentTypes.DAMAGE) != null;
   }

   public boolean isDamaged() {
      return this.isDamageable() && this.getDamage() > 0;
   }

   public Item asItem() {
      if (this.isEmpty()) {
         return Items.AIR;
      } else {
         return this.item == null ? (this.item = Registries.JAVA_ITEMS.get().get(this.javaId)) : this.item;
      }
   }

   public boolean isEmpty() {
      return this.amount <= 0 || this.javaId == Items.AIR_ID;
   }

   public GeyserItemStack copy() {
      return this.copy(this.amount);
   }

   public GeyserItemStack copy(int newAmount) {
      return this.isEmpty()
         ? EMPTY
         : new GeyserItemStack(
            this.resolvableComponentGetter,
            this.javaId,
            newAmount,
            this.components == null ? null : this.components.clone(),
            this.netId,
            this.bundleData == null ? null : this.bundleData.copy()
         );
   }

   @Generated
   public ResolvableComponentGetter getResolvableComponentGetter() {
      return this.resolvableComponentGetter;
   }

   @Generated
   public BundleCache.BundleData getBundleData() {
      return this.bundleData;
   }

   @Generated
   public void setAmount(final int amount) {
      this.amount = amount;
   }

   @Generated
   public void setComponents(final DataComponents components) {
      this.components = components;
   }

   @Generated
   public void setNetId(final int netId) {
      this.netId = netId;
   }

   @Generated
   public void setBundleData(final BundleCache.BundleData bundleData) {
      this.bundleData = bundleData;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserItemStack other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getJavaId() != other.getJavaId()) {
         return false;
      } else if (this.getAmount() != other.getAmount()) {
         return false;
      } else if (this.getNetId() != other.getNetId()) {
         return false;
      } else {
         Object this$resolvableComponentGetter = this.getResolvableComponentGetter();
         Object other$resolvableComponentGetter = other.getResolvableComponentGetter();
         if (this$resolvableComponentGetter == null
            ? other$resolvableComponentGetter == null
            : this$resolvableComponentGetter.equals(other$resolvableComponentGetter)) {
            Object this$components = this.getComponents();
            Object other$components = other.getComponents();
            return this$components == null ? other$components == null : this$components.equals(other$components);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserItemStack;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getJavaId();
      result = result * 59 + this.getAmount();
      result = result * 59 + this.getNetId();
      Object $resolvableComponentGetter = this.getResolvableComponentGetter();
      result = result * 59 + ($resolvableComponentGetter == null ? 43 : $resolvableComponentGetter.hashCode());
      Object $components = this.getComponents();
      return result * 59 + ($components == null ? 43 : $components.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserItemStack(resolvableComponentGetter="
         + this.getResolvableComponentGetter()
         + ", javaId="
         + this.getJavaId()
         + ", amount="
         + this.getAmount()
         + ", components="
         + this.getComponents()
         + ", netId="
         + this.getNetId()
         + ", bundleData="
         + this.getBundleData()
         + ", item="
         + this.item
         + ")";
   }
}
