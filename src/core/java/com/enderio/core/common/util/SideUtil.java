package com.enderio.core.common.util;

import com.enderio.core.common.util.SideUtil;
import io.github.fabricators_of_create.porting_lib.util.ServerLifecycleHooks;
import net.minecraft.server.MinecraftServer;

public final class SideUtil {
    private SideUtil() {
    }

    /**
     * True on the server thread (Forge's SideUtil.isServerThread()).
     */
    public static boolean isServerThread() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread();
    }
}
