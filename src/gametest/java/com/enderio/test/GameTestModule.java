package com.enderio.test;

import com.enderio.core.common.EnderIOModule;
import net.minecraft.gametest.framework.GameTestRegistry;

/**
 * Registers tests that are generated from EnderIO's registries. The fabric-gametest entrypoint can run before EnderIO
 * has registered its blocks, so these wait for EnderIO's own after-registration hook.
 */
public class GameTestModule implements EnderIOModule {
    @Override
    public void onInitialize() {
    }

    @Override
    public void afterRegistration() {
        GameTestRegistry.register(RegistrySmokeTests.class);
    }
}
