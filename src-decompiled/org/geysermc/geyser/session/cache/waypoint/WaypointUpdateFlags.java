package org.geysermc.geyser.session.cache.waypoint;

public final class WaypointUpdateFlags {
   public static final int WORLD_POS = 1;
   public static final int IS_VISIBLE = 2;
   public static final int TEXTURE_ID = 4;
   public static final int TEXTURE_PATH = 4;
   public static final int ICON_SIZE = 8;
   public static final int COLOR = 8;
   public static final int COLOR_NEW = 16;
   public static final int CLIENT_POSITION_AUTHORITY = 16;
   public static final int CLIENT_POSITION_AUTHORITY_NEW = 32;
   public static final int ALL = 63;

   private WaypointUpdateFlags() {
   }
}
