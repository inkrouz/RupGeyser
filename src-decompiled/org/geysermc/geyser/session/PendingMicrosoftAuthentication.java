package org.geysermc.geyser.session;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import lombok.Generated;
import net.lenni0451.commons.httpclient.HttpClient;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;
import net.raphimc.minecraftauth.msa.model.MsaApplicationConfig;
import net.raphimc.minecraftauth.msa.model.MsaDeviceCode;
import net.raphimc.minecraftauth.msa.model.MsaToken;
import net.raphimc.minecraftauth.msa.service.impl.DeviceCodeMsaAuthService;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;

public class PendingMicrosoftAuthentication {
   public static final HttpClient AUTH_CLIENT = MinecraftAuth.createHttpClient();
   private boolean storeServerInformation = false;
   private final LoadingCache<String, PendingMicrosoftAuthentication.AuthenticationTask> authentications;

   public PendingMicrosoftAuthentication(int timeoutSeconds) {
      this.authentications = CacheBuilder.newBuilder()
         .build(
            new CacheLoader<String, PendingMicrosoftAuthentication.AuthenticationTask>() {
               public PendingMicrosoftAuthentication.AuthenticationTask load(@NonNull String userKey) {
                  return (PendingMicrosoftAuthentication.AuthenticationTask)(PendingMicrosoftAuthentication.this.storeServerInformation
                     ? PendingMicrosoftAuthentication.this.new ProxyAuthenticationTask(userKey, timeoutSeconds)
                     : PendingMicrosoftAuthentication.this.new AuthenticationTask(userKey, timeoutSeconds));
               }
            }
         );
   }

   public PendingMicrosoftAuthentication.AuthenticationTask getTask(@NonNull String userKey) {
      return (PendingMicrosoftAuthentication.AuthenticationTask)this.authentications.getIfPresent(userKey);
   }

   public PendingMicrosoftAuthentication.AuthenticationTask getOrCreateTask(@NonNull String userKey) {
      try {
         return (PendingMicrosoftAuthentication.AuthenticationTask)this.authentications.get(userKey);
      } catch (ExecutionException var3) {
         throw var3;
      }
   }

   public void setStoreServerInformation() {
      this.storeServerInformation = true;
   }

   public class AuthenticationTask {
      private static final Executor DELAYED_BY_ONE_SECOND = CompletableFuture.delayedExecutor(1L, TimeUnit.SECONDS);
      private final String userKey;
      private final int timeoutSec;
      private CompletableFuture<JavaAuthManager> authentication;

      private AuthenticationTask(String userKey, int timeoutSec) {
         this.userKey = userKey;
         this.timeoutSec = timeoutSec;
      }

      public void resetRunningFlow() {
         if (this.authentication != null) {
            this.authentication.cancel(true);
         }
      }

      public void cleanup() {
         GeyserLogger logger = GeyserImpl.getInstance().getLogger();
         if (logger.isDebug()) {
            logger.debug("Cleaning up authentication task for " + this.userKey);
         }

         PendingMicrosoftAuthentication.this.authentications.invalidate(this.userKey);
      }

      public CompletableFuture<JavaAuthManager> performLoginAttempt(boolean offlineAccess, Consumer<MsaDeviceCode> deviceCodeConsumer) {
         MsaApplicationConfig applicationConfig = GeyserImpl.OAUTH_CONFIG
            .withScope(offlineAccess ? "XboxLive.signin XboxLive.offline_access" : "XboxLive.signin");
         DeviceCodeMsaAuthService authService = new DeviceCodeMsaAuthService(
            PendingMicrosoftAuthentication.AUTH_CLIENT, applicationConfig, deviceCodeConsumer, this.timeoutSec * 1000
         );
         return this.authentication = CompletableFuture.<JavaAuthManager>supplyAsync(
               () -> {
                  try {
                     MsaToken msaToken = authService.acquireToken();
                     JavaAuthManager authManager = JavaAuthManager.create(PendingMicrosoftAuthentication.AUTH_CLIENT)
                        .msaApplicationConfig(applicationConfig)
                        .login(msaToken);
                     authManager.getMinecraftToken().refresh();
                     authManager.getMinecraftProfile().refresh();
                     return authManager;
                  } catch (Exception var4x) {
                     throw new CompletionException(var4x);
                  }
               },
               DELAYED_BY_ONE_SECOND
            )
            .whenComplete((r, ex) -> CompletableFuture.delayedExecutor((long)this.timeoutSec, TimeUnit.SECONDS).execute(this::cleanup));
      }

      @Override
      public String toString() {
         return this.getClass().getSimpleName() + "{userKey='" + this.userKey + "'}";
      }

      @Generated
      public CompletableFuture<JavaAuthManager> getAuthentication() {
         return this.authentication;
      }
   }

   public final class ProxyAuthenticationTask extends PendingMicrosoftAuthentication.AuthenticationTask {
      private String server;
      private int port;

      private ProxyAuthenticationTask(String userKey, int timeoutSec) {
         super(userKey, timeoutSec);
      }

      @Generated
      public String getServer() {
         return this.server;
      }

      @Generated
      public int getPort() {
         return this.port;
      }

      @Generated
      public void setServer(final String server) {
         this.server = server;
      }

      @Generated
      public void setPort(final int port) {
         this.port = port;
      }
   }
}
