package org.geysermc.geyser.adapters.paper;

import java.util.Arrays;

public final class PaperAdapters {
   private static PaperWorldAdapter worldAdapter;
   private static final int[] protocols = new int[]{766, 768, 774};

   public static void registerClosestWorldAdapter(int version) throws Exception {
      if (version < protocols[0]) {
         throw new IllegalArgumentException("Java versions pre-1.20.5 should use the Spigot mapped SpigotAdapters!");
      } else if (Arrays.stream(protocols).anyMatch(value -> version == value)) {
         registerWorldAdapter(version);
      } else {
         int closest = Arrays.stream(protocols)
            .filter(v -> v <= version)
            .max()
            .orElseThrow(() -> new IllegalArgumentException("No compatible protocol found for " + version + "!"));
         registerWorldAdapter(closest);
      }
   }

   public static void registerWorldAdapter(int version) throws Exception {
      Class<?> adapterVersion = Class.forName("org.geysermc.geyser.adapters.paper.v" + version + ".WorldAdapter_v" + version);
      worldAdapter = (PaperWorldAdapter)adapterVersion.getConstructor().newInstance();
   }

   public static PaperWorldAdapter getWorldAdapter() {
      return worldAdapter;
   }

   private PaperAdapters() {
   }
}
