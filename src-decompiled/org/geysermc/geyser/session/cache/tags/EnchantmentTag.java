package org.geysermc.geyser.session.cache.tags;

import org.geysermc.geyser.item.enchantment.Enchantment;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.util.MinecraftKey;

public final class EnchantmentTag {
   public static final Tag<Enchantment> TOOLTIP_ORDER = create("tooltip_order");
   public static final Tag<Enchantment> EXCLUSIVE_SET_ARMOR = create("exclusive_set/armor");
   public static final Tag<Enchantment> EXCLUSIVE_SET_BOOTS = create("exclusive_set/boots");
   public static final Tag<Enchantment> EXCLUSIVE_SET_BOW = create("exclusive_set/bow");
   public static final Tag<Enchantment> EXCLUSIVE_SET_CROSSBOW = create("exclusive_set/crossbow");
   public static final Tag<Enchantment> EXCLUSIVE_SET_DAMAGE = create("exclusive_set/damage");
   public static final Tag<Enchantment> EXCLUSIVE_SET_MINING = create("exclusive_set/mining");
   public static final Tag<Enchantment> EXCLUSIVE_SET_RIPTIDE = create("exclusive_set/riptide");
   public static final Tag<Enchantment> TRADEABLE = create("tradeable");
   public static final Tag<Enchantment> DOUBLE_TRADE_PRICE = create("double_trade_price");
   public static final Tag<Enchantment> IN_ENCHANTING_TABLE = create("in_enchanting_table");
   public static final Tag<Enchantment> ON_MOB_SPAWN_EQUIPMENT = create("on_mob_spawn_equipment");
   public static final Tag<Enchantment> ON_TRADED_EQUIPMENT = create("on_traded_equipment");
   public static final Tag<Enchantment> ON_RANDOM_LOOT = create("on_random_loot");
   public static final Tag<Enchantment> CURSE = create("curse");
   public static final Tag<Enchantment> SMELTS_LOOT = create("smelts_loot");
   public static final Tag<Enchantment> PREVENTS_BEE_SPAWNS_WHEN_MINING = create("prevents_bee_spawns_when_mining");
   public static final Tag<Enchantment> PREVENTS_DECORATED_POT_SHATTERING = create("prevents_decorated_pot_shattering");
   public static final Tag<Enchantment> PREVENTS_ICE_MELTING = create("prevents_ice_melting");
   public static final Tag<Enchantment> PREVENTS_INFESTED_SPAWNS = create("prevents_infested_spawns");
   public static final Tag<Enchantment> TREASURE = create("treasure");
   public static final Tag<Enchantment> NON_TREASURE = create("non_treasure");
   public static final Tag<Enchantment> TRADES_DESERT_COMMON = create("trades/desert_common");
   public static final Tag<Enchantment> TRADES_JUNGLE_COMMON = create("trades/jungle_common");
   public static final Tag<Enchantment> TRADES_PLAINS_COMMON = create("trades/plains_common");
   public static final Tag<Enchantment> TRADES_SAVANNA_COMMON = create("trades/savanna_common");
   public static final Tag<Enchantment> TRADES_SNOW_COMMON = create("trades/snow_common");
   public static final Tag<Enchantment> TRADES_SWAMP_COMMON = create("trades/swamp_common");
   public static final Tag<Enchantment> TRADES_TAIGA_COMMON = create("trades/taiga_common");

   private EnchantmentTag() {
   }

   private static Tag<Enchantment> create(String name) {
      return new Tag<>(JavaRegistries.ENCHANTMENT, MinecraftKey.key(name));
   }
}
