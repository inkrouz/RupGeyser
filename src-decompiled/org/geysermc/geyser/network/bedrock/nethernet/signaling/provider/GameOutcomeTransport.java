package org.geysermc.geyser.network.bedrock.nethernet.signaling.provider;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import org.cloudburstmc.netty.signaling.ProviderTransport;
import org.cloudburstmc.netty.signaling.ProviderTransport.ApplyResult;
import org.cloudburstmc.netty.signaling.ProviderTransport.TicketKey;

public final class GameOutcomeTransport implements ProviderTransport {
   private final ProviderTransport delegate;
   private final GameOutcomeReporter outcomes;

   public GameOutcomeTransport(ProviderTransport delegate, GameOutcomeReporter outcomes) {
      this.delegate = delegate;
      this.outcomes = outcomes;
   }

   @Override
   public CompletionStage<JsonObject> hostProfile() {
      return this.delegate.hostProfile();
   }

   @Override
   public CompletionStage<Void> installTicketKeys(List<TicketKey> keys) {
      return this.delegate.installTicketKeys(keys);
   }

   @Override
   public CompletionStage<ApplyResult> applyState(String state) {
      return this.delegate.applyState(state);
   }

   @Override
   public boolean supportsGameOutcomes() {
      return true;
   }

   @Override
   public List<JsonObject> pollEvents() {
      List<JsonObject> batch = new ArrayList<>(this.delegate.pollEvents());
      this.outcomes.drainTo(batch, Math.max(0, 100 - batch.size()));
      return batch;
   }

   @Override
   public CompletionStage<Void> drain() {
      return this.delegate.drain();
   }

   @Override
   public CompletionStage<Void> close() {
      this.outcomes.close();
      return this.delegate.close();
   }
}
