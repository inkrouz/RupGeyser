package org.geysermc.geyser.util.metrics;

import org.geysermc.geyser.GeyserImpl;

public final class ProvidedMetricsPlatform implements MetricsPlatform {
   @Override
   public boolean enabled() {
      return GeyserImpl.getInstance().config().enableMetrics();
   }

   @Override
   public String serverUuid() {
      return GeyserImpl.getInstance().config().metricsUuid().toString();
   }

   @Override
   public boolean logFailedRequests() {
      return GeyserImpl.getInstance().config().debugMode();
   }

   @Override
   public boolean logSentData() {
      return GeyserImpl.getInstance().config().debugMode();
   }

   @Override
   public boolean logResponseStatusText() {
      return GeyserImpl.getInstance().config().debugMode();
   }
}
