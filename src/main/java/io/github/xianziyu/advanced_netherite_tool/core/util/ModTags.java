package io.github.xianziyu.advanced_netherite_tool.core.util;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;

public final class ModTags {
    private ModTags() {
    }

    public static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Advanced_netherite_tool.MODID, path));
    }

    public static final TagKey<Item> MOUNT_ARMOR = itemTag("mount_armor");
    public static final TagKey<Item> HORSE_ARMOR = itemTag("horse_armor");
    public static final TagKey<Item> WOLF_ARMOR = itemTag("wolf_armor");
    public static final TagKey<Item> NAUTILUS_ARMOR = itemTag("nautilus_armor");

    public static TagKey<Item> tierArmor(AddonTiers tier) {
        return itemTag("armor/" + tier.id());
    }
}