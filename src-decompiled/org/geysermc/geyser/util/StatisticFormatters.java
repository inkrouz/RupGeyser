package org.geysermc.geyser.util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntFunction;
import org.geysermc.mcprotocollib.protocol.data.game.statistic.StatisticFormat;

public final class StatisticFormatters {
   private static final Map<StatisticFormat, IntFunction<String>> FORMATTERS = new EnumMap<>(StatisticFormat.class);
   private static final DecimalFormat FORMAT = new DecimalFormat("###,###,##0.00");
   public static final IntFunction<String> INTEGER = NumberFormat.getIntegerInstance(Locale.US)::format;

   public static IntFunction<String> get(StatisticFormat format) {
      return FORMATTERS.getOrDefault(format, INTEGER);
   }

   private StatisticFormatters() {
   }

   static {
      FORMATTERS.put(StatisticFormat.INTEGER, INTEGER);
      FORMATTERS.put(StatisticFormat.TENTHS, value -> FORMAT.format((double)value / 10.0));
      FORMATTERS.put(StatisticFormat.DISTANCE, centimeter -> {
         double meter = (double)centimeter / 100.0;
         double kilometer = meter / 1000.0;
         if (kilometer > 0.5) {
            return FORMAT.format(kilometer) + " km";
         } else {
            return meter > 0.5 ? FORMAT.format(meter) + " m" : centimeter + " cm";
         }
      });
      FORMATTERS.put(StatisticFormat.TIME, ticks -> {
         double seconds = (double)ticks / 20.0;
         double minutes = seconds / 60.0;
         double hours = minutes / 60.0;
         double days = hours / 24.0;
         double years = days / 365.0;
         if (years > 0.5) {
            return FORMAT.format(years) + " y";
         } else if (days > 0.5) {
            return FORMAT.format(days) + " d";
         } else if (hours > 0.5) {
            return FORMAT.format(hours) + " h";
         } else {
            return minutes > 0.5 ? FORMAT.format(minutes) + " m" : FORMAT.format(seconds) + " s";
         }
      });
   }
}
