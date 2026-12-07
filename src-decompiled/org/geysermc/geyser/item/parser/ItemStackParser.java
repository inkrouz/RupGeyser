package org.geysermc.geyser.item.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.item.DyeColor;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.hashing.data.FireworkExplosionShape;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.translator.level.block.entity.SkullBlockEntityTranslator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BannerPatternLayer;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.CustomModelData;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.ItemEnchantments;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PotionContents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.BannerPatternLayer.BannerPattern;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Fireworks.FireworkExplosion;

public final class ItemStackParser {
   private static final Map<DataComponentType<?>, ItemStackParser.DataComponentParser<?, ?>> PARSERS = new Reference2ObjectOpenHashMap<>();

   private static <Raw, Parsed> void register(DataComponentType<Parsed> component, Class<Raw> rawClass, ItemStackParser.DataComponentParser<Raw, Parsed> parser) {
      if (PARSERS.containsKey(component)) {
         throw new IllegalStateException("Duplicate data component parser registered for " + component);
      } else {
         PARSERS.put(component, parser);
      }
   }

   private static <Raw, Parsed> void registerSimple(DataComponentType<Parsed> component, Class<Raw> rawClass, Function<Raw, Parsed> parser) {
      register(component, rawClass, (session, raw) -> parser.apply(raw));
   }

   private static <Parsed> void registerSimple(DataComponentType<Parsed> component, Class<Parsed> parsedClass) {
      registerSimple(component, parsedClass, Function.identity());
   }

   private static int javaItemIdentifierToNetworkId(String identifier) {
      if (identifier != null && !identifier.isEmpty()) {
         Item item = Registries.JAVA_ITEM_IDENTIFIERS.get(identifier);
         if (item == null) {
            GeyserImpl.getInstance().getLogger().warning("Received unknown item ID " + identifier + " whilst parsing NBT item stack!");
            return Items.AIR_ID;
         } else {
            return item.javaId();
         }
      } else {
         return Items.AIR_ID;
      }
   }

   private static ItemEnchantments parseEnchantments(GeyserSession session, NbtMap map) {
      Int2IntMap enchantments = new Int2IntOpenHashMap(map.size());

      for (Entry<String, Object> entry : map.entrySet()) {
         enchantments.put(JavaRegistries.ENCHANTMENT.networkId(session, MinecraftKey.key(entry.getKey())), ((Integer)entry.getValue()).intValue());
      }

      return new ItemEnchantments(enchantments);
   }

   private static <Raw, Parsed> void parseDataComponent(
      GeyserSession session, DataComponents patch, DataComponentType<?> type, ItemStackParser.DataComponentParser<Raw, Parsed> parser, Object raw
   ) {
      try {
         patch.put(type, parser.parse(session, (Raw)raw));
      } catch (ClassCastException var6) {
         GeyserImpl.getInstance().getLogger().debug("Received incorrect object type for component " + type + "! Exception: %s", var6);
      } catch (Exception var7) {
         GeyserImpl.getInstance().getLogger().debug("Failed to parse component " + type + " from " + raw + "! Exception: %s", var7);
      }
   }

   @Nullable
   public static DataComponents parseDataComponentPatch(GeyserSession session, @Nullable NbtMap map) {
      if (map != null && !map.isEmpty()) {
         DataComponents patch = new DataComponents(new Reference2ObjectOpenHashMap<>());

         try {
            for (Entry<String, Object> patchEntry : map.entrySet()) {
               String rawType = patchEntry.getKey();
               boolean removal = rawType.startsWith("!");
               if (removal) {
                  rawType = rawType.substring(1);
               }

               DataComponentType<?> type = DataComponentTypes.fromKey(MinecraftKey.key(rawType));
               if (type == null) {
                  GeyserImpl.getInstance().getLogger().warning("Received unknown data component " + rawType + " in NBT data component patch: " + map);
               } else if (removal) {
                  patch.put(type, null);
               } else {
                  ItemStackParser.DataComponentParser<?, ?> parser = PARSERS.get(type);
                  if (parser != null) {
                     parseDataComponent(session, patch, type, parser, patchEntry.getValue());
                  } else {
                     GeyserImpl.getInstance()
                        .getLogger()
                        .debug("Ignoring data component " + type + " whilst parsing NBT patch because there is no parser registered for it");
                  }
               }
            }
         } catch (Exception var9) {
            GeyserImpl.getInstance().getLogger().error("Failed to parse data component patch from NBT data!", var9);
         }

         return patch;
      } else {
         return null;
      }
   }

