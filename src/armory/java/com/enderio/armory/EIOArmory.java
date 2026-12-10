package com.enderio.armory;

import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import com.enderio.core.common.EnderIOModule;
import com.enderio.EnderIO;
import com.enderio.armory.common.config.ArmoryConfig;
import com.enderio.armory.common.init.ArmoryItems;
import com.enderio.armory.common.init.ArmoryLootModifiers;
import com.enderio.armory.common.init.ArmoryRecipes;
import com.enderio.armory.common.tag.ArmoryTags;
import net.minecraftforge.fml.config.ModConfig;


public class EIOArmory implements EnderIOModule {
    @Override
    public void onInitialize() {
        // Register config files
        ForgeConfigRegistry.INSTANCE.register(EnderIO.MODID, ModConfig.Type.COMMON, ArmoryConfig.COMMON_SPEC, "enderio/armory-common.toml");
        ForgeConfigRegistry.INSTANCE.register(EnderIO.MODID, ModConfig.Type.CLIENT, ArmoryConfig.CLIENT_SPEC, "enderio/armory-client.toml");

        // Perform initialization and registration for everything so things are registered.
        ArmoryItems.register();
        ArmoryRecipes.register();
        ArmoryLootModifiers.register();
        ArmoryTags.register();
    }
}
