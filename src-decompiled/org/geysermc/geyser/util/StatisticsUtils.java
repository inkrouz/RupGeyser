package org.geysermc.geyser.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.form.SimpleForm.Builder;
import org.geysermc.cumulus.util.FormImage.Type;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.block.type.Block;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.BreakBlockStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.BreakItemStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.CraftItemStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.CustomStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.DropItemStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.KillEntityStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.KilledByEntityStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.PickupItemStatistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.Statistic;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.UseItemStatistic;

public class StatisticsUtils {
   private static final Pattern CONTENT_PATTERN = Pattern.compile("^\\S+:", 8);

   public static void buildAndSendStatisticsMenu(GeyserSession session) {
      String language = session.locale();
      session.sendForm(
         SimpleForm.builder()
            .translator(StatisticsUtils::translate, language)
            .title("gui.stats")
            .button("stat.generalButton", Type.PATH, "textures/ui/World")
            .button("stat.itemsButton - stat_type.minecraft.mined", Type.PATH, "textures/items/iron_pickaxe")
            .button("stat.itemsButton - stat_type.minecraft.broken", Type.PATH, "textures/items/record_11")
            .button("stat.itemsButton - stat_type.minecraft.crafted", Type.PATH, "textures/blocks/crafting_table_side")
            .button("stat.itemsButton - stat_type.minecraft.used", Type.PATH, "textures/ui/Wrenches1")
            .button("stat.itemsButton - stat_type.minecraft.picked_up", Type.PATH, "textures/blocks/chest_front")
            .button("stat.itemsButton - stat_type.minecraft.dropped", Type.PATH, "textures/ui/trash_default")
            .button("stat.mobsButton - geyser.statistics.killed", Type.PATH, "textures/items/diamond_sword")
            .button("stat.mobsButton - geyser.statistics.killed_by", Type.PATH, "textures/ui/wither_heart_flash")
            .validResultHandler(
               response -> {
                  Builder builder = SimpleForm.builder().translator(StatisticsUtils::translate, language);
                  List<String> content = new ArrayList<>();
                  List<Item> itemRegistry = Registries.JAVA_ITEMS.get();
                  switch (response.clickedButtonId()) {
                     case 0:
                        builder.title("stat.generalButton");

                        for (Object2IntMap.Entry<Statistic> entryxxxxxxxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxxxxxxxx.getKey() instanceof CustomStatistic statistic) {
                              String statName = statistic.name().toLowerCase(Locale.ROOT);
                              IntFunction<String> formatter = StatisticFormatters.get(statistic.getFormat());
                              content.add("stat.minecraft." + statName + ": " + formatter.apply(entryxxxxxxxx.getIntValue()));
                           }
                        }
                        break;
                     case 1:
                        builder.title("stat.itemsButton - stat_type.minecraft.mined");

                        for (Object2IntMap.Entry<Statistic> entryxxxxxxx : session.getStatistics().object2IntEntrySet()) {
                           Object patt0$temp = entryxxxxxxx.getKey();
                           if (patt0$temp instanceof BreakBlockStatistic) {
                              BreakBlockStatistic statistic = (BreakBlockStatistic)patt0$temp;
                              patt0$temp = BlockRegistries.JAVA_BLOCKS.get(statistic.getId());
                              if (patt0$temp != null) {
                                 String identifier = "block.minecraft." + ((Block)patt0$temp).javaIdentifier().value();
                                 content.add(identifier + ": " + entryxxxxxxx.getIntValue());
                              }
                           }
                        }
                        break;
                     case 2:
                        builder.title("stat.itemsButton - stat_type.minecraft.broken");

                        for (Object2IntMap.Entry<Statistic> entryxxxxxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxxxxxx.getKey() instanceof BreakItemStatistic statistic) {
                              Item item = itemRegistry.get(statistic.getId());
                              content.add(getItemTranslateKey(item, language) + ": " + entryxxxxxx.getIntValue());
                           }
                        }
                        break;
                     case 3:
                        builder.title("stat.itemsButton - stat_type.minecraft.crafted");

                        for (Object2IntMap.Entry<Statistic> entryxxxxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxxxxx.getKey() instanceof CraftItemStatistic statistic) {
                              Item item = itemRegistry.get(statistic.getId());
                              content.add(getItemTranslateKey(item, language) + ": " + entryxxxxx.getIntValue());
                           }
                        }
                        break;
                     case 4:
                        builder.title("stat.itemsButton - stat_type.minecraft.used");

                        for (Object2IntMap.Entry<Statistic> entryxxxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxxxx.getKey() instanceof UseItemStatistic statistic) {
                              Item item = itemRegistry.get(statistic.getId());
                              content.add(getItemTranslateKey(item, language) + ": " + entryxxxx.getIntValue());
                           }
                        }
                        break;
                     case 5:
                        builder.title("stat.itemsButton - stat_type.minecraft.picked_up");

                        for (Object2IntMap.Entry<Statistic> entryxxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxxx.getKey() instanceof PickupItemStatistic statistic) {
                              Item item = itemRegistry.get(statistic.getId());
                              content.add(getItemTranslateKey(item, language) + ": " + entryxxx.getIntValue());
                           }
                        }
                        break;
                     case 6:
                        builder.title("stat.itemsButton - stat_type.minecraft.dropped");