   public static ItemStack parseItemStack(GeyserSession session, @Nullable NbtMap map) {
      if (map == null) {
         return new ItemStack(Items.AIR_ID);
      } else {
         try {
            int id = javaItemIdentifierToNetworkId(map.getString("id"));
            int count = map.getInt("count");
            DataComponents patch = parseDataComponentPatch(session, map.getCompound("components"));
            return new ItemStack(id, count, patch);
         } catch (Exception var5) {
            GeyserImpl.getInstance().getLogger().error("Failed to parse item stack from NBT data!", var5);
            return new ItemStack(Items.AIR_ID);
         }
      }
   }

   public static NbtMapBuilder javaItemStackToBedrock(GeyserSession session, @Nullable NbtMap map) {
      return BedrockItemBuilder.createItemNbt(ItemTranslator.translateToBedrock(session, parseItemStack(session, map)));
   }

   private ItemStackParser() {
   }

   static {
      register(DataComponentTypes.BANNER_PATTERNS, List.class, (session, raw) -> {
         List<BannerPatternLayer> layers = new ArrayList<>();

         for (NbtMap layer : raw) {
            DyeColor colour = DyeColor.getByJavaIdentifier(layer.getString("color"));
            Object pattern = layer.get("pattern");
            Holder<BannerPattern> patternHolder;
            if (pattern instanceof String id) {
               patternHolder = Holder.ofId(JavaRegistries.BANNER_PATTERN.networkId(session, MinecraftKey.key(id)));
            } else {
               NbtMap inline = (NbtMap)pattern;
               Key assetId = MinecraftKey.key(inline.getString("asset_id"));
               String translationKey = inline.getString("translation_key");
               patternHolder = Holder.ofCustom(new BannerPattern(assetId, translationKey));
            }

            layers.add(new BannerPatternLayer(patternHolder, colour.ordinal()));
         }

         return layers;
      });
      registerSimple(DataComponentTypes.BASE_COLOR, String.class, raw -> DyeColor.getByJavaIdentifier(raw).ordinal());
      register(
         DataComponentTypes.CHARGED_PROJECTILES,
         List.class,
         (session, projectiles) -> projectiles.stream().map(object -> parseItemStack(session, (NbtMap)object)).toList()
      );
      registerSimple(DataComponentTypes.CUSTOM_MODEL_DATA, NbtMap.class, raw -> {
         List<Float> floats = raw.getList("floats", NbtType.FLOAT);
         List<Boolean> flags = raw.getList("flags", NbtType.BYTE).stream().map(b -> b != 0).toList();
         List<String> strings = raw.getList("strings", NbtType.STRING);
         List<Integer> colours = raw.getList("colors", NbtType.INT);
         return new CustomModelData(floats, flags, strings, colours);
      });
      registerSimple(DataComponentTypes.DYE, String.class, raw -> DyeColor.getByJavaIdentifier(raw).ordinal());
      registerSimple(DataComponentTypes.DYED_COLOR, Integer.class);
      registerSimple(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, Boolean.class);
      register(DataComponentTypes.ENCHANTMENTS, NbtMap.class, ItemStackParser::parseEnchantments);
      registerSimple(
         DataComponentTypes.FIREWORK_EXPLOSION,
         NbtMap.class,
         raw -> {
            FireworkExplosionShape shape = FireworkExplosionShape.fromJavaIdentifier(raw.getString("shape"));
            List<Integer> colours = raw.getList("colors", NbtType.INT);
            List<Integer> fadeColours = raw.getList("fade_colors", NbtType.INT);
            boolean hasTrail = raw.getBoolean("has_trail");
            boolean hasTwinkle = raw.getBoolean("has_twinkle");
            return new FireworkExplosion(
               shape.ordinal(), colours.stream().mapToInt(i -> i).toArray(), fadeColours.stream().mapToInt(i -> i).toArray(), hasTrail, hasTwinkle
            );
         }
      );
      registerSimple(DataComponentTypes.ITEM_MODEL, String.class, MinecraftKey::key);
      registerSimple(DataComponentTypes.MAP_COLOR, Integer.class);
      registerSimple(DataComponentTypes.POT_DECORATIONS, List.class, list -> list.stream().map(item -> javaItemIdentifierToNetworkId((String)item)).toList());
      register(DataComponentTypes.POTION_CONTENTS, NbtMap.class, (session, map) -> {
         Potion potion = Potion.getByJavaIdentifier(map.getString("potion"));
         int customColour = map.getInt("custom_color", -1);
         String customName = map.getString("custom_name", null);
         return new PotionContents(potion == null ? -1 : potion.ordinal(), customColour, List.of(), customName);
      });
      registerSimple(DataComponentTypes.PROFILE, NbtMap.class, SkullBlockEntityTranslator::parseResolvableProfile);
      register(DataComponentTypes.STORED_ENCHANTMENTS, NbtMap.class, ItemStackParser::parseEnchantments);
   }

   @FunctionalInterface
   private interface DataComponentParser<Raw, Parsed> {
      Parsed parse(GeyserSession session, Raw raw) throws Exception;
   }
}
