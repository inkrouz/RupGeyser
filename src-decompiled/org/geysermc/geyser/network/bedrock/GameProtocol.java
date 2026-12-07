package org.geysermc.geyser.network.bedrock;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168_hotfix4;
import org.cloudburstmc.protocol.bedrock.codec.v2169.Bedrock_v2169;
import org.cloudburstmc.protocol.bedrock.codec.v2193.Bedrock_v2193;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v800.Bedrock_v800;
import org.cloudburstmc.protocol.bedrock.codec.v818.Bedrock_v818;
import org.cloudburstmc.protocol.bedrock.codec.v819.Bedrock_v819;
import org.cloudburstmc.protocol.bedrock.codec.v827.Bedrock_v827;
import org.cloudburstmc.protocol.bedrock.codec.v844.Bedrock_v844;
import org.cloudburstmc.protocol.bedrock.codec.v859.Bedrock_v859;
import org.cloudburstmc.protocol.bedrock.codec.v860.Bedrock_v860;
import org.cloudburstmc.protocol.bedrock.codec.v898.Bedrock_v898;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.geysermc.geyser.api.util.MinecraftVersion;
import org.geysermc.geyser.impl.MinecraftVersionImpl;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftCodec;
import org.geysermc.mcprotocollib.protocol.codec.PacketCodec;
import tel.inkro.patch.Support2660;

public final class GameProtocol {
   static final List<BedrockCodec> SUPPORTED_BEDROCK_CODECS = new ArrayList<>();
   public static final IntList SUPPORTED_BEDROCK_PROTOCOLS = new IntArrayList();
   public static final List<MinecraftVersion> SUPPORTED_BEDROCK_VERSIONS = new ArrayList<>();
   public static final int DEFAULT_BEDROCK_PROTOCOL;
   public static final String DEFAULT_BEDROCK_VERSION;
   private static final PacketCodec DEFAULT_JAVA_CODEC = MinecraftCodec.CODEC;

   private static void register(BedrockCodec codec, String... minecraftVersions) {
      codec = CodecProcessor.processCodec(codec);
      SUPPORTED_BEDROCK_CODECS.add(codec);
      SUPPORTED_BEDROCK_PROTOCOLS.add(codec.getProtocolVersion());

      for (String version : minecraftVersions) {
         SUPPORTED_BEDROCK_VERSIONS.add(new MinecraftVersionImpl(version, codec.getProtocolVersion()));
      }
   }

   private static void register(BedrockCodec codec) {
      register(codec, codec.getMinecraftVersion());
   }

   @Nullable
   public static BedrockCodec getBedrockCodec(int protocolVersion) {
      for (BedrockCodec packetCodec : SUPPORTED_BEDROCK_CODECS) {
         if (packetCodec.getProtocolVersion() == protocolVersion) {
            return packetCodec;
         }
      }

      return null;
   }

   public static boolean isPreCreativeInventoryRewrite(int protocolVersion) {
      return false;
   }

   public static boolean isPreWinterDrop(GeyserSession session) {
      return false;
   }

   public static boolean is1_21_70orHigher(GeyserSession session) {
      return true;
   }

   public static boolean isTheOneVersionWithBrokenForms(GeyserSession session) {
      return session.protocolVersion() == Bedrock_v786.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_80orHigher(GeyserSession session) {
      return is1_21_80orHigher(session.protocolVersion());
   }

   public static boolean is1_21_80orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v800.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_80(GeyserSession session) {
      return session.protocolVersion() == Bedrock_v800.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_90orHigher(GeyserSession session) {
      return is1_21_90orHigher(session.protocolVersion());
   }

   public static boolean is1_21_90orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v818.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_100(GeyserSession session) {
      return session.protocolVersion() == Bedrock_v827.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_110orHigher(GeyserSession session) {
      return is1_21_110orHigher(session.protocolVersion());
   }

   public static boolean is1_21_110orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v844.CODEC.getProtocolVersion();
   }

   public static boolean is1_21_130orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v898.CODEC.getProtocolVersion();
   }

   public static boolean is26_10orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v944.CODEC.getProtocolVersion();
   }

   public static boolean is26_20orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v975.CODEC.getProtocolVersion();
   }

   public static boolean is26_30orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v1001.CODEC.getProtocolVersion();
   }

   public static boolean is26_40orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v2168.CODEC.getProtocolVersion();
   }

   public static boolean is26_50orHigher(int protocolVersion) {
      return protocolVersion >= Bedrock_v2193.CODEC.getProtocolVersion();
   }

   public static List<String> getJavaVersions() {
      return List.of(DEFAULT_JAVA_CODEC.getMinecraftVersion(), "26.1.1", "26.1.2");
   }

   public static int getJavaProtocolVersion() {
      return DEFAULT_JAVA_CODEC.getProtocolVersion();
   }

   public static String getJavaMinecraftVersion() {
      return DEFAULT_JAVA_CODEC.getMinecraftVersion();
   }

   public static String getAllSupportedBedrockVersions() {
      return SUPPORTED_BEDROCK_VERSIONS.stream().map(MinecraftVersion::versionString).collect(Collectors.joining(", "));
   }

   public static String getAllSupportedJavaVersions() {
      return String.join(", ", getJavaVersions());
   }

   private GameProtocol() {
   }

   static {
      register(Bedrock_v786.CODEC, "1.21.70", "1.21.71", "1.21.72", "1.21.73");
      register(Bedrock_v800.CODEC, "1.21.80", "1.21.81", "1.21.82", "1.21.83", "1.21.84");
      register(Bedrock_v818.CODEC, "1.21.90", "1.21.91", "1.21.92");
      register(Bedrock_v819.CODEC, "1.21.93", "1.21.94");
      register(Bedrock_v827.CODEC, "1.21.100", "1.21.101");
      register(Bedrock_v844.CODEC, "1.21.111", "1.21.112", "1.21.113", "1.21.114");
      register(Bedrock_v859.CODEC, "1.21.120", "1.21.121", "1.21.122", "1.21.123");
      register(Bedrock_v860.CODEC);
      register(Bedrock_v898.CODEC, "1.21.130", "1.21.131", "1.21.132");
      register(Bedrock_v924.CODEC, "26.0", "26.1", "26.2", "26.3");
      register(Bedrock_v944.CODEC, "26.10");
      register(Bedrock_v975.CODEC, "26.20", "26.21", "26.22", "26.23");
      register(Bedrock_v1001.CODEC, "26.30", "26.31", "26.32", "26.33", "26.34");
      register(Bedrock_v2168_hotfix4.CODEC, "26.40", "26.41", "26.42", "26.43", "26.44");
      register(Bedrock_v2169.CODEC, "26.45");
      register(Bedrock_v2193.CODEC, "26.50", "26.51", "26.52");
      MinecraftVersion latestBedrock = SUPPORTED_BEDROCK_VERSIONS.getLast();
      DEFAULT_BEDROCK_VERSION = latestBedrock.versionString();
      DEFAULT_BEDROCK_PROTOCOL = latestBedrock.protocolVersion();
      Support2660.apply();
   }
}