                        for (Object2IntMap.Entry<Statistic> entryxx : session.getStatistics().object2IntEntrySet()) {
                           if (entryxx.getKey() instanceof DropItemStatistic statistic) {
                              Item item = itemRegistry.get(statistic.getId());
                              content.add(getItemTranslateKey(item, language) + ": " + entryxx.getIntValue());
                           }
                        }
                        break;
                     case 7:
                        builder.title("stat.mobsButton - geyser.statistics.killed");

                        for (Object2IntMap.Entry<Statistic> entryx : session.getStatistics().object2IntEntrySet()) {
                           if (entryx.getKey() instanceof KillEntityStatistic statistic) {
                              GeyserEntityType type = GeyserEntityType.of(statistic.getEntity());
                              content.add(EntityUtils.translatedEntityName(type, session) + ": " + entryx.getIntValue());
                           }
                        }
                        break;
                     case 8:
                        builder.title("stat.mobsButton - geyser.statistics.killed_by");

                        for (Object2IntMap.Entry<Statistic> entry : session.getStatistics().object2IntEntrySet()) {
                           if (entry.getKey() instanceof KilledByEntityStatistic statistic) {
                              GeyserEntityType type = GeyserEntityType.of(statistic.getEntity());
                              content.add(EntityUtils.translatedEntityName(type, session) + ": " + entry.getIntValue());
                           }
                        }
                        break;
                     default:
                        return;
                  }

                  StringBuilder assembledContent = new StringBuilder();
                  if (content.size() == 0) {
                     assembledContent.append("geyser.statistics.none");
                  } else {
                     content.replaceAll(x -> translate(x, language));
                     content.sort(String::compareTo);

                     for (int i = 0; i < content.size(); i++) {
                        assembledContent.append(content.get(i));
                        if (i % 2 == 0) {
                           assembledContent.append("§7\n");
                        } else {
                           assembledContent.append("§r\n");
                        }
                     }
                  }

                  session.sendForm(
                     builder.content(assembledContent.toString())
                        .button("gui.back", Type.PATH, "textures/gui/newgui/undo")
                        .validResultHandler(response1 -> buildAndSendStatisticsMenu(session))
                  );
               }
            )
      );
   }

   private static String getItemTranslateKey(Item item, String language) {
      return MinecraftLocale.getLocaleString(item.translationKey(), language);
   }

   private static String translate(String keys, String locale) {
      Matcher matcher = CONTENT_PATTERN.matcher(keys);
      StringBuilder buffer = new StringBuilder();

      while (matcher.find()) {
         String group = matcher.group();
         matcher.appendReplacement(buffer, translateEntry(group.substring(0, group.length() - 1), locale) + ":");
      }

      if (buffer.length() != 0) {
         return matcher.appendTail(buffer).toString();
      } else {
         String[] keySplitted = keys.split(" - ");

         for (int i = 0; i < keySplitted.length; i++) {
            keySplitted[i] = translateEntry(keySplitted[i], locale);
         }

         return String.join(" - ", keySplitted);
      }
   }

   private static String translateEntry(String key, String locale) {
      return key.startsWith("geyser.") ? GeyserLocale.getPlayerLocaleString(key, locale) : MinecraftLocale.getLocaleString(key, locale);
   }
}
