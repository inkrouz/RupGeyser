package org.geysermc.geyser.network.bedrock.nethernet.signaling.provider;

import com.google.gson.JsonObject;
import java.net.URI;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import org.cloudburstmc.netty.signaling.ProviderClient;

public final class WardenClaimAdapter {
   public static final String NAMESPACE = "cloud.warden.claim";
   private final Supplier<? extends CompletionStage<JsonObject>> extensions;
   private final Supplier<? extends CompletionStage<JsonObject>> readinessExtensions;
   private final Supplier<? extends CompletionStage<JsonObject>> refresh;
   private final LongSupplier now;

   public WardenClaimAdapter(ProviderClient client) {
      this(
         client::extensions,
         () -> client.readiness().thenApply(WardenClaimAdapter::extensionsFrom),
         () -> client.extensionRequest("cloud.warden.claim", "refresh", "POST", new JsonObject()),
         System::currentTimeMillis
      );
   }

   WardenClaimAdapter(
      Supplier<? extends CompletionStage<JsonObject>> extensions,
      Supplier<? extends CompletionStage<JsonObject>> readinessExtensions,
      Supplier<? extends CompletionStage<JsonObject>> refresh,
      LongSupplier now
   ) {
      this.extensions = extensions;
      this.readinessExtensions = readinessExtensions;
      this.refresh = refresh;
      this.now = now;
   }

   public CompletionStage<Optional<WardenClaimAdapter.Action>> current() {
      return this.extensions
         .get()
         .thenCompose(
            registration -> {
               Optional<WardenClaimAdapter.Action> registered = action(registration, this.now.getAsLong());
               return (CompletionStage<Optional<WardenClaimAdapter.Action>>)(registered.isPresent()
                  ? CompletableFuture.completedFuture(registered)
                  : this.readinessExtensions.get().thenApply(readiness -> action(readiness, this.now.getAsLong())));
            }
         );
   }

   public CompletionStage<Optional<WardenClaimAdapter.Action>> refresh() {
      return this.readinessExtensions
         .get()
         .thenCompose(
            metadata -> {
               Optional<JsonObject> data = data(metadata);
               return (CompletionStage<Optional<WardenClaimAdapter.Action>>)(!data.isEmpty() && available(data.get())
                  ? this.refresh.get().thenApply(response -> action(extensionsFrom(response), this.now.getAsLong()))
                  : CompletableFuture.completedFuture(Optional.empty()));
            }
         );
   }

   private static JsonObject extensionsFrom(JsonObject response) {
      return response.has("extensions") && response.get("extensions").isJsonObject() ? response.getAsJsonObject("extensions") : new JsonObject();
   }

   private static boolean available(JsonObject data) {
      return !data.has("available")
         || data.get("available").isJsonPrimitive() && data.getAsJsonPrimitive("available").isBoolean() && data.get("available").getAsBoolean();
   }

   private static Optional<JsonObject> data(JsonObject metadata) {
      try {
         JsonObject extension = metadata.getAsJsonObject("cloud.warden.claim");
         return extension != null
               && extension.get("version").isJsonPrimitive()
               && extension.getAsJsonPrimitive("version").isNumber()
               && extension.get("version").getAsString().equals("1")
               && extension.get("critical").isJsonPrimitive()
               && extension.getAsJsonPrimitive("critical").isBoolean()
               && !extension.get("critical").getAsBoolean()
            ? Optional.of(extension.getAsJsonObject("data"))
            : Optional.empty();
      } catch (RuntimeException var2) {
         return Optional.empty();
      }
   }

   static Optional<WardenClaimAdapter.Action> action(JsonObject metadata, long now) {
      return data(metadata)
         .flatMap(
            data -> {
               try {
                  if (!available(data)) {
                     return Optional.empty();
                  } else {
                     JsonObject action = data.getAsJsonObject("action");
                     if (action != null
                        && action.get("url").isJsonPrimitive()
                        && action.getAsJsonPrimitive("url").isString()
                        && action.getAsJsonPrimitive("text").isString()
                        && action.getAsJsonPrimitive("expiresAt").isNumber()
                        && action.get("expiresAt").getAsString().matches("[1-9][0-9]{0,15}")) {
                        String url = action.get("url").getAsString();
                        String text = action.get("text").getAsString();
                        long expiresAt = action.get("expiresAt").getAsLong();
                        if (expiresAt > now
                           && url.length() <= 2048
                           && !text.isBlank()
                           && text.length() <= 500
                           && !text.codePoints().anyMatch(Character::isISOControl)) {
                           URI uri = URI.create(url);
                           return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null && uri.getFragment() == null
                              ? Optional.of(new WardenClaimAdapter.Action(uri, expiresAt, text))
                              : Optional.empty();
                        } else {
                           return Optional.empty();
                        }
                     } else {
                        return Optional.empty();
                     }
                  }
               } catch (RuntimeException var9) {
                  return Optional.empty();
               }
            }
         );
   }

   public static record Action(URI url, long expiresAt, String text) {
      public String message() {
         return this.text + " " + this.url;
      }
   }
}
