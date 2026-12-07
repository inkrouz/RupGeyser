package org.geysermc.geyser.skin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLException;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.geysermc.floodgate.util.WebsocketEventType;
import org.geysermc.geyser.Constants;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.JsonUtils;
import org.geysermc.geyser.util.PluginMessageUtils;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public final class FloodgateSkinUploader {
   private static final int MAX_QUEUED_ENTRIES = 500;
   private final GeyserLogger logger;
   private final WebSocketClient client;
   private volatile boolean closed;
   @MonotonicNonNull
   private Deque<String> skinQueue = null;
   private int id;
   private String verifyCode;
   private boolean allowSubscribers = false;
   private int subscribersCount;
   private int protocolErrorCount = 0;

   public FloodgateSkinUploader(GeyserImpl geyser) {
      this.logger = geyser.getLogger();
      this.client = new WebSocketClient(Constants.GLOBAL_API_WS_URI) {
         @Override
         public void onOpen(ServerHandshake handshake) {
            this.setConnectionLostTimeout(11);
            boolean hasSkinQueue = FloodgateSkinUploader.this.skinQueue != null;
            if (!hasSkinQueue) {
               FloodgateSkinUploader.this.skinQueue = new LinkedList<>();
            } else {
               synchronized (FloodgateSkinUploader.this.skinQueue) {
                  Iterator<String> queueIterator = FloodgateSkinUploader.this.skinQueue.iterator();

                  while (this.isOpen() && queueIterator.hasNext()) {
                     this.send(queueIterator.next());
                     queueIterator.remove();
                  }
               }
            }
         }

         @Override
         public void onMessage(String message) {
            try {
               JsonObject node = JsonUtils.parseJson(message);
               if (node.has("error")) {
                  FloodgateSkinUploader.this.logger.error("Got an error: " + node.get("error").getAsString());
                  return;
               }

               int typeId = node.get("event_id").getAsInt();
               WebsocketEventType type = WebsocketEventType.fromId(typeId);
               if (type == null) {
                  FloodgateSkinUploader.this.logger
                     .warning(String.format("Got (unknown) type %s. Ensure that Geyser is on the latest version and report this issue!", typeId));
                  return;
               }

               switch (type) {
                  case SUBSCRIBER_CREATED:
                     FloodgateSkinUploader.this.id = node.get("id").getAsInt();
                     FloodgateSkinUploader.this.verifyCode = node.get("verify_code").getAsString();
                     FloodgateSkinUploader.this.allowSubscribers = !node.has("allow_subscribers") || node.get("allow_subscribers").getAsBoolean();
                     break;
                  case SUBSCRIBER_COUNT:
                     FloodgateSkinUploader.this.subscribersCount = node.get("subscribers_count").getAsInt();
                     break;
                  case SKIN_UPLOADED:
                     if (FloodgateSkinUploader.this.subscribersCount == 1) {
                        String xuid = node.get("xuid").getAsString();
                        GeyserSession session = geyser.connectionByXuid(xuid);
                        if (session != null) {
                           if (!node.get("success").getAsBoolean()) {
                              FloodgateSkinUploader.this.logger.info("Failed to upload skin for " + session.bedrockUsername());
                              return;
                           }

                           JsonObject data = node.getAsJsonObject("data");
                           String value = data.get("value").getAsString();
                           String signature = data.get("signature").getAsString();
                           byte[] bytes = (value + "\u0000" + signature).getBytes(StandardCharsets.UTF_8);
                           FloodgateSkinUploader.this.sendSkinWhenSpawned(geyser, session, bytes, 0);
                        }
                     }
                     break;
                  case LOG_MESSAGE:
                     String logMessage = node.get("message").getAsString();
                     switch (node.get("priority").getAsInt()) {
                        case -1:
                           FloodgateSkinUploader.this.logger.debug("Got a message from skin uploader: " + logMessage);
                           break;
                        case 0:
                           FloodgateSkinUploader.this.logger.info("Got a message from skin uploader: " + logMessage);
                           break;
                        case 1:
                           FloodgateSkinUploader.this.logger.error("Got a message from skin uploader: " + logMessage);
                           break;
                        default:
                           FloodgateSkinUploader.this.logger.info(logMessage);
                     }
                  case NEWS_ADDED:
               }
            } catch (Exception var11) {
               FloodgateSkinUploader.this.logger.error("Error while receiving a message", var11);
            }
         }

         @Override
         public void onClose(int code, String reason, boolean remote) {
            FloodgateSkinUploader.this.allowSubscribers = false;
            if (code == 1002) {
               boolean shouldSwitch = false;
               if (FloodgateSkinUploader.this.protocolErrorCount < 5) {
                  shouldSwitch = ++FloodgateSkinUploader.this.protocolErrorCount == 5;
               }

               if (FloodgateSkinUploader.this.protocolErrorCount >= 5 && Constants.GLOBAL_API_WS_URI_ALT != null) {
                  if (shouldSwitch) {
                     this.uri = Constants.GLOBAL_API_WS_URI_ALT;
                  } else if (++FloodgateSkinUploader.this.protocolErrorCount == 10) {
                     this.uri = Constants.GLOBAL_API_WS_URI;
                  }
               }
            }

            if (reason != null && !reason.isEmpty()) {
               try {
                  JsonObject node = JsonUtils.parseJson(reason);
                  if (node.has("info")) {
                     String info = node.get("info").getAsString();
                     FloodgateSkinUploader.this.logger.debug("Got disconnected from the skin uploader: " + info);
                  }

                  if (node.has("error")) {
                     String error = node.get("error").getAsString();
                     FloodgateSkinUploader.this.logger.info("Got disconnected from the skin uploader: " + error);
                  }
               } catch (JsonSyntaxException var6) {
               } catch (Exception var7) {
                  FloodgateSkinUploader.this.logger.error("Error while handling onClose", var7);
               }
            }

            FloodgateSkinUploader.this.reconnectLater(geyser);
         }

         @Override
         public void onError(Exception ex) {
            if (ex instanceof UnknownHostException) {
               FloodgateSkinUploader.this.logger
                  .error("Unable to resolve the skin api! This can be caused by your connection or the skin api being unreachable. " + ex.getMessage());
            } else if (!(ex instanceof ConnectException) && !(ex instanceof SSLException)) {
               FloodgateSkinUploader.this.logger.error("Got an error", ex);
            } else {
               if (FloodgateSkinUploader.this.logger.isDebug()) {
                  FloodgateSkinUploader.this.logger.error("[debug] Got an error", ex);
               }
            }
         }
      };
   }

   public void uploadSkin(GeyserSession session) {
      List<String> chainData = session.getCertChainData();
      String token = session.getToken();
      String clientData = session.getClientData().getOriginalString();
      if ((chainData != null || token != null) && clientData != null) {
         JsonObject node = new JsonObject();
         if (chainData != null) {
            JsonArray chainDataNode = new JsonArray();
            chainData.forEach(chainDataNode::add);
            node.add("chain_data", chainDataNode);
         } else {
            node.addProperty("token", token);
         }

         node.addProperty("client_data", clientData);
         String jsonString = node.toString();
         if (this.client.isOpen()) {
            this.client.send(jsonString);
         } else {
            if (this.skinQueue != null) {
               synchronized (this.skinQueue) {
                  if (this.skinQueue.size() >= 500) {
                     this.skinQueue.removeFirst();
                  }

                  this.skinQueue.addLast(jsonString);
               }
            }
         }
      }
   }

   private void sendSkinWhenSpawned(GeyserImpl geyser, GeyserSession session, byte[] bytes, int attempt) {
      if (!session.isClosed() && attempt < 10) {
         if (session.isSpawned()) {
            PluginMessageUtils.sendMessage(session, "floodgate:skin", bytes);
         } else {
            geyser.getScheduledThread().schedule(() -> this.sendSkinWhenSpawned(geyser, session, bytes, attempt + 1), 500L, TimeUnit.MILLISECONDS);
         }
      }
   }

   private void reconnectLater(GeyserImpl geyser) {
      if (!geyser.getScheduledThread().isShutdown() && !this.closed) {
         long additionalTime = (long)ThreadLocalRandom.current().nextInt(7);
         geyser.getScheduledThread().schedule(this.client::reconnect, 8L + additionalTime, TimeUnit.SECONDS);
      } else {
         this.logger.info("The skin uploader has been closed");
      }
   }

   public FloodgateSkinUploader start() {
      this.client.connect();
      return this;
   }

   public void close() {
      if (!this.closed) {
         this.closed = true;
         this.client.close();
      }
   }

   @Generated
   public int getId() {
      return this.id;
   }

   @Generated
   public String getVerifyCode() {
      return this.verifyCode;
   }

   @Generated
   public boolean isAllowSubscribers() {
      return this.allowSubscribers;
   }
}
