package org.geysermc.geyser.util;

import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.function.BiConsumer;
import javax.crypto.SecretKey;
import net.raphimc.minecraftauth.msa.model.MsaDeviceCode;
import org.cloudburstmc.netty.util.nethernet.TransportIdentityBinding;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.packet.LoginPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerToClientHandshakePacket;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult.IdentityData;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.response.SimpleFormResponse;
import org.geysermc.cumulus.response.result.FormResponseResult;
import org.geysermc.cumulus.response.result.ValidFormResponseResult;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.network.bedrock.CodecProcessor;
import org.geysermc.geyser.network.bedrock.nethernet.NetherNetPeer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.auth.AuthData;
import org.geysermc.geyser.session.auth.BedrockClientData;
import org.geysermc.geyser.text.GeyserLocale;

public class LoginEncryptionUtils {
   private static boolean HAS_SENT_ENCRYPTION_MESSAGE = false;

   public static void encryptPlayerConnection(GeyserSession session, LoginPacket loginPacket) {
      encryptConnectionWithCert(session, loginPacket.getAuthPayload(), loginPacket.getClientJwt());
   }

   private static void encryptConnectionWithCert(GeyserSession session, AuthPayload authPayload, String jwt) {
      try {
         GeyserImpl geyser = session.getGeyser();
         if (authPayload.getAuthType() == AuthType.GUEST) {
            session.disconnect(GeyserLocale.getLocaleStringLog("geyser.network.remote.invalid_xbox_account"));
         } else {
            ChainValidationResult result = EncryptionUtils.validatePayload(authPayload);
            geyser.getLogger().debug("Is player data signed? %s", result.signed());
            if (!result.signed() && session.getGeyser().config().advanced().bedrock().validateBedrockLogin()) {
               session.disconnect(GeyserLocale.getLocaleStringLog("geyser.network.remote.invalid_xbox_account"));
            } else {
               Long rawIssuedAt = (Long)result.rawIdentityClaims().get("iat");
               long issuedAt = rawIssuedAt != null ? rawIssuedAt : -1L;
               if (authPayload instanceof TokenPayload tokenPayload) {
                  session.setToken(tokenPayload.getToken());
               } else if (authPayload instanceof CertificateChainPayload certificateChainPayload) {
                  session.setCertChainData(certificateChainPayload.getChain());
               } else {
                  GeyserImpl.getInstance().getLogger().warning("Unknown auth payload! Skin uploading will not work");
               }

               PublicKey identityPublicKey = result.identityClaims().parsedIdentityPublicKey();
               byte[] clientDataPayload = EncryptionUtils.verifyClientData(jwt, identityPublicKey);
               if (clientDataPayload == null) {
                  throw new IllegalStateException("Client data isn't signed by the given chain data");
               } else {
                  BedrockClientData data = JsonUtils.fromJson(clientDataPayload, BedrockClientData.class);
                  data.setOriginalString(jwt);
                  session.setClientData(data);
                  if (geyser.config().advanced().bedrock().useWaterdogpeForwarding()
                     || !(session.getUpstream().getSession().getPeer() instanceof NetherNetPeer)
                     || !refusedByBinding(
                        geyser, session, TransportIdentityBinding.mismatch(session.getUpstream().getSession().getPeer().getChannel(), identityPublicKey)
                     )) {
                     IdentityData extraData = result.identityClaims().extraData;
                     String xuid = extraData.xuid;
                     if (geyser.config().advanced().bedrock().useWaterdogpeForwarding()) {
                        String waterdogIp = data.getWaterdogIp();
                        String waterdogXuid = data.getWaterdogXuid();
                        if (waterdogXuid == null || waterdogXuid.isBlank() || waterdogIp == null || waterdogIp.isBlank()) {
                           session.disconnect("Did not receive IP and xuid forwarded from the proxy!");
                           return;
                        }

                        xuid = waterdogXuid;
                        session.getUpstream().setInetAddress(new InetSocketAddress(waterdogIp, 0));
                        if (refusedByBinding(
                           geyser, session, TransportIdentityBinding.acceptForwardedIdentity(session.getUpstream().getSession().getPeer().getChannel())
                        )) {
                           return;
                        }
                     }

                     session.setAuthData(new AuthData(extraData.displayName, extraData.identity, xuid, issuedAt, extraData.minecraftId));
                     CodecProcessor.updateCodec(session.getUpstream(), data.getGameVersion());

                     try {
                        startEncryptionHandshake(session, identityPublicKey);
                     } catch (Throwable var15) {
                        if (geyser.config().debugMode()) {
                           var15.printStackTrace();
                        }

                        sendEncryptionFailedMessage(geyser);
                     }
                  }
               }
            }
         }
      } catch (Exception var16) {
         session.disconnect("disconnectionScreen.internalError.cantConnect");
         throw new RuntimeException("Unable to complete login", var16);
      }
   }

   private static void startEncryptionHandshake(GeyserSession session, PublicKey key) throws Exception {
      if (!(session.getUpstream().getSession().getPeer() instanceof NetherNetPeer)) {
         KeyPair serverKeyPair = EncryptionUtils.createKeyPair();
         byte[] token = EncryptionUtils.generateRandomToken();
         ServerToClientHandshakePacket packet = new ServerToClientHandshakePacket();
         packet.setJwt(EncryptionUtils.createHandshakeJwt(serverKeyPair, token));
         session.sendUpstreamPacketImmediately(packet);
         SecretKey encryptionKey = EncryptionUtils.getSecretKey(serverKeyPair.getPrivate(), key, token);
         session.getUpstream().getSession().enableEncryption(encryptionKey);
      }
   }

