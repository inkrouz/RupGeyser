package org.geysermc.geyser.adapters.spigot;

public final class SpigotAdapters {
   private static SpigotWorldAdapter worldAdapter;

   public static void registerWorldAdapter(String version) throws Exception {
      Class<?> adapterVersion = Class.forName("org.geysermc.geyser.adapters.spigot." + version + ".WorldAdapter_" + version);
      worldAdapter = (SpigotWorldAdapter)adapterVersion.getConstructor().newInstance();
   }

   public static SpigotWorldAdapter getWorldAdapter() {
      return worldAdapter;
   }

   private SpigotAdapters() {
   }
}
