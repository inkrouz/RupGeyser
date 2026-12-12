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

package org.geysermc.geyser.item.type;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.item.CustomItemTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.PotionContents;

public class PotionItem extends Item {
    public PotionItem(String javaIdentifier, Builder builder) {
        super(javaIdentifier, builder);
    }

    @Override
    public ItemData.Builder translateToBedrock(GeyserSession session, int count, DataComponents components, ItemMapping mapping, ItemMappings mappings) {
        if (components == null) return super.translateToBedrock(session, count, components, mapping, mappings);
        ItemDefinition mixed = mappings.getPotionVariantByKey(org.geysermc.geyser.rupgeyser.PotionVariants.mixKey(
                components.get(DataComponentTypes.CUSTOM_MODEL_DATA)));
        if (mixed != null && this.javaKey().value().equals("potion")) {
            return ItemData.builder().definition(mixed).count(Math.min(count, BEDROCK_MAX_STACK_SIZE));
        }
        PotionContents potionContents = components.get(DataComponentTypes.POTION_CONTENTS);
        if (potionContents != null) {
            ItemDefinition customItemDefinition = CustomItemTranslator.getCustomItem(session, count, components, mapping);
            if (customItemDefinition == null) {
                Potion potion = Potion.getByJavaId(potionContents.getPotionId());
                if (potion != null) {
                    ItemDefinition variant = mappings.getPotionVariant(org.geysermc.geyser.rupgeyser.PotionVariants.kindOf(this.javaKey().value()), potion);
                    if (variant != null) {
                        // стакающееся зелье (RupGeyser): отдельный предмет, damage не нужен
                        int stack = org.geysermc.geyser.rupgeyser.RupGeyserSettings.get().stackSize(org.geysermc.geyser.rupgeyser.PotionVariants.kindOf(this.javaKey().value()));
                        return ItemData.builder()
                                .definition(variant)
                                .count(Math.min(count, Math.min(stack, BEDROCK_MAX_STACK_SIZE)));
                    }
                    return ItemData.builder()
                            .definition(mapping.getBedrockDefinition())
                            .damage(potion.getBedrockId())
                            .count(Math.min(count, BEDROCK_MAX_STACK_SIZE));
                }
                GeyserImpl.getInstance().getLogger().debug("Unknown Java potion: " + potionContents.getPotionId());
            } else {
                return ItemData.builder()
                        .definition(customItemDefinition)
                        .count(Math.min(count, BEDROCK_MAX_STACK_SIZE));
            }
        }
        return super.translateToBedrock(session, count, components, mapping, mappings);
    }

    @Override
    public @NonNull GeyserItemStack translateToJava(GeyserSession session, @NonNull ItemData itemData, @NonNull ItemMapping mapping, @NonNull ItemMappings mappings) {
        int variantKey = mappings.getPotionVariantKey(itemData.getDefinition());
        Potion potion = variantKey >= 0
                ? org.geysermc.geyser.rupgeyser.PotionVariants.potionOfKey(variantKey)
                : Potion.getByBedrockId(itemData.getDamage());
        GeyserItemStack itemStack = super.translateToJava(session, itemData, mapping, mappings);
        if (potion != null) {
            itemStack.getOrCreateComponents().put(DataComponentTypes.POTION_CONTENTS, potion.toComponent());
            if (variantKey >= 0) {
                // RupGeyser: Java-сервер (и сам Geyser при кликах) считает размер стака по компоненту max_stack_size;
                // без него стак из креатива отклоняется сервером и пропадает при следующей синхронизации инвентаря
                int stack = org.geysermc.geyser.rupgeyser.RupGeyserSettings.get().stackSize(org.geysermc.geyser.rupgeyser.PotionVariants.kindOf(this.javaKey().value()));
                itemStack.getOrCreateComponents().put(DataComponentTypes.MAX_STACK_SIZE, Math.min(stack, 99));
            }
        }
        return itemStack;
    }

    @Override
    public boolean ignoreDamage() {
        return true;
    }
}
