package org.geysermc.geyser.event;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.event.Event;
import org.geysermc.event.PostOrder;
import org.geysermc.event.subscribe.impl.OwnedSubscriberImpl;
import org.geysermc.geyser.api.event.EventRegistrar;
import org.geysermc.geyser.api.event.ExtensionEventSubscriber;

public final class GeyserEventSubscriber<R extends EventRegistrar, E extends Event> extends OwnedSubscriberImpl<R, E> implements ExtensionEventSubscriber<E> {
   GeyserEventSubscriber(@NonNull R owner, @NonNull Class<E> eventClass, @NonNull Consumer<E> handler, @NonNull PostOrder postOrder) {
      super(owner, eventClass, handler, postOrder);
   }

   <H> GeyserEventSubscriber(
      @NonNull R owner,
      @NonNull Class<E> eventClass,
      @NonNull PostOrder postOrder,
      boolean ignoreCancelled,
      @NonNull H handlerInstance,
      @NonNull BiConsumer<H, E> handler
   ) {
      super(owner, eventClass, postOrder, ignoreCancelled, handlerInstance, handler);
   }
}
