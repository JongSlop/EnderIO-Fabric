package com.enderio;

import com.enderio.base.client.ClientSetup;
import com.enderio.base.client.input.KeyBindings;
import com.enderio.base.client.renderer.travel.RenderTravelTargets;
import com.enderio.base.client.renderer.travel.TravelParticleHandler;
import com.enderio.base.client.tooltip.TooltipHandler;
import com.enderio.base.common.block.DarkSteelLadderHandler;
import com.enderio.core.client.EnderCoreClient;
import com.enderio.core.client.EnderIOClientModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class EnderIOClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EnderCoreClient.init();

        ClientSetup.register();
        KeyBindings.register();
        TooltipHandler.register();
        TravelParticleHandler.register();
        RenderTravelTargets.register();
        DarkSteelLadderHandler.register();
        com.enderio.base.common.handler.FireCraftingHandler.registerClient();
        com.enderio.base.common.util.GrindingBallManager.registerClient();

        for (EnderIOClientModule module : FabricLoader.getInstance().getEntrypoints(EnderIOClientModule.ENTRYPOINT, EnderIOClientModule.class)) {
            module.onInitializeClient();
        }
    }
}
