package org.geysermc.geyser.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.bedrock.SessionAcceptCodeOfConductEvent;
import org.geysermc.geyser.api.event.java.ServerCodeOfConductEvent;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.geysermc.geyser.session.GeyserSession;

public class CodeOfConductManager {
   private static final Path SAVE_PATH = Path.of("cache/codeofconducts.json");
   private static CodeOfConductManager loaded = null;
   private final Object2IntMap<String> playerAcceptedCodeOfConducts = new Object2IntOpenHashMap<>();
   private boolean dirty = false;

   private CodeOfConductManager() {
      Path savePath = getSavePath();
      if (Files.exists(savePath) && Files.isRegularFile(savePath)) {
         GeyserImpl.getInstance().getLogger().debug("Loading codeofconducts.json");

         try (Reader reader = new FileReader(savePath.toFile())) {
            JsonObject object = new JsonParser().parse(reader).getAsJsonObject();

            for (Entry<String, JsonElement> entry : object.entrySet()) {
               this.playerAcceptedCodeOfConducts.put(entry.getKey(), entry.getValue().getAsInt());
            }
         } catch (IOException var8) {
            GeyserImpl.getInstance().getLogger().error("Failed to read code of conduct cache!", var8);
         }
      } else {
         GeyserImpl.getInstance().getLogger().debug("codeofconducts.json not found, not loading");
      }

      GeyserImpl.getInstance().getScheduledThread().scheduleAtFixedRate(this::save, 0L, 5L, TimeUnit.MINUTES);
   }

   public boolean hasAcceptedCodeOfConduct(GeyserSession session, String codeOfConduct) {
      ServerCodeOfConductEvent event = new ServerCodeOfConductEvent(session, codeOfConduct);
      session.getGeyser().getEventBus().fire(event);
      return event.accepted() || this.playerAcceptedCodeOfConducts.getInt(session.xuid()) == codeOfConduct.hashCode();
   }

   public void saveCodeOfConductAccepted(GeyserSession session, String codeOfConduct) {
      SessionAcceptCodeOfConductEvent event = new SessionAcceptCodeOfConductEvent(session, codeOfConduct);
      session.getGeyser().getEventBus().fire(event);
      if (!event.shouldSkipSaving()) {
         this.playerAcceptedCodeOfConducts.put(session.xuid(), codeOfConduct.hashCode());
         this.dirty = true;
      }
   }

   public static void trySave() {
      if (loaded != null) {
         getInstance().save();
      }
   }

   public void save() {
      if (this.dirty) {
         GeyserImpl.getInstance().getLogger().debug("Saving codeofconducts.json");
         JsonObject saved = new JsonObject();
         this.playerAcceptedCodeOfConducts.forEach(saved::addProperty);

         try {
            Files.writeString(getSavePath(), saved.toString());
            this.dirty = false;
         } catch (IOException var3) {
            GeyserImpl.getInstance().getLogger().error("Failed to write code of conduct cache!", var3);
         }
      }
   }

   private static Path getSavePath() {
      return GeyserImpl.getInstance().configDirectory().resolve(SAVE_PATH);
   }

   public static void load() {
      if (loaded == null) {
         loaded = new CodeOfConductManager();
      }
   }

   public static CodeOfConductManager getInstance() {
      if (loaded == null) {
         throw new IllegalStateException("CodeOfConductManager was accessed before loaded");
      } else {
         return loaded;
      }
   }
}
