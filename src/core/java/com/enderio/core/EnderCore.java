package com.enderio.core;

import com.enderio.core.common.transfer.bridge.TransferBridges;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static com.enderio.core.EnderCore.MODID;

// Little helper for logging and resource locations.
// This is because core has no access to base.
public class EnderCore {
    // Stored here just to make sure its the same.
    // This definition is used *everywhere* else.
    public static final String MODID = "enderio";

    public static final Logger LOGGER = LogManager.getLogger(MODID + ":core");

    /**
     * Called from EnderIO's main initializer, before anything else.
     */
    public static void init() {
        TransferBridges.register();
    }

    public static ResourceLocation loc(String name) {
        return new ResourceLocation(MODID, name);
    }
}
