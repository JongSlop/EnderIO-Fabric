package com.enderio.conduits.common;

import net.minecraft.core.Registry;
import com.enderio.api.conduit.ConduitApi;
import com.enderio.api.conduit.ConduitType;
import com.enderio.conduits.common.init.EIOConduitTypes;

public class ConduitApiImpl implements ConduitApi {
    @Override
    public Registry<ConduitType<?>> getConduitTypeRegistry() {
        return EIOConduitTypes.REGISTRY.get();
    }
}
