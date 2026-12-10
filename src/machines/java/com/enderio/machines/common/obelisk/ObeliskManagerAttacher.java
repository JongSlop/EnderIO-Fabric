package com.enderio.machines.common.obelisk;

import com.enderio.machines.common.blockentity.AversionObeliskBlockEntity;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps one aversion obelisk manager per server level (Forge attached it as a level capability).
 */
public class ObeliskManagerAttacher {
    private static final Map<ServerLevel, IObeliskManagerCapability<AversionObeliskBlockEntity>> AVERSION_MANAGERS = new WeakHashMap<>();

    public static IObeliskManagerCapability<AversionObeliskBlockEntity> getAversionManager(ServerLevel level) {
        return AVERSION_MANAGERS.computeIfAbsent(level, l -> new AversionObeliskManager());
    }
}
