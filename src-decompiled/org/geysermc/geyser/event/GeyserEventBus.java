package org.geysermc.geyser.event;

import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.event.Event;
import org.geysermc.event.FireResult;
import org.geysermc.event.PostOrder;
import org.geysermc.event.bus.impl.OwnedEventBusImpl;
import org.geysermc.event.subscribe.OwnedSubscriber;
import org.geysermc.event.subscribe.Subscribe;
import org.geysermc.geyser.api.event.EventBus;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.EventSubscriber;
import org.geysermc.geyser.session.GeyserSession;

public final class GeyserEventBus
   extends OwnedEventBusImpl<EventRegistrar, Event, EventSubscriber<EventRegistrar, ? extends Event>>
   implements EventBus<EventRegistrar> {
   protected <L, T extends Event, B extends OwnedSubscriber<EventRegistrar, T>> B makeSubscription(
      @NonNull EventRegistrar owner, @NonNull Class<T> eventClass, @NonNull Subscribe subscribe, @NonNull L listener, @NonNull BiConsumer<L, T> handler
   ) {
      return (B)(new GeyserEventSubscriber<EventRegistrar, T>(owner, eventClass, subscribe.postOrder(), subscribe.ignoreCancelled(), listener, handler));
   }

   protected <T extends Event, B extends OwnedSubscriber<EventRegistrar, T>> B makeSubscription(
      @NonNull EventRegistrar owner, @NonNull Class<T> eventClass, @NonNull Consumer<T> handler, @NonNull PostOrder postOrder
   ) {
      return (B)(new GeyserEventSubscriber<EventRegistrar, T>(owner, eventClass, handler, postOrder));
   }

   @NonNull
   @Override
   public <T extends Event> Set<? extends EventSubscriber<EventRegistrar, T>> subscribers(@NonNull Class<T> eventClass) {
      return castGenericSet(super.subscribers(eventClass));
   }

   public void fireEventElseKick(@NonNull Event event, GeyserSession session) {
      FireResult result = this.fire(event);
      if (!result.success()) {
         session.disconnect("Internal server error occurred! Please contact a server administrator.");
      }
   }
}
