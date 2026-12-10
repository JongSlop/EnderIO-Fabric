package com.enderio.conduits.common.integrations.cctweaked;

import com.enderio.api.integration.Integration;
import dan200.computercraft.api.ComputerCraftAPI;

public class CCIntegration implements Integration {

    @Override
    public void addEventListener() {
        ComputerCraftAPI.registerBundledRedstoneProvider(new EIOBundledRedstoneProvider());
    }
}
