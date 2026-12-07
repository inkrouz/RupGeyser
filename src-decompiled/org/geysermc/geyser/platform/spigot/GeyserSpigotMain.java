package org.geysermc.geyser.platform.spigot;

import org.geysermc.geyser.GeyserMain;

public class GeyserSpigotMain extends GeyserMain {
   public static void main(String[] args) {
      new GeyserSpigotMain().displayMessage();
   }

   @Override
   public String getPluginType() {
      return "Spigot or Paper (recommended)";
   }

   @Override
   public String getPluginFolder() {
      return "plugins";
   }
}
