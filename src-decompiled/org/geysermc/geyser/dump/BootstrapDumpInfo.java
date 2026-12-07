package org.geysermc.geyser.dump;

import com.google.gson.annotations.JsonAdapter;
import java.util.List;
import lombok.Generated;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.text.AsteriskSerializer;

public class BootstrapDumpInfo {
   private final PlatformType platform = GeyserImpl.getInstance().platformType();

   @Generated
   public PlatformType getPlatform() {
      return this.platform;
   }

   public static class ListenerInfo {
      @JsonAdapter(AsteriskSerializer.class)
      public String ip;
      public int port;

      @Generated
      public String getIp() {
         return this.ip;
      }

      @Generated
      public int getPort() {
         return this.port;
      }

      @Generated
      public ListenerInfo(final String ip, final int port) {
         this.ip = ip;
         this.port = port;
      }
   }

   public static class PluginInfo {
      public boolean enabled;
      public String name;
      public String version;
      public String main;
      public List<String> authors;

      @Generated
      public boolean isEnabled() {
         return this.enabled;
      }

      @Generated
      public String getName() {
         return this.name;
      }

      @Generated
      public String getVersion() {
         return this.version;
      }

      @Generated
      public String getMain() {
         return this.main;
      }

      @Generated
      public List<String> getAuthors() {
         return this.authors;
      }

      @Generated
      public PluginInfo(final boolean enabled, final String name, final String version, final String main, final List<String> authors) {
         this.enabled = enabled;
         this.name = name;
         this.version = version;
         this.main = main;
         this.authors = authors;
      }
   }
}
