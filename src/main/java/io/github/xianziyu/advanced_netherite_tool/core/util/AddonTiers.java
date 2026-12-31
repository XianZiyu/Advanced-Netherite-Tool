package io.github.xianziyu.advanced_netherite_tool.core.util;

import com.autovw.advancednetherite.core.util.ModArmorMaterials;
import com.autovw.advancednetherite.core.util.ModTags;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonHorseArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonNautilusArmorItem.Ability;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem.Extra;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;

import java.util.EnumSet;
import java.util.Set;

/**
 * The four Advanced Netherite material tiers used by the addon mount armors.
 * Stat tables live here so armor materials and item registration share one source of truth.
 */
public enum AddonTiers {
    NETHERITE_IRON("netherite_iron", 21, 20, 19, 2.5F, 40, 0xAAAAAA),
    NETHERITE_GOLD("netherite_gold", 23, 22, 20, 3.0F, 48, 0xFFAA00),
    NETHERITE_EMERALD("netherite_emerald", 23, 22, 21, 3.5F, 56, 0x00AA00),
    NETHERITE_DIAMOND("netherite_diamond", 27, 26, 22, 4.0F, 64, 0x55FFFF);

    private final String id;
    private final int horseDefense;
    private final int nautilusDefense;
    private final int wolfDefense;
    private final float wolfToughness;
    private final int wolfDurability;
    private final int durabilityBarColor;

    AddonTiers(String id, int horseDefense, int nautilusDefense, int wolfDefense, float wolfToughness, int wolfDurability, int durabilityBarColor) {
        this.id = id;
        this.horseDefense = horseDefense;
        this.nautilusDefense = nautilusDefense;
        this.wolfDefense = wolfDefense;
        this.wolfToughness = wolfToughness;
        this.wolfDurability = wolfDurability;
        this.durabilityBarColor = durabilityBarColor;
    }

    public String id() {
        return id;
    }

    public String id(String artifact) {
        return id + "_" + artifact;
    }

    public int horseDefense() {
        return horseDefense;
    }

    public int nautilusDefense() {
        return nautilusDefense;
    }

    public int wolfDefense() {
        return wolfDefense;
    }

    public float wolfToughness() {
        return wolfToughness;
    }

    public int wolfDurability() {
        return wolfDurability;
    }

    /** Matches Advanced Netherite's per-tier durability bar colors (iron gray, gold, emerald green, diamond aqua). */
    public int durabilityBarColor() {
        return durabilityBarColor;
    }

    public ArmorMaterial armorMaterial() {
        return switch (this) {
            case NETHERITE_IRON -> ModArmorMaterials.NETHERITE_IRON;
            case NETHERITE_GOLD -> ModArmorMaterials.NETHERITE_GOLD;
            case NETHERITE_EMERALD -> ModArmorMaterials.NETHERITE_EMERALD;
            case NETHERITE_DIAMOND -> ModArmorMaterials.NETHERITE_DIAMOND;
        };
    }

    public TagKey<Item> upgradeTag() {
        return switch (this) {
            case NETHERITE_IRON -> ModTags.UPGRADE_TO_NETHERITE_IRON;
            case NETHERITE_GOLD -> ModTags.UPGRADE_TO_NETHERITE_GOLD;
            case NETHERITE_EMERALD -> ModTags.UPGRADE_TO_NETHERITE_EMERALD;
            case NETHERITE_DIAMOND -> ModTags.UPGRADE_TO_NETHERITE_DIAMOND;
        };
    }

    public TagKey<Item> repairArmorTag() {
        return switch (this) {
            case NETHERITE_IRON -> ModTags.REPAIRS_NETHERITE_IRON_ARMOR;
            case NETHERITE_GOLD -> ModTags.REPAIRS_NETHERITE_GOLD_ARMOR;
            case NETHERITE_EMERALD -> ModTags.REPAIRS_NETHERITE_EMERALD_ARMOR;
            case NETHERITE_DIAMOND -> ModTags.REPAIRS_NETHERITE_DIAMOND_ARMOR;
        };
    }

    /** Comma-later abilities; pacify abilities are driven by Advanced Netherite tags instead. */
    public Set<Extra> wolfArmorExtras() {
        return switch (this) {
            case NETHERITE_IRON -> EnumSet.of(Extra.NEGATE_LOW_DAMAGE);
            case NETHERITE_GOLD -> EnumSet.of(Extra.NEGATE_FIRE);
            case NETHERITE_EMERALD -> EnumSet.of(Extra.NEGATE_MAGIC);
            case NETHERITE_DIAMOND -> EnumSet.allOf(Extra.class);
        };
    }

    public Set<AddonHorseArmorItem.Ability> horseArmorAbilities() {
        return switch (this) {
            case NETHERITE_IRON -> EnumSet.of(AddonHorseArmorItem.Ability.WATER_WALK);
            case NETHERITE_GOLD -> EnumSet.of(AddonHorseArmorItem.Ability.LAVA_WALK, AddonHorseArmorItem.Ability.FIRE_IMMUNITY);
            case NETHERITE_EMERALD -> EnumSet.of(AddonHorseArmorItem.Ability.FULL_JUMP, AddonHorseArmorItem.Ability.TRIPLE_JUMP, AddonHorseArmorItem.Ability.FALL_IMMUNITY);
            case NETHERITE_DIAMOND -> EnumSet.allOf(AddonHorseArmorItem.Ability.class);
        };
    }

    public Set<Ability> nautilusArmorAbilities() {
        return switch (this) {
            case NETHERITE_IRON -> EnumSet.of(Ability.PACIFY_DROWNED, Ability.TRIDENT_REFLECT);
            case NETHERITE_GOLD -> EnumSet.of(Ability.GUARDIAN_PACIFY, Ability.MINING_FATIGUE_IMMUNITY);
            case NETHERITE_EMERALD -> EnumSet.of(Ability.NO_DASH_COOLDOWN, Ability.SPEED_BOOST);
            case NETHERITE_DIAMOND -> EnumSet.allOf(Ability.class);
        };
    }
}