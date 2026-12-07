package org.geysermc.geyser.item.type;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.geysermc.geyser.item.TooltipOptions;
import org.geysermc.geyser.level.FireworkColor;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrays;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.BedrockItemBuilder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Fireworks;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Fireworks.FireworkExplosion;

public class FireworkRocketItem extends Item implements BedrockRequiresTagItem {
   public FireworkRocketItem(String javaIdentifier, Item.Builder builder) {
      super(javaIdentifier, builder);
   }

   @Override
   public void translateComponentsToBedrock(
      @NonNull GeyserSession session, @NonNull DataComponents components, @NonNull TooltipOptions tooltip, @NonNull BedrockItemBuilder builder
   ) {
      super.translateComponentsToBedrock(session, components, tooltip, builder);
      Fireworks fireworks = components.get(DataComponentTypes.FIREWORKS);
      if (fireworks != null) {
         NbtMapBuilder fireworksNbt = NbtMap.builder();
         fireworksNbt.putByte("Flight", (byte)fireworks.getFlightDuration());
         List<FireworkExplosion> explosions = fireworks.getExplosions();
         if (!explosions.isEmpty()) {
            List<NbtMap> explosionNbt = new ArrayList<>();

            for (FireworkExplosion explosion : explosions) {
               explosionNbt.add(translateExplosionToBedrock(explosion));
            }

            fireworksNbt.putList("Explosions", NbtType.COMPOUND, explosionNbt);
         } else {
            fireworksNbt.put("Explosions", NbtList.EMPTY);
         }

         builder.putCompound("Fireworks", fireworksNbt.build());
         if (tooltip.showInTooltip(DataComponentTypes.FIREWORKS)) {
            List<String> lore = builder.getOrCreateLore();
            lore.add(withTranslation("§r", "item.fireworks.flight", " " + fireworks.getFlightDuration()));

            for (FireworkExplosion explosion : explosions) {
               lore.add(withTranslation("§r  ", "item.fireworksCharge.type." + explosion.getShapeId()));
               List<String> colors = new ArrayList<>();
               colors.add("§r  ");

               for (int color : explosion.getColors()) {
                  FireworkColor fireworkColor = FireworkColor.values()[FireworkColor.fromJavaRGB(color)];
                  colors.add("item.fireworksCharge." + fireworkColor.getName());
                  colors.add(" ");
               }

               if (explosion.getColors().length != 0) {
                  lore.add(withTranslation(colors.toArray(new String[0])));
               }

               colors.clear();
               colors.add("§r  ");
               colors.add("item.fireworksCharge.fadeTo");
               colors.add(" ");

               for (int color : explosion.getFadeColors()) {
                  FireworkColor fireworkColor = FireworkColor.values()[FireworkColor.fromJavaRGB(color)];
                  colors.add("item.fireworksCharge." + fireworkColor.getName());
                  colors.add(" ");
               }

               if (explosion.getFadeColors().length != 0) {
                  lore.add(withTranslation(colors.toArray(new String[0])));
               }

               if (explosion.isHasTrail()) {
                  lore.add(withTranslation("§r  ", "item.fireworksCharge.trail"));
               }

               if (explosion.isHasTwinkle()) {
                  lore.add(withTranslation("§r  ", "item.fireworksCharge.flicker"));
               }
            }
         }
      }
   }

   @Override
   public void translateNbtToJava(@NonNull GeyserSession session, @NonNull NbtMap bedrockTag, @NonNull DataComponents components, @NonNull ItemMapping mapping) {
      super.translateNbtToJava(session, bedrockTag, components, mapping);
      NbtMap fireworksTag = bedrockTag.getCompound("Fireworks");
      if (!fireworksTag.isEmpty()) {
         int flightDuration = 1;
         if (fireworksTag.containsKey("Flight")) {
            flightDuration = fireworksTag.getByte("Flight");
         }

         List<NbtMap> explosions = fireworksTag.getList("Explosions", NbtType.COMPOUND);
         if (!explosions.isEmpty()) {
            List<FireworkExplosion> javaExplosions = new ArrayList<>();

            for (NbtMap explosion : explosions) {
               FireworkExplosion javaExplosion = translateExplosionToJava(explosion);
               if (javaExplosion != null) {
                  javaExplosions.add(javaExplosion);
               }
            }

            components.put(DataComponentTypes.FIREWORKS, new Fireworks(flightDuration, javaExplosions));
         } else {
            components.put(DataComponentTypes.FIREWORKS, new Fireworks(flightDuration, List.of()));
         }
      }
   }

   static NbtMap translateExplosionToBedrock(FireworkExplosion explosion) {
      NbtMapBuilder newExplosionData = NbtMap.builder();
      newExplosionData.putByte("FireworkType", (byte)explosion.getShapeId());
      int[] oldColors = explosion.getColors();
      byte[] colors = new byte[oldColors.length];
      int i = 0;

      for (int color : oldColors) {
         colors[i++] = FireworkColor.fromJavaRGB(color);
      }

      newExplosionData.putByteArray("FireworkColor", colors);
      oldColors = explosion.getFadeColors();
      colors = new byte[oldColors.length];
      i = 0;

      for (int color : oldColors) {
         colors[i++] = FireworkColor.fromJavaRGB(color);
      }

      newExplosionData.putByteArray("FireworkFade", colors);
      newExplosionData.putBoolean("FireworkTrail", explosion.isHasTrail());
      newExplosionData.putBoolean("FireworkFlicker", explosion.isHasTwinkle());
      return newExplosionData.build();
   }

   static FireworkExplosion translateExplosionToJava(NbtMap explosion) {
      byte[] javaColors = explosion.getByteArray("FireworkColor", null);
      if (javaColors == null) {
         return null;
      } else {
         int[] colors = new int[javaColors.length];
         int i = 0;

         for (byte color : javaColors) {
            colors[i++] = FireworkColor.fromBedrockId(color);
         }

         return new FireworkExplosion(0, colors, IntArrays.EMPTY_ARRAY, false, false);
      }
   }

   public static String withTranslation(String... strings) {
      JsonObject object = new JsonObject();
      JsonArray array = new JsonArray();

      for (String s : strings) {
         JsonObject object1 = new JsonObject();
         object1.addProperty("translate", s);
         array.add(object1);
      }

      object.add("rawtext", array);
      return object.toString();
   }
}
