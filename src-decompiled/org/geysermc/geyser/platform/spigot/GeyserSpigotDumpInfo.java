package org.geysermc.geyser.platform.spigot;

import com.google.gson.annotations.JsonAdapter;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.dump.BootstrapDumpInfo;
import org.geysermc.geyser.text.AsteriskSerializer;

public class GeyserSpigotDumpInfo extends BootstrapDumpInfo {
   private final String platformName = Bukkit.getName();
   private final String platformVersion = Bukkit.getVersion();
   private final String platformAPIVersion = Bukkit.getBukkitVersion();
   private final boolean onlineMode = Bukkit.getOnlineMode();
   @JsonAdapter(AsteriskSerializer.class)
   private final String serverIP = Bukkit.getIp();
   private final int serverPort = Bukkit.getPort();
   private final List<BootstrapDumpInfo.PluginInfo> plugins = new ArrayList<>();

   GeyserSpigotDumpInfo() {
      for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
         this.plugins
            .add(
               new BootstrapDumpInfo.PluginInfo(
                  plugin.isEnabled(),
                  plugin.getName(),
                  plugin.getDescription().getVersion(),
                  plugin.getDescription().getMain(),
                  plugin.getDescription().getAuthors()
               )
            );
      }
   }

   @Generated
   public String getPlatformName() {
      return this.platformName;
   }

   @Generated
   public String getPlatformVersion() {
      return this.platformVersion;
   }

   @Generated
   public String getPlatformAPIVersion() {
      return this.platformAPIVersion;
   }

   @Generated
   public boolean isOnlineMode() {
      return this.onlineMode;
   }

   @Generated
   public String getServerIP() {
      return this.serverIP;
   }

   @Generated
   public int getServerPort() {
      return this.serverPort;
   }

   @Generated
   public List<BootstrapDumpInfo.PluginInfo> getPlugins() {
      return this.plugins;
   }
}
