package org.geysermc.geyser.api.event.bedrock;

import java.util.UUID;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.event.connection.ConnectionEvent;
import org.geysermc.geyser.api.skin.Cape;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.api.skin.SkinData;
import org.geysermc.geyser.api.skin.SkinGeometry;

public abstract class SessionSkinApplyEvent extends ConnectionEvent {
   private final String username;
   private final UUID uuid;
   private final boolean slim;
   private final boolean bedrock;
   private final SkinData originalSkinData;

   public SessionSkinApplyEvent(GeyserConnection connection, String username, UUID uuid, boolean slim, boolean bedrock, SkinData skinData) {
      super(connection);
      this.username = username;
      this.uuid = uuid;
      this.slim = slim;
      this.bedrock = bedrock;
      this.originalSkinData = skinData;
   }

   public String username() {
      return this.username;
   }

   public UUID uuid() {
      return this.uuid;
   }

   public boolean slim() {
      return this.slim;
   }

   public boolean bedrock() {
      return this.bedrock;
   }

   public SkinData originalSkin() {
      return this.originalSkinData;
   }

   public abstract SkinData skinData();

   public abstract void skin(Skin newSkin);

   public abstract void cape(Cape newCape);

   public abstract void geometry(SkinGeometry newGeometry);

   public void geometry(String geometryName, String geometryData) {
      this.geometry(new SkinGeometry("{\"geometry\" :{\"default\" :\"" + geometryName + "\"}}", geometryData));
   }
}
