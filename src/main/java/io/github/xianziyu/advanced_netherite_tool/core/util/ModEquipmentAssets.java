package io.github.xianziyu.advanced_netherite_tool.core.util;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

public final class ModEquipmentAssets {
    private static final ResourceKey<? extends Registry<EquipmentAsset>> ROOT_ID =
            ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("equipment_asset"));

    public static final ResourceKey<EquipmentAsset> NETHERITE_WOLF = id("netherite_wolf");
    public static final ResourceKey<EquipmentAsset> NETHERITE_IRON = id("netherite_iron");
    public static final ResourceKey<EquipmentAsset> NETHERITE_GOLD = id("netherite_gold");
    public static final ResourceKey<EquipmentAsset> NETHERITE_EMERALD = id("netherite_emerald");
    public static final ResourceKey<EquipmentAsset> NETHERITE_DIAMOND = id("netherite_diamond");

    private ModEquipmentAssets() {
    }

    public static ResourceKey<EquipmentAsset> id(String name) {
        return ResourceKey.create(ROOT_ID, Identifier.fromNamespaceAndPath(Advanced_netherite_tool.MODID, name));
    }
}