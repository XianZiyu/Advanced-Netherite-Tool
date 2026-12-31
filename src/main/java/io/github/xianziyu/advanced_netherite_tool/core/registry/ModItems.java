package io.github.xianziyu.advanced_netherite_tool.core.registry;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonHorseArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonNautilusArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem;
import io.github.xianziyu.advanced_netherite_tool.core.util.AddonTiers;
import io.github.xianziyu.advanced_netherite_tool.core.util.ModArmorMaterials;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Advanced_netherite_tool.MODID);

    public static final DeferredItem<Item> NETHERITE_IRON_HORSE_ARMOR = registerHorseArmor(AddonTiers.NETHERITE_IRON);
    public static final DeferredItem<Item> NETHERITE_GOLD_HORSE_ARMOR = registerHorseArmor(AddonTiers.NETHERITE_GOLD);
    public static final DeferredItem<Item> NETHERITE_EMERALD_HORSE_ARMOR = registerHorseArmor(AddonTiers.NETHERITE_EMERALD);
    public static final DeferredItem<Item> NETHERITE_DIAMOND_HORSE_ARMOR = registerHorseArmor(AddonTiers.NETHERITE_DIAMOND);

    public static final DeferredItem<Item> NETHERITE_WOLF_ARMOR = registerNetheriteWolfArmor();

    public static final DeferredItem<Item> NETHERITE_IRON_WOLF_ARMOR = registerWolfArmor(AddonTiers.NETHERITE_IRON);
    public static final DeferredItem<Item> NETHERITE_GOLD_WOLF_ARMOR = registerWolfArmor(AddonTiers.NETHERITE_GOLD);
    public static final DeferredItem<Item> NETHERITE_EMERALD_WOLF_ARMOR = registerWolfArmor(AddonTiers.NETHERITE_EMERALD);
    public static final DeferredItem<Item> NETHERITE_DIAMOND_WOLF_ARMOR = registerWolfArmor(AddonTiers.NETHERITE_DIAMOND);

    public static final DeferredItem<Item> NETHERITE_IRON_NAUTILUS_ARMOR = registerNautilusArmor(AddonTiers.NETHERITE_IRON);
    public static final DeferredItem<Item> NETHERITE_GOLD_NAUTILUS_ARMOR = registerNautilusArmor(AddonTiers.NETHERITE_GOLD);
    public static final DeferredItem<Item> NETHERITE_EMERALD_NAUTILUS_ARMOR = registerNautilusArmor(AddonTiers.NETHERITE_EMERALD);
    public static final DeferredItem<Item> NETHERITE_DIAMOND_NAUTILUS_ARMOR = registerNautilusArmor(AddonTiers.NETHERITE_DIAMOND);

    private static final Map<AddonTiers, DeferredItem<Item>> HORSE_ARMORS = new EnumMap<>(AddonTiers.class);
    private static final Map<AddonTiers, DeferredItem<Item>> WOLF_ARMORS = new EnumMap<>(AddonTiers.class);
    private static final Map<AddonTiers, DeferredItem<Item>> NAUTILUS_ARMORS = new EnumMap<>(AddonTiers.class);

    static {
        HORSE_ARMORS.put(AddonTiers.NETHERITE_IRON, NETHERITE_IRON_HORSE_ARMOR);
        HORSE_ARMORS.put(AddonTiers.NETHERITE_GOLD, NETHERITE_GOLD_HORSE_ARMOR);
        HORSE_ARMORS.put(AddonTiers.NETHERITE_EMERALD, NETHERITE_EMERALD_HORSE_ARMOR);
        HORSE_ARMORS.put(AddonTiers.NETHERITE_DIAMOND, NETHERITE_DIAMOND_HORSE_ARMOR);

        WOLF_ARMORS.put(AddonTiers.NETHERITE_IRON, NETHERITE_IRON_WOLF_ARMOR);
        WOLF_ARMORS.put(AddonTiers.NETHERITE_GOLD, NETHERITE_GOLD_WOLF_ARMOR);
        WOLF_ARMORS.put(AddonTiers.NETHERITE_EMERALD, NETHERITE_EMERALD_WOLF_ARMOR);
        WOLF_ARMORS.put(AddonTiers.NETHERITE_DIAMOND, NETHERITE_DIAMOND_WOLF_ARMOR);

        NAUTILUS_ARMORS.put(AddonTiers.NETHERITE_IRON, NETHERITE_IRON_NAUTILUS_ARMOR);
        NAUTILUS_ARMORS.put(AddonTiers.NETHERITE_GOLD, NETHERITE_GOLD_NAUTILUS_ARMOR);
        NAUTILUS_ARMORS.put(AddonTiers.NETHERITE_EMERALD, NETHERITE_EMERALD_NAUTILUS_ARMOR);
        NAUTILUS_ARMORS.put(AddonTiers.NETHERITE_DIAMOND, NETHERITE_DIAMOND_NAUTILUS_ARMOR);
    }

    private ModItems() {
    }

    public static DeferredItem<Item> horseArmor(AddonTiers tier) {
        return HORSE_ARMORS.get(tier);
    }

    public static DeferredItem<Item> wolfArmor(AddonTiers tier) {
        return WOLF_ARMORS.get(tier);
    }

    public static DeferredItem<Item> nautilusArmor(AddonTiers tier) {
        return NAUTILUS_ARMORS.get(tier);
    }

    public static List<DeferredItem<Item>> allWolfArmors() {
        return List.of(NETHERITE_WOLF_ARMOR, WOLF_ARMORS.get(AddonTiers.NETHERITE_IRON),
                WOLF_ARMORS.get(AddonTiers.NETHERITE_GOLD), WOLF_ARMORS.get(AddonTiers.NETHERITE_EMERALD),
                WOLF_ARMORS.get(AddonTiers.NETHERITE_DIAMOND));
    }

    private static DeferredItem<Item> registerHorseArmor(AddonTiers tier) {
        var material = ModArmorMaterials.horseArmor(tier);
        return ITEMS.registerItem(tier.id("horse_armor"),
                props -> new AddonHorseArmorItem(tier.horseArmorAbilities(), props),
                props -> props.horseArmor(material).enchantable(material.enchantmentValue()));
    }

    private static DeferredItem<Item> registerNetheriteWolfArmor() {
        var material = ModArmorMaterials.NETHERITE_WOLF_ARMOR;
        return ITEMS.registerItem("netherite_wolf_armor",
                props -> new AddonWolfArmorItem(ItemTags.REPAIRS_NETHERITE_ARMOR, null, Collections.emptySet(), props),
                props -> props.wolfArmor(material).durability(32).enchantable(material.enchantmentValue()));
    }

    private static DeferredItem<Item> registerWolfArmor(AddonTiers tier) {
        var material = ModArmorMaterials.wolfArmor(tier);
        return ITEMS.registerItem(tier.id("wolf_armor"),
                props -> new AddonWolfArmorItem(tier.repairArmorTag(), tier, tier.wolfArmorExtras(), props),
                props -> props.wolfArmor(material).durability(tier.wolfDurability()).enchantable(material.enchantmentValue()));
    }

    private static DeferredItem<Item> registerNautilusArmor(AddonTiers tier) {
        var material = ModArmorMaterials.nautilusArmor(tier);
        return ITEMS.registerItem(tier.id("nautilus_armor"),
                props -> new AddonNautilusArmorItem(tier.nautilusArmorAbilities(), props),
                props -> props.nautilusArmor(material).enchantable(material.enchantmentValue()));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}