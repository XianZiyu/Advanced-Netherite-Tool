package io.github.xianziyu.advanced_netherite_tool;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SHOW_TOOLTIPS = CLIENT_BUILDER
            .comment("Show tooltips added by Advanced Netherite Tool")
            .define("showTooltips", true);

    public static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    private static final ModConfigSpec.Builder LOCAL_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_REGISTERED_CONTENT = LOCAL_BUILDER
            .comment("Log addon content during common setup")
            .define("logRegisteredContent", false);

    public static final ModConfigSpec LOCAL_SPEC = LOCAL_BUILDER.build();

    private Config() {
    }
}