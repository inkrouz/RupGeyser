package org.geysermc.geyser.api.util;

public record PlatformType(String platformName) {
   @Deprecated
   public static final PlatformType ANDROID = new PlatformType("Android");
   public static final PlatformType BUNGEECORD = new PlatformType("BungeeCord");
   public static final PlatformType FABRIC = new PlatformType("Fabric");
   public static final PlatformType NEOFORGE = new PlatformType("NeoForge");
   public static final PlatformType SPIGOT = new PlatformType("Spigot");
   @Deprecated
   public static final PlatformType SPONGE = new PlatformType("Sponge");
   public static final PlatformType STANDALONE = new PlatformType("Standalone");
   public static final PlatformType VELOCITY = new PlatformType("Velocity");
   public static final PlatformType VIAPROXY = new PlatformType("ViaProxy");
}
