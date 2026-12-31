package io.github.xianziyu.advanced_netherite_tool.core.util;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

public final class ModTooltips {
    private ModTooltips() {
    }

    public static MutableComponent tooltip(String key, Object... args) {
        return Component.translatable("tooltip." + Advanced_netherite_tool.MODID + "." + key, args);
    }

    /**
     * Extra abilities shown as the indented gray italic line right below the Advanced Netherite pacify perk line.
     */
    public static final class AddonTooltips {
        private AddonTooltips() {
        }

        private static MutableComponent extra(String key) {
            return Component.literal("  ").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC).append(tooltip(key));
        }

        private static final MutableComponent PLUS = tooltip("misc.plus").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);

        public static final MutableComponent NEGATE_LOW_DAMAGE_TOOLTIP = extra("armor.negate_low_damage");
        public static final MutableComponent NEGATE_FIRE_TOOLTIP = extra("armor.fire_immunity");
        public static final MutableComponent NEGATE_MAGIC_TOOLTIP = extra("armor.magic_immunity");

        // Colors follow Advanced Netherite armor passives: iron = GRAY, gold = GOLD, emerald = DARK_GREEN.
        public static final MutableComponent DROWNED_PASSIVE_TOOLTIP = tooltip("armor.drowned_passive", PLUS).withStyle(ChatFormatting.GRAY);
        public static final MutableComponent GUARDIAN_PASSIVE_TOOLTIP = tooltip("armor.guardian_passive", PLUS).withStyle(ChatFormatting.GOLD);
        public static final MutableComponent NO_DASH_COOLDOWN_TOOLTIP = extra("armor.no_dash_cooldown");
        public static final MutableComponent SPEED_BOOST_TOOLTIP = tooltip("armor.speed_boost", PLUS).withStyle(ChatFormatting.DARK_GREEN);

        // Horse armor abilities use the same tier colors: iron = GRAY, gold = GOLD, emerald = DARK_GREEN.
        public static final MutableComponent HORSE_WATER_WALK_TOOLTIP = tooltip("armor.horse_water_walk", PLUS).withStyle(ChatFormatting.GRAY);
        public static final MutableComponent HORSE_LAVA_WALK_TOOLTIP = tooltip("armor.horse_lava_walk", PLUS).withStyle(ChatFormatting.GOLD);
        public static final MutableComponent HORSE_FULL_JUMP_TOOLTIP = tooltip("armor.horse_full_jump", PLUS).withStyle(ChatFormatting.DARK_GREEN);
        public static final MutableComponent HORSE_WATER_WALK_DESC_TOOLTIP = extra("armor.horse_water_walk_desc");
        public static final MutableComponent HORSE_LAVA_WALK_DESC_TOOLTIP = extra("armor.horse_lava_walk_desc");
        public static final MutableComponent HORSE_FULL_JUMP_DESC_TOOLTIP = extra("armor.horse_full_jump_desc");
    }
}