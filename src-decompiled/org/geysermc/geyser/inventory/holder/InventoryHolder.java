package org.geysermc.geyser.inventory.holder;

import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.geysermc.geyser.inventory.Container;
import org.geysermc.geyser.session.GeyserSession;

public abstract class InventoryHolder {
   public abstract boolean canReuseContainer(GeyserSession session, Container container, Container oldInventory);

   public abstract boolean prepareInventory(GeyserSession session, Container container);

   public abstract void openInventory(GeyserSession session, Container container);

   public abstract void closeInventory(GeyserSession session, Container container, ContainerType containerType);
}
