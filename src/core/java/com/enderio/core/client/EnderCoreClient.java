package com.enderio.core.client;

import com.enderio.core.EnderCore;
import com.enderio.core.client.model.EitherModelLoader;
import com.enderio.core.client.network.PacketChannelClient;
import io.github.fabricators_of_create.porting_lib.models.geometry.RegisterGeometryLoadersCallback;

public final class EnderCoreClient {
    private EnderCoreClient() {
    }

    /**
     * Called from EnderIO's client initializer, after all packet channels are created.
     */
    public static void init() {
        PacketChannelClient.init();
        RegisterGeometryLoadersCallback.EVENT.register(loaders -> loaders.put(EnderCore.loc("modloaded"), new EitherModelLoader()));
    }
}
