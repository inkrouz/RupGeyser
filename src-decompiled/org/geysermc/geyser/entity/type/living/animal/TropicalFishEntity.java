package org.geysermc.geyser.entity.type.living.animal;

import com.google.common.collect.ImmutableList;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.AbstractFishEntity;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

public class TropicalFishEntity extends AbstractFishEntity {
   private static final IntList PREDEFINED_VARIANTS = IntList.of(
      117506305,
      117899265,
      185008129,
      117441793,
      118161664,
      65536,
      50726144,
      67764993,
      234882305,
      67110144,
      117441025,
      16778497,
      101253888,
      50660352,
      918529,
      235340288,
      918273,
      67108865,
      917504,
      459008,
      67699456,
      67371009
   );
   private static final List<String> VARIANT_NAMES = ImmutableList.of(
      "kob", "sunstreak", "snooper", "dasher", "brinely", "spotty", "flopper", "stripey", "glitter", "blockfish", "betty", "clayfish", new String[0]
   );
   private static final List<String> COLOR_NAMES = ImmutableList.of(
      "white",
      "orange",
      "magenta",
      "light_blue",
      "yellow",
      "lime",
      "pink",
      "gray",
      "light_gray",
      "cyan",
      "purple",
      "blue",
      new String[]{"brown", "green", "red", "black"}
   );

   public TropicalFishEntity(EntitySpawnContext context) {
      super(context);
   }

   public void setFishVariant(IntEntityMetadata entityMetadata) {
      int varNumber = entityMetadata.getPrimitiveValue();
      this.metadata.put(EntityDataTypes.VARIANT, getShape(varNumber));
      this.metadata.put(EntityDataTypes.MARK_VARIANT, getPattern(varNumber));
      this.metadata.put(EntityDataTypes.COLOR, getBaseColor(varNumber));
      this.metadata.put(EntityDataTypes.COLOR_2, getPatternColor(varNumber));
   }

   public static int getPackedVariant(int pattern, int baseColor, int patternColor) {
      return pattern & 65535 | (baseColor & 0xFF) << 16 | (patternColor & 0xFF) << 24;
   }

   public static int getShape(int variant) {
      return Math.min(variant & 0xFF, 1);
   }

   public static int getPattern(int variant) {
      return Math.min(variant >> 8 & 0xFF, 5);
   }

   public static byte getBaseColor(int variant) {
      byte color = (byte)(variant >> 16 & 0xFF);
      return 0 <= color && color <= 15 ? color : 0;
   }

   public static byte getPatternColor(int variant) {
      byte color = (byte)(variant >> 24 & 0xFF);
      return 0 <= color && color <= 15 ? color : 0;
   }

   public static String getVariantName(int variant) {
      int id = 6 * getShape(variant) + getPattern(variant);
      return VARIANT_NAMES.get(id);
   }

   public static String getColorName(byte colorId) {
      return COLOR_NAMES.get(colorId);
   }

   public static int getPredefinedId(int variant) {
      return PREDEFINED_VARIANTS.indexOf(variant);
   }
}
