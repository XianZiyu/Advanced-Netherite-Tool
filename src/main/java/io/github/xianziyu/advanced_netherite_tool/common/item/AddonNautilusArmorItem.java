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
import java.util.Set;
import java.util.function.Consumer;

public class AddonNautilusArmorItem extends Item {
    public enum Ability {
        /** Drowned flee from the nautilus and refuse to target it. */
        PACIFY_DROWNED(true),
        /** While ridden, thrown tridents are reflected back at the thrower. */
        TRIDENT_REFLECT(false),
        /** Pacifies Guardians near the nautilus; the 3-block player protection itself is a hidden effect. */
        GUARDIAN_PACIFY(true),
        /** Riders are immune to Mining Fatigue, and for 20s after dismounting. */
        MINING_FATIGUE_IMMUNITY(false),
        /** Removes the nautilus dash cooldown. */
        NO_DASH_COOLDOWN(true),
        /** Swim and dash speed +50%. */
        SPEED_BOOST(true);

        private final boolean visible;

        Ability(boolean visible) {
            this.visible = visible;
        }

        public boolean visible() {
            return this.visible;
        }
    }

    private final Set<Ability> abilities;

    public AddonNautilusArmorItem(Set<Ability> abilities, Properties properties) {
        super(properties);
        this.abilities = abilities.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(abilities));
    }

    public boolean hasAbility(Ability ability) {
        return this.abilities.contains(ability);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (!Config.SHOW_TOOLTIPS.get()) {
            return;
        }
        boolean anyVisible = false;
        for (Ability ability : this.abilities) {
            if (ability.visible()) {
                anyVisible = true;
                break;
            }
        }
        if (!anyVisible) {
            return;
        }
        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(ModTooltips.SHIFT_KEY_TOOLTIP);
            return;
        }
        // Hidden abilities (TRIDENT_REFLECT / MINING_FATIGUE_IMMUNITY) never show in the tooltip.
        if (hasAbility(Ability.PACIFY_DROWNED)) {
            tooltip.accept(AddonTooltips.DROWNED_PASSIVE_TOOLTIP);
        }
        if (hasAbility(Ability.GUARDIAN_PACIFY)) {
            tooltip.accept(AddonTooltips.GUARDIAN_PASSIVE_TOOLTIP);
        }
        if (hasAbility(Ability.SPEED_BOOST)) {
            tooltip.accept(AddonTooltips.SPEED_BOOST_TOOLTIP);
        }
        if (hasAbility(Ability.NO_DASH_COOLDOWN)) {
            tooltip.accept(AddonTooltips.NO_DASH_COOLDOWN_TOOLTIP);
        }
    }
}