package io.github.xianziyu.advanced_netherite_tool.common.item;

import com.autovw.advancednetherite.core.util.ModTooltips;
import io.github.xianziyu.advanced_netherite_tool.Config;
import io.github.xianziyu.advanced_netherite_tool.core.util.ModTooltips.AddonTooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class AddonHorseArmorItem extends Item {
    public enum Ability {
        /** Iron: walk on the water surface. */
        WATER_WALK,
        /** Gold: walk on the lava surface. */
        LAVA_WALK,
        /** Gold: immune to fire damage. */
        FIRE_IMMUNITY,
        /** Emerald: mounted jumps always use full charge. */
        FULL_JUMP,
        /** Emerald: two extra mid-air jumps (three jumps in total). */
        TRIPLE_JUMP,
        /** Emerald: immune to fall damage. */
        FALL_IMMUNITY
    }

    private static final List<Ability> TOOLTIP_ORDER = List.of(
            Ability.WATER_WALK,
            Ability.LAVA_WALK,
            Ability.FULL_JUMP
    );

    private final Set<Ability> abilities;

    public AddonHorseArmorItem(Set<Ability> abilities, Properties properties) {
        super(properties);
        this.abilities = abilities.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(abilities));
    }

    public boolean hasAbility(Ability ability) {
        return this.abilities.contains(ability);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (!Config.SHOW_TOOLTIPS.get() || this.abilities.isEmpty()) {
            return;
        }
        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(ModTooltips.SHIFT_KEY_TOOLTIP);
            return;
        }
        for (Ability ability : TOOLTIP_ORDER) {
            if (!hasAbility(ability)) {
                continue;
            }
            switch (ability) {
                case WATER_WALK -> {
                    tooltip.accept(AddonTooltips.HORSE_WATER_WALK_TOOLTIP);
                    tooltip.accept(AddonTooltips.HORSE_WATER_WALK_DESC_TOOLTIP);
                }
                case LAVA_WALK -> {
                    tooltip.accept(AddonTooltips.HORSE_LAVA_WALK_TOOLTIP);
                    tooltip.accept(AddonTooltips.HORSE_LAVA_WALK_DESC_TOOLTIP);
                }
                case FULL_JUMP -> {
                    tooltip.accept(AddonTooltips.HORSE_FULL_JUMP_TOOLTIP);
                    tooltip.accept(AddonTooltips.HORSE_FULL_JUMP_DESC_TOOLTIP);
                }
                default -> {
                }
            }
        }
    }
}