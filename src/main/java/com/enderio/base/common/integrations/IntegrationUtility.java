package com.enderio.base.common.integrations;

import net.fabricmc.loader.api.FabricLoader;

public class IntegrationUtility {
    public static boolean hasRecipeViewer() {
        // Currently we only support EMI as a viewer.
        return FabricLoader.getInstance().isModLoaded("emi");
    }
}
