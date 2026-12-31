package io.github.xianziyu.advanced_netherite_tool.core.util;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.EnumMap;
import java.util.Map;

public final class ModArmorMaterials {
    private static final Map<AddonTiers, ArmorMaterial> HORSE_ARMOR = new EnumMap<>(AddonTiers.class);
    private static final Map<AddonTiers, ArmorMaterial> NAUTILUS_ARMOR = new EnumMap<>(AddonTiers.class);
    private static final Map<AddonTiers, ArmorMaterial> WOLF_ARMOR = new EnumMap<>(AddonTiers.class);

    public static final ArmorMaterial NETHERITE_WOLF_ARMOR = copy(
            ArmorMaterials.NETHERITE,
            18,
            32,
            2.0F,
            SoundEvents.ARMOR_EQUIP_WOLF,
            ModEquipmentAssets.NETHERITE_WOLF,
            ItemTags.REPAIRS_NETHERITE_ARMOR
    );

    static {
        for (AddonTiers tier : AddonTiers.values()) {
            ArmorMaterial base = tier.armorMaterial();
            HORSE_ARMOR.put(tier, copy(base, tier.horseDefense(), base.durability(), base.toughness(),
                    base.equipSound(), ModEquipmentAssets.id(tier.id()), tier.repairArmorTag()));
            NAUTILUS_ARMOR.put(tier, copy(base, tier.nautilusDefense(), base.durability(), base.toughness(),
                    base.equipSound(), ModEquipmentAssets.id(tier.id()), tier.repairArmorTag()));
            WOLF_ARMOR.put(tier, copy(base, tier.wolfDefense(), tier.wolfDurability(), tier.wolfToughness(),
                    SoundEvents.ARMOR_EQUIP_WOLF, ModEquipmentAssets.id(tier.id()), tier.repairArmorTag()));
        }
    }

    private ModArmorMaterials() {
    }

    public static ArmorMaterial horseArmor(AddonTiers tier) {
        return HORSE_ARMOR.get(tier);
    }

    public static ArmorMaterial wolfArmor(AddonTiers tier) {
        return WOLF_ARMOR.get(tier);
    }

    public static ArmorMaterial nautilusArmor(AddonTiers tier) {
        return NAUTILUS_ARMOR.get(tier);
    }

    private static ArmorMaterial copy(ArmorMaterial base, int bodyDefense, int durability, float toughness,
                                      Holder<SoundEvent> equipSound, ResourceKey<EquipmentAsset> assetId,
                                      TagKey<Item> repairIngredient) {
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        defense.putAll(base.defense());
        defense.put(ArmorType.BODY, bodyDefense);
        return new ArmorMaterial(
                durability,
                defense,
                base.enchantmentValue(),
                equipSound,
                toughness,
                base.knockbackResistance(),
                repairIngredient,
                assetId
        );
    }
}