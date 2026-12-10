package com.enderio.armory;

import com.enderio.armory.common.item.darksteel.upgrades.explosive.ExplosiveUpgradeHandler;
import com.enderio.core.client.EnderIOClientModule;

public class ArmoryClient implements EnderIOClientModule {
    @Override
    public void onInitializeClient() {
        ExplosiveUpgradeHandler.registerClient();
    }
}
