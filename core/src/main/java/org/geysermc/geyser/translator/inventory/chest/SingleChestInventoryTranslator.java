/*
 * Copyright (c) 2019-2022 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.translator.inventory.chest;

import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.Generic9X3Container;
import org.geysermc.geyser.inventory.Inventory;
import org.geysermc.geyser.inventory.holder.BlockInventoryHolder;
import org.geysermc.geyser.inventory.holder.InventoryHolder;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.ChestType;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.ChestBlock;
import org.geysermc.geyser.level.physics.Axis;
import org.geysermc.geyser.level.physics.Direction;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.InventoryEntityHolder;

public class SingleChestInventoryTranslator extends ChestInventoryTranslator<Generic9X3Container> {
    private final BlockInventoryHolder holder;

    public SingleChestInventoryTranslator(int size) {
        super(size, 27);
        this.holder = new BlockInventoryHolder(Blocks.CHEST.defaultBlockState().withValue(Properties.CHEST_TYPE, ChestType.SINGLE),
            ChestBlock.class, ContainerType.CONTAINER, Blocks.ENDER_CHEST, Blocks.BARREL) {
            @Override
            protected boolean isValidBlock(GeyserSession session, Vector3i position, BlockState blockState) {
                if (blockState.is(Blocks.ENDER_CHEST) || blockState.is(Blocks.BARREL)) {
                    // Can't have double ender chests or barrels
                    return true;
                }

                if (!super.isValidBlock(session, position, blockState)) {
                    return false;
                } else if (blockState.getValue(Properties.CHEST_TYPE) != ChestType.SINGLE) {
                    // Add provision to ensure this isn't a double chest
                    return false;
                } else if (!GameProtocol.is1_21_110orHigher(session.protocolVersion())) {
                    return true;
                } else {
                    // On 1.21.110 and above the client likes to merge single chests next to each other, even when we
                    // tell the client not to
                    // So, check for chests left and right of this chest. If there is a chest facing the same way,
                    // there is a chance the client has merged them, and we can't use this block
                    Direction facing = blockState.getValue(Properties.HORIZONTAL_FACING);
                    Vector3i left = position.add((facing.getAxis() == Axis.X ? Direction.SOUTH : Direction.WEST).getUnitVector());
                    Vector3i right = position.add((facing.getAxis() == Axis.X ? Direction.NORTH : Direction.EAST).getUnitVector());

                    BlockState leftState = BlockState.of(GeyserImpl.getInstance().getWorldManager().getBlockAt(session, left));
                    BlockState rightState = BlockState.of(GeyserImpl.getInstance().getWorldManager().getBlockAt(session, right));

                    return (!leftState.is(blockState.block()) || leftState.getValue(Properties.HORIZONTAL_FACING) != facing)
                        && (!rightState.is(blockState.block()) || rightState.getValue(Properties.HORIZONTAL_FACING) != facing);
                }
            }
        };
    }

    @Override
    public boolean canReuseInventory(GeyserSession session, @NonNull Inventory newInventory, @NonNull Inventory oldInventory) {
        if (oldInventory.getHolderId() != -1 || newInventory.getHolderId() != -1) {
            return false;
        }
        return super.canReuseInventory(session, newInventory, oldInventory);
    }

    @Override
    public boolean prepareInventory(GeyserSession session, Generic9X3Container container) {
        if (!InventoryEntityHolder.isMarked(container.getTitle())) {
            // обычный путь Geyser: настоящий блок (сундук, бочка, эндер-сундук) или фейк-блок под игроком
            return holder.prepareInventory(session, container);
        }

        // только окна с маркером: невидимая сущность, привязанная к игроку
        long eid = InventoryEntityHolder.spawn(session, container.getTitle(), this.size);
        container.setHolderId(eid);
        container.setHolderPosition(InventoryEntityHolder.isolatedPosition(session));
        return true;
    }

    @Override
    public void openInventory(GeyserSession session, Generic9X3Container container) {
        holder.openInventory(session, container);
    }

    @Override
    public void closeInventory(GeyserSession session, Generic9X3Container container, boolean force) {
        if (container.getHolderId() != -1) {
            if (container.isDisplayed()) {
                org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket packet = new org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket();
                packet.setId((byte) container.getBedrockId());
                packet.setServerInitiated(true);
                packet.setType(ContainerType.CONTAINER);
                session.sendUpstreamPacket(packet);
            }
            InventoryEntityHolder.remove(session, container.getHolderId());
            container.setHolderId(-1);
            return;
        }
        holder.closeInventory(session, container, ContainerType.CONTAINER);
    }

    @Override
    public Generic9X3Container createInventory(GeyserSession session, String name, int windowId, org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType containerType) {
        return new Generic9X3Container(session, name, windowId, this.size, containerType);
    }

    @Override
    protected ContainerSlotType slotType(Generic9X3Container generic9X3Container) {
        if (generic9X3Container.isBarrel()) {
            return ContainerSlotType.BARREL;
        }
        return super.slotType(generic9X3Container);
    }
}
