package io.github.xianziyu.advanced_netherite_tool.core.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> ADVANCED_NETHERITE_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("advancednetherite", "tab"));

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(EventPriority.LOWEST, ModCreativeTabs::onBuildContents);
    }

    private static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(ADVANCED_NETHERITE_TAB)) {
            return;
        }
        // Mirror Advanced Netherite's tab: append every registered item in registration order
        // (horse armors by tier, then wolf armors by tier, then nautilus armors by tier).
        ModItems.ITEMS.getEntries().forEach(item -> event.accept(item.get()));
    }
}