   private static boolean refusedByBinding(GeyserImpl geyser, GeyserSession session, String refusal) {
      if (refusal == null) {
         return false;
      } else {
         geyser.getLogger().info("Refused a login from " + session.getSocketAddress() + ", " + refusal);
         session.disconnect(GeyserLocale.getLocaleStringLog("geyser.network.remote.invalid_xbox_account"));
         return true;
      }
   }

   private static void sendEncryptionFailedMessage(GeyserImpl geyser) {
      if (!HAS_SENT_ENCRYPTION_MESSAGE) {
         geyser.getLogger().warning(GeyserLocale.getLocaleStringLog("geyser.network.encryption.line_1"));
         geyser.getLogger().warning(GeyserLocale.getLocaleStringLog("geyser.network.encryption.line_2", "https://geysermc.org/supported_java"));
         HAS_SENT_ENCRYPTION_MESSAGE = true;
      }
   }

   public static void buildAndShowLoginWindow(GeyserSession session) {
      if (!session.isLoggedIn()) {
         session.resetTimeParameters();
         session.sendForm(
            SimpleForm.builder()
               .translator(GeyserLocale::getPlayerLocaleString, session.locale())
               .title("geyser.auth.login.form.notice.title")
               .content("geyser.auth.login.form.notice.desc")
               .button("geyser.auth.login.form.notice.btn_login.microsoft")
               .button("geyser.auth.login.form.notice.btn_disconnect")
               .closedOrInvalidResultHandler(() -> buildAndShowLoginWindow(session))
               .validResultHandler(response -> {
                  if (response.clickedButtonId() == 0) {
                     session.authenticateWithMicrosoftCode();
                  } else {
                     session.disconnect(GeyserLocale.getPlayerLocaleString("geyser.auth.login.form.disconnect", session.locale()));
                  }
               })
         );
      }
   }

   public static void buildAndShowConsentWindow(GeyserSession session) {
      String locale = session.locale();
      session.sendForm(
         SimpleForm.builder()
            .translator(LoginEncryptionUtils::translate, locale)
            .title("%gui.signIn")
            .content("geyser.auth.login.save_token.warning\n\ngeyser.auth.login.save_token.proceed")
            .button("%gui.ok")
            .button("%gui.decline")
            .resultHandler(authenticateOrKickHandler(session))
      );
   }

   public static void buildAndShowTokenExpiredWindow(GeyserSession session) {
      String locale = session.locale();
      session.sendForm(
         SimpleForm.builder()
            .translator(LoginEncryptionUtils::translate, locale)
            .title("geyser.auth.login.form.expired")
            .content("geyser.auth.login.save_token.expired\n\ngeyser.auth.login.save_token.proceed")
            .button("%gui.ok")
            .resultHandler(authenticateOrKickHandler(session))
      );
   }

   private static BiConsumer<SimpleForm, FormResponseResult<SimpleFormResponse>> authenticateOrKickHandler(GeyserSession session) {
      return (form, genericResult) -> {
         if (genericResult instanceof ValidFormResponseResult<SimpleFormResponse> result && result.response().clickedButtonId() == 0) {
            session.authenticateWithMicrosoftCode(true);
            return;
         }

         session.disconnect("%disconnect.quitting");
      };
   }

   public static void buildAndShowMicrosoftCodeWindow(GeyserSession session, MsaDeviceCode msCode) {
      String locale = session.locale();
      StringBuilder message = new StringBuilder("%xbox.signin.website\n")
         .append("§b")
         .append("%xbox.signin.url")
         .append("§r")
         .append("\n%xbox.signin.enterCode\n")
         .append("§a")
         .append(msCode.getUserCode());
      int timeout = session.getGeyser().config().pendingAuthenticationTimeout();
      if (timeout != 0) {
         message.append("\n\n").append("§r").append(GeyserLocale.getPlayerLocaleString("geyser.auth.login.timeout", session.locale(), String.valueOf(timeout)));
      }

      session.sendForm(
         ModalForm.builder()
            .title("%xbox.signin")
            .content(message.toString())
            .button1("%gui.done")
            .button2("%menu.disconnect")
            .closedOrInvalidResultHandler(() -> buildAndShowLoginWindow(session))
            .validResultHandler(response -> {
               if (response.clickedButtonId() == 1) {
                  session.disconnect(GeyserLocale.getPlayerLocaleString("geyser.auth.login.form.disconnect", locale));
               }
            })
      );
   }

   private static String translate(String key, String locale) {
      StringBuilder newValue = new StringBuilder();
      int previousIndex = 0;

      while (previousIndex < key.length()) {
         int nextIndex = key.indexOf(10, previousIndex);
         int endIndex = nextIndex == -1 ? key.length() : nextIndex;
         if (endIndex - previousIndex > 1) {
            String substring = key.substring(previousIndex, endIndex);
            if (key.charAt(previousIndex) != '%') {
               newValue.append(GeyserLocale.getPlayerLocaleString(substring, locale));
            } else {
               newValue.append(substring);
            }
         }

         newValue.append('\n');
         previousIndex = endIndex + 1;
      }

      return newValue.toString();
   }
}
