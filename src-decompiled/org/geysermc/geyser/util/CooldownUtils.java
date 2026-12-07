package org.geysermc.geyser.util;

import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTitlePacket.Type;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;

public class CooldownUtils {
   public static void setCooldownHitTime(GeyserSession session) {
      if (session.getPreferencesCache().getCooldownPreference() != CooldownUtils.CooldownType.DISABLED) {
         if (session.getAttackSpeed() != 0.0 && !(session.getAttackSpeed() > 20.0)) {
            session.setLastHitTime(System.currentTimeMillis());
         }
      }
   }

   public static void tickCooldown(GeyserSession session) {
      if (!session.getGameMode().equals(GameMode.SPECTATOR)) {
         CooldownUtils.CooldownType sessionPreference = session.getPreferencesCache().getCooldownPreference();
         if (sessionPreference != CooldownUtils.CooldownType.DISABLED) {
            if (session.getAttackSpeed() != 0.0 && !(session.getAttackSpeed() > 20.0)) {
               long time = System.currentTimeMillis() - session.getLastHitTime();
               double tickrateMultiplier = Math.max((double)(session.getMillisecondsPerTick() / 50.0F), 1.0);
               double cooldown = MathUtils.restrain((double)time * session.getAttackSpeed() / (tickrateMultiplier * 1000.0), 1.0);
               if (cooldown < 1.0) {
                  sendCooldown(session, sessionPreference, cooldown);
               } else if (session.isNeedAttackCooldownClear()) {
                  clearCooldown(session);
               }
            } else {
               clearCooldown(session);
            }
         }
      }
   }

   public static void sendCooldown(GeyserSession session, CooldownUtils.CooldownType sessionPreference, double cooldown) {
      if (session.integratedPackActive()) {
         String value = (sessionPreference == CooldownUtils.CooldownType.CROSSHAIR ? "crs" : "htb") + ":" + Math.round(cooldown * 16.0);
         session.sendJsonUIData("cooldown", value);
      } else {
         if (!session.getWorldCache().isTitleTimesIncorrect()) {
            SetTitlePacket titlePacket = new SetTitlePacket();
            titlePacket.setType(Type.TIMES);
            titlePacket.setStayTime(1000);
            titlePacket.setText("");
            titlePacket.setXuid("");
            titlePacket.setPlatformOnlineId("");
            session.sendUpstreamPacket(titlePacket);
            session.getWorldCache().markTitleTimesAsIncorrect();
         }

         if (sessionPreference == CooldownUtils.CooldownType.CROSSHAIR) {
            SetTitlePacket titlePacket = new SetTitlePacket();
            titlePacket.setType(Type.TITLE);
            titlePacket.setText(" ");
            titlePacket.setXuid("");
            titlePacket.setPlatformOnlineId("");
            session.sendUpstreamPacket(titlePacket);
         }

         SetTitlePacket titlePacket = new SetTitlePacket();
         if (sessionPreference == CooldownUtils.CooldownType.HOTBAR) {
            titlePacket.setType(Type.ACTIONBAR);
         } else {
            titlePacket.setType(Type.SUBTITLE);
         }

         titlePacket.setText(getTitle(cooldown));
         titlePacket.setXuid("");
         titlePacket.setPlatformOnlineId("");
         session.sendUpstreamPacket(titlePacket);
      }

      session.setNeedAttackCooldownClear(true);
   }

   public static void clearCooldown(GeyserSession session) {
      if (session.integratedPackActive()) {
         session.sendJsonUIData("cooldown", "non");
      } else {
         SetTitlePacket removeTitlePacket = new SetTitlePacket();
         removeTitlePacket.setType(Type.CLEAR);
         removeTitlePacket.setText(" ");
         removeTitlePacket.setXuid("");
         removeTitlePacket.setPlatformOnlineId("");
         session.sendUpstreamPacket(removeTitlePacket);
      }

      session.setNeedAttackCooldownClear(false);
   }

   public static String getTitle(double cooldown) {
      int darkGrey = (int)Math.floor(10.0 * cooldown);
      int grey = 10 - darkGrey;

      StringBuilder builder;
      for (builder = new StringBuilder("§8"); darkGrey > 0; darkGrey--) {
         builder.append("˙");
      }

      builder.append("§7");

      while (grey > 0) {
         builder.append("˙");
         grey--;
      }

      return builder.toString();
   }

   public static enum CooldownType {
      CROSSHAIR,
      HOTBAR,
      DISABLED;

      public static final CooldownUtils.CooldownType[] VALUES = values();
   }
}
