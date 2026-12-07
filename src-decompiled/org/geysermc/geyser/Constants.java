package org.geysermc.geyser;

import java.net.URI;
import java.net.URISyntaxException;

public final class Constants {
   public static final URI GLOBAL_API_WS_URI;
   public static final URI GLOBAL_API_WS_URI_ALT;
   public static final String NEWS_OVERVIEW_URL = "https://api.geysermc.org/v2/news/";
   public static final String NEWS_PROJECT_NAME = "geyser";
   public static final String FLOODGATE_DOWNLOAD_LOCATION = "https://geysermc.org/download#floodgate";
   public static final String GEYSER_DOWNLOAD_LOCATION = "https://geysermc.org/download";
   static final String SAVED_AUTH_CHAINS_FILE = "saved-auth-chains.json";
   public static final String GEYSER_CUSTOM_NAMESPACE = "geyser_custom";
   public static final String MINECRAFT_SKIN_SERVER_URL = "https://textures.minecraft.net/texture/";
   public static final int CONFIG_VERSION = 8;
   public static final int BSTATS_ID = 5273;

   static {
      URI wsUri = null;

      try {
         wsUri = new URI("wss://api.geysermc.org/ws");
      } catch (URISyntaxException var4) {
         var4.printStackTrace();
      }

      GLOBAL_API_WS_URI = wsUri;
      URI wsUriAlt = null;

      try {
         wsUriAlt = new URI("wss://ws.geysermc.org/ws");
      } catch (URISyntaxException var3) {
      }

      GLOBAL_API_WS_URI_ALT = wsUriAlt;
   }
}
