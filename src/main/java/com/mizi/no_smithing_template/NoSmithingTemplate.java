package com.mizi.no_smithing_template;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;

@Mod(NoSmithingTemplate.MODID)
public class NoSmithingTemplate {
    public static final String MODID = "no_smithing_template";
    private static final Logger LOGGER = LogUtils.getLogger();

    public NoSmithingTemplate(IEventBus eventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("No Smithing Template Mod Loaded - Configured with blacklists!");
    }
}