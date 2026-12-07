package org.geysermc.geyser.item.custom.impl;

import org.geysermc.geyser.api.item.custom.v2.component.java.JavaPiercingWeapon;

public record JavaPiercingWeaponImpl() implements JavaPiercingWeapon {
   public static final JavaPiercingWeapon INSTANCE = new JavaPiercingWeaponImpl();
}
