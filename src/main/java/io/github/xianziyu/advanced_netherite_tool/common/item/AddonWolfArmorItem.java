package io.github.xianziyu.advanced_netherite_tool.common.item;

import com.autovw.advancednetherite.api.impl.IAdvancedHooks;
import com.autovw.advancednetherite.api.impl.IDurabilityBarColorModifier;
import com.autovw.advancednetherite.config.ConfigHelper;
import com.autovw.advancednetherite.core.util.ModTags;
import com.autovw.advancednetherite.core.util.ModTooltips;
import io.github.xianziyu.advanced_netherite_tool.Config;
import io.github.xianziyu.advanced_netherite_tool.core.util.AddonTiers;
import io.github.xianziyu.advanced_netherite_tool.core.util.ModTooltips.AddonTooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;

public class AddonWolfArmorItem extends Item implements IAdvancedHooks, IDurabilityBarColorModifier {
    public enum Extra {
        NEGATE_LOW_DAMAGE,
        NEGATE_FIRE,
        NEGATE_MAGIC,
        FIXED_DURABILITY_LOSS
    }

    private final TagKey<Item> repairIngredient;
    private final @Nullable AddonTiers tier;
    private final Set<Extra> extras;

    public AddonWolfArmorItem(TagKey<Item> repairIngredient, @Nullable AddonTiers tier, Set<Extra> extras, Properties properties) {
        super(properties);
        this.repairIngredient = repairIngredient;
        this.tier = tier;
        this.extras = extras.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(extras));
    }

    public boolean canRepairWith(ItemStack stack) {
        return stack.is(this.repairIngredient);
    }

    public boolean hasExtra(Extra extra) {
        return this.extras.contains(extra);
    }

    /** Pacify checks reuse Advanced Netherite's item tags (advancednetherite:pacify_*_armor). */
    @Override
    public boolean pacifyEndermen(ItemStack stack) {
        return stack.is(ModTags.PACIFY_ENDERMEN_ARMOR);
    }

    @Override
    public boolean pacifyPhantoms(ItemStack stack) {
        return stack.is(ModTags.PACIFY_PHANTOMS_ARMOR);
    }

    public boolean pacifiesPiglins(ItemStack stack) {
        return stack.is(ModTags.PACIFY_PIGLINS_ARMOR);
    }

    /** Matches Advanced Netherite's tiered durability bars when its "matching durability bars" client option is on. */
    @Override
    public int getBarColor(ItemStack stack) {
        int original = super.getBarColor(stack);
        if (tier != null && ConfigHelper.get() != null && ConfigHelper.get().getClient().matchingDurabilityBars()) {
            return durabilityBarColorModifier(original, stack);
        }
        return original;
    }

    @Override
    public int durabilityBarColorModifier(int originalColor, ItemStack stack) {
        return tier != null ? tier.durabilityBarColor() : originalColor;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (!Config.SHOW_TOOLTIPS.get()) {
            return;
        }
        boolean endermen = pacifyEndermen(stack);
        boolean piglins = pacifiesPiglins(stack);
        boolean phantoms = pacifyPhantoms(stack);
        // FIXED_DURABILITY_LOSS is a hidden effect and never shows in the tooltip.
        boolean visibleExtra = hasExtra(Extra.NEGATE_LOW_DAMAGE) || hasExtra(Extra.NEGATE_FIRE) || hasExtra(Extra.NEGATE_MAGIC);
        if (!endermen && !piglins && !phantoms && !visibleExtra) {
            return;
        }
        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(ModTooltips.SHIFT_KEY_TOOLTIP);
            return;
        }
        if (endermen) {
            tooltip.accept(ModTooltips.ENDERMAN_PASSIVE_TOOLTIP);
            if (hasExtra(Extra.NEGATE_MAGIC)) {
                tooltip.accept(AddonTooltips.NEGATE_MAGIC_TOOLTIP);
            }
        }
        if (piglins) {
            tooltip.accept(ModTooltips.PIGLIN_PASSIVE_TOOLTIP);
            if (hasExtra(Extra.NEGATE_FIRE)) {
                tooltip.accept(AddonTooltips.NEGATE_FIRE_TOOLTIP);
            }
        }
        if (phantoms) {
            tooltip.accept(ModTooltips.PHANTOM_PASSIVE_TOOLTIP);
            if (hasExtra(Extra.NEGATE_LOW_DAMAGE)) {
                tooltip.accept(AddonTooltips.NEGATE_LOW_DAMAGE_TOOLTIP);
            }
        }
    }
}