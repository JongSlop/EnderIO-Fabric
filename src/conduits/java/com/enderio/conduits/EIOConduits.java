package com.enderio.conduits;

import com.enderio.core.common.EnderIOModule;
import com.enderio.conduits.common.conduit.ConduitTypeSorter;
import com.enderio.conduits.common.conduit.block.ConduitBlock;
import com.enderio.conduits.common.network.ConduitSavedData;
import com.enderio.EnderIO;
import com.enderio.api.conduit.ConduitItemFactory;
import com.enderio.conduits.common.init.ConduitBlockEntities;
import com.enderio.conduits.common.init.ConduitBlocks;
import com.enderio.conduits.common.init.ConduitItems;
import com.enderio.conduits.common.init.ConduitLang;
import com.enderio.conduits.common.init.ConduitMenus;
import com.enderio.conduits.common.init.EIOConduitTypes;
import com.enderio.conduits.common.integrations.Integrations;
import com.enderio.conduits.common.conduit.ConduitBlockItem;
import com.enderio.conduits.common.network.ConduitNetwork;

public class EIOConduits implements EnderIOModule {
    @Override
    public void onInitialize() {
        EIOConduitTypes.register();
        ConduitBlockEntities.register();
        ConduitMenus.register();
        ConduitBlocks.register();
        ConduitItems.register();
        Integrations.register();
        ConduitNetwork.register();
        ConduitLang.register();
        ConduitItemFactory.setFactory((type, properties) -> new ConduitBlockItem(type, ConduitBlocks.CONDUIT.get(), properties));

        ConduitSavedData.register();
        ConduitBlock.registerEvents();
    }

    @Override
    public void afterRegistration() {
        ConduitTypeSorter.afterRegistryFreeze();
    }
}
