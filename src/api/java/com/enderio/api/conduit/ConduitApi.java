package com.enderio.api.conduit;

import net.minecraft.core.Registry;

import java.util.ServiceLoader;

public interface ConduitApi {

    ConduitApi INSTANCE = ServiceLoader.load(ConduitApi.class).findFirst().orElseThrow();

    Registry<ConduitType<?>> getConduitTypeRegistry();
}
