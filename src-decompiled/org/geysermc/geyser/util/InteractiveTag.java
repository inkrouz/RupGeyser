package org.geysermc.geyser.util;

import java.util.Locale;
import lombok.Generated;

public enum InteractiveTag {
   NONE((Void)null),
   IGNITE_CREEPER("creeper"),
   EDIT,
   LEAVE_BOAT("exit.boat"),
   FEED,
   FISH("fishing"),
   MILK,
   MOOSHROOM_SHEAR("mooshear"),
   MOOSHROOM_MILK_STEW("moostew"),
   BOARD_BOAT("ride.boat"),
   RIDE_MINECART("ride.minecart"),
   RIDE_HORSE("ride.horse"),
   RIDE_STRIDER("ride.strider"),
   SHEAR,
   SIT,
   STAND,
   TALK,
   TAME,
   DYE,
   CURE,
   OPEN_CONTAINER("opencontainer"),
   CREATE_MAP("createMap"),
   TAKE_PICTURE("takepicture"),
   SADDLE,
   REMOVE_SADDLE("removesaddle"),
   MOUNT,
   BOOST,
   WRITE,
   LEASH,
   REMOVE_LEASH("unleash"),
   NAME,
   ATTACH_CHEST("attachchest"),
   TRADE,
   POSE_ARMOR_STAND("armorstand.pose"),
   EQUIP_ARMOR_STAND("armorstand.equip"),
   READ,
   WAKE_VILLAGER("wakevillager"),
   BARTER,
   GIVE_ITEM_TO_ALLAY("allay"),
   EQUIP_WOLF_ARMOR("equipwolfarmor"),
   REMOVE_WOLF_ARMOR("removewolfarmor"),
   REPAIR_WOLF_ARMOR("repairwolfarmor"),
   EQUIP_HARNESS("equipharness"),
   REMOVE_HARNESS("removeharness"),
   SCRAPE,
   WAX_ON,
   WAX_OFF,
   DROP_ITEM,
   EQUIP_NAUTILUS_ARMOR("equipnautilusarmor"),
   REMOVE_NAUTILUS_ARMOR("removenautilusarmor");

   private final String value;

   private InteractiveTag(Void isNone) {
      this.value = "";
   }

   private InteractiveTag(String value) {
      this.value = "action.interact." + value;
   }

   private InteractiveTag() {
      this.value = "action.interact." + this.name().toLowerCase(Locale.ROOT);
   }

   @Generated
   public String getValue() {
      return this.value;
   }
}
