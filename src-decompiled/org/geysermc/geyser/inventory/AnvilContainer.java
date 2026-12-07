package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundRenameItemPacket;

public class AnvilContainer extends Container {
   private int javaLevelCost = 0;
   private boolean useJavaLevelCost = false;
   @Nullable
   private String newName = null;
   private GeyserItemStack lastInput = GeyserItemStack.EMPTY;
   private GeyserItemStack lastMaterial = GeyserItemStack.EMPTY;
   private int lastTargetSlot = -1;

   public AnvilContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   public String checkForRename(GeyserSession session, String rename) {
      this.newName = rename;
      Component originalName = this.getInput().getComponent(DataComponentTypes.CUSTOM_NAME);
      String plainOriginalName = MessageTranslator.convertToPlainText(originalName, session.locale());
      String plainNewName = MessageTranslator.convertIncomingToPlainText(rename);
      String correctRename;
      if (!plainOriginalName.equals(plainNewName)) {
         correctRename = plainNewName;
         ServerboundRenameItemPacket renameItemPacket = new ServerboundRenameItemPacket(plainNewName);
         session.sendDownstreamGamePacket(renameItemPacket);
      } else {
         correctRename = originalName != null ? MessageTranslator.convertMessage(originalName, session.locale()) : "";
         ServerboundRenameItemPacket renameItemPacket = new ServerboundRenameItemPacket(plainOriginalName);
         session.sendDownstreamGamePacket(renameItemPacket);
      }

      this.useJavaLevelCost = false;
      return correctRename;
   }

   public GeyserItemStack getInput() {
      return this.getItem(0);
   }

   public GeyserItemStack getMaterial() {
      return this.getItem(1);
   }

   public GeyserItemStack getResult() {
      return this.getItem(2);
   }

   @Generated
   public int getJavaLevelCost() {
      return this.javaLevelCost;
   }

   @Generated
   public boolean isUseJavaLevelCost() {
      return this.useJavaLevelCost;
   }

   @Generated
   @Nullable
   public String getNewName() {
      return this.newName;
   }

   @Generated
   public GeyserItemStack getLastInput() {
      return this.lastInput;
   }

   @Generated
   public GeyserItemStack getLastMaterial() {
      return this.lastMaterial;
   }

   @Generated
   public int getLastTargetSlot() {
      return this.lastTargetSlot;
   }

   @Generated
   public void setJavaLevelCost(final int javaLevelCost) {
      this.javaLevelCost = javaLevelCost;
   }

   @Generated
   public void setUseJavaLevelCost(final boolean useJavaLevelCost) {
      this.useJavaLevelCost = useJavaLevelCost;
   }

   @Generated
   public void setNewName(@Nullable final String newName) {
      this.newName = newName;
   }

   @Generated
   public void setLastInput(final GeyserItemStack lastInput) {
      this.lastInput = lastInput;
   }

   @Generated
   public void setLastMaterial(final GeyserItemStack lastMaterial) {
      this.lastMaterial = lastMaterial;
   }

   @Generated
   public void setLastTargetSlot(final int lastTargetSlot) {
      this.lastTargetSlot = lastTargetSlot;
   }
}
