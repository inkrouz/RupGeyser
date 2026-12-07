package org.geysermc.geyser.ping;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.JsonAdapter;
import java.lang.reflect.Type;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;

public class GeyserPingInfo {
   @JsonAdapter(GeyserPingInfo.DescriptionDeserializer.class)
   @Nullable
   private String description;
   private GeyserPingInfo.Players players;

   public GeyserPingInfo() {
   }

   public GeyserPingInfo(@Nullable String description, GeyserPingInfo.Players players) {
      this.description = description;
      this.players = players;
   }

   public GeyserPingInfo(@Nullable String description, int maxPlayers, int onlinePlayers) {
      this.description = description;
      this.players = new GeyserPingInfo.Players(maxPlayers, onlinePlayers);
   }

   @Generated
   @Nullable
   public String getDescription() {
      return this.description;
   }

   @Generated
   public GeyserPingInfo.Players getPlayers() {
      return this.players;
   }

   @Generated
   public void setDescription(@Nullable final String description) {
      this.description = description;
   }

   @Generated
   public void setPlayers(final GeyserPingInfo.Players players) {
      this.players = players;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserPingInfo other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$description = this.getDescription();
         Object other$description = other.getDescription();
         if (this$description == null ? other$description == null : this$description.equals(other$description)) {
            Object this$players = this.getPlayers();
            Object other$players = other.getPlayers();
            return this$players == null ? other$players == null : this$players.equals(other$players);
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserPingInfo;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $description = this.getDescription();
      result = result * 59 + ($description == null ? 43 : $description.hashCode());
      Object $players = this.getPlayers();
      return result * 59 + ($players == null ? 43 : $players.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserPingInfo(description=" + this.getDescription() + ", players=" + this.getPlayers() + ")";
   }

   private static final class DescriptionDeserializer implements JsonDeserializer<String> {
      public String deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         return json.toString();
      }
   }

   public static class Players {
      private int max;
      private int online;

      public Players() {
      }

      public Players(int max, int online) {
         this.max = max;
         this.online = online;
      }

      @Generated
      public int getMax() {
         return this.max;
      }

      @Generated
      public int getOnline() {
         return this.online;
      }

      @Generated
      public void setMax(final int max) {
         this.max = max;
      }

      @Generated
      public void setOnline(final int online) {
         this.online = online;
      }

      @Generated
      @Override
      public boolean equals(final Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof GeyserPingInfo.Players other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else {
            return this.getMax() != other.getMax() ? false : this.getOnline() == other.getOnline();
         }
      }

      @Generated
      protected boolean canEqual(final Object other) {
         return other instanceof GeyserPingInfo.Players;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         result = result * 59 + this.getMax();
         return result * 59 + this.getOnline();
      }

      @Generated
      @Override
      public String toString() {
         return "GeyserPingInfo.Players(max=" + this.getMax() + ", online=" + this.getOnline() + ")";
      }
   }
}
