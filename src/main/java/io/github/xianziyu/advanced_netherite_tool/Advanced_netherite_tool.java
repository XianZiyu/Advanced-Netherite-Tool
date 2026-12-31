package io.github.xianziyu.advanced_netherite_tool;

import io.github.xianziyu.advanced_netherite_tool.core.registry.ModCreativeTabs;
import io.github.xianziyu.advanced_netherite_tool.core.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(Advanced_netherite_tool.MODID)
public class Advanced_netherite_tool {
    public static final String MODID = "advanced_netherite_tool";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Advanced_netherite_tool(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.LOCAL_SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (Config.LOG_REGISTERED_CONTENT.get()) {
            LOGGER.info("Advanced Netherite Tool: registered {} mount armor items", ModItems.ITEMS.getEntries().size());
        }
    }
}