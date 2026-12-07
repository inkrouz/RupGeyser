package org.geysermc.geyser.network.bedrock.nethernet.signaling.provider;

import com.google.gson.JsonObject;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntPredicate;
import org.cloudburstmc.netty.signaling.admission.AdmissionPrincipal;
import org.cloudburstmc.protocol.bedrock.netty.BedrockPacketWrapper;
import org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestNetworkSettingsPacket;

public final class GameOutcomeReporter {
   public static final String HANDLER_NAME = "nethernet-game-outcome";
   private static final AttributeKey<GameOutcomeReporter.State> STATE = AttributeKey.valueOf(GameOutcomeReporter.class, "state");
   private final ArrayBlockingQueue<JsonObject> events = new ArrayBlockingQueue<>(256);
   private final AtomicLong dropped = new AtomicLong();
   private volatile boolean closed;

   public ChannelDuplexHandler observer(IntPredicate supportedProtocol) {
      return new ChannelDuplexHandler() {
         public void channelRead(ChannelHandlerContext ctx, Object message) throws Exception {
            if (message instanceof BedrockPacketWrapper wrapper
               && GameOutcomeReporter.primary(wrapper)
               && wrapper.getPacket() instanceof RequestNetworkSettingsPacket settings) {
               GameOutcomeReporter.State state = GameOutcomeReporter.state(ctx.channel());
               if (state != null) {
                  synchronized (state) {
                     state.unsupportedVersion = !supportedProtocol.test(settings.getProtocolVersion());
                  }
               }
            }

            ctx.fireChannelRead(message);
         }

         public void write(ChannelHandlerContext ctx, Object message, ChannelPromise promise) throws Exception {
            if (message instanceof BedrockPacketWrapper wrapper && GameOutcomeReporter.primary(wrapper) && wrapper.getPacket() instanceof DisconnectPacket) {
               GameOutcomeReporter.this.report(ctx.channel(), false);
            }

            ctx.write(message, promise);
         }
      };
   }

   private static boolean primary(BedrockPacketWrapper wrapper) {
      return wrapper.getSenderSubClientId() == 0 && wrapper.getTargetSubClientId() == 0;
   }

   private static GameOutcomeReporter.State state(Channel channel) {
      if (channel.attr(AdmissionPrincipal.KEY).get() == null) {
         return null;
      } else {
         Attribute<GameOutcomeReporter.State> attribute = channel.attr(STATE);
         GameOutcomeReporter.State state = (GameOutcomeReporter.State)attribute.get();
         if (state != null) {
            return state;
         } else {
            GameOutcomeReporter.State created = new GameOutcomeReporter.State();
            GameOutcomeReporter.State previous = (GameOutcomeReporter.State)attribute.setIfAbsent(created);
            return previous == null ? created : previous;
         }
      }
   }

   public void joined(Channel channel) {
      this.report(channel, true);
   }

   private void report(Channel channel, boolean joined) {
      if (!this.closed) {
         GameOutcomeReporter.State state = state(channel);
         if (state != null) {
            synchronized (state) {
               if (!state.reported) {
                  state.reported = true;
                  JsonObject event = new JsonObject();
                  event.addProperty("ticketId", ((AdmissionPrincipal)channel.attr(AdmissionPrincipal.KEY).get()).ticketId());
                  event.addProperty("stage", joined ? "ticket.game_joined" : "ticket.game_rejected");
                  event.addProperty("occurredAt", Instant.now().toString());
                  event.addProperty("reason", joined ? "play_ready" : (state.unsupportedVersion ? "unsupported_version" : "server_rejected"));
                  if (!this.events.offer(event)) {
                     this.dropped.incrementAndGet();
                  }
               }
            }
         }
      }
   }

   public void drainTo(List<JsonObject> batch, int maximum) {
      this.events.drainTo(batch, maximum);
   }

   public long droppedEvents() {
      return this.dropped.get();
   }

   public void close() {
      this.closed = true;
      this.events.clear();
   }

   private static final class State {
      boolean unsupportedVersion;
      boolean reported;
   }
}
