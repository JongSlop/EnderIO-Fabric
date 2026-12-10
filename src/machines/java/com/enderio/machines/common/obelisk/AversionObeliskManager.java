package com.enderio.machines.common.obelisk;

import net.minecraft.world.entity.Mob;
import io.github.fabricators_of_create.porting_lib.entity.events.LivingEntityEvents;
import com.enderio.EnderIO;
import com.enderio.machines.common.blockentity.AversionObeliskBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;

import java.util.Set;

public class AversionObeliskManager extends ObeliskManager<AversionObeliskBlockEntity> {
    public static LazyOptional<IObeliskManagerCapability<AversionObeliskBlockEntity>> getManager(ServerLevel serverLevel) {
        return LazyOptional.ofObject(ObeliskManagerAttacher.getAversionManager(serverLevel));
    }

    public static void register() {
        // A listener returns true to ALLOW the spawn; the invoker reports "blocked" if any listener returns false.
        LivingEntityEvents.CHECK_SPAWN.register((mob, levelAccessor, x, y, z, spawner, spawnType) -> {
            // Only affects natural spawns
            if (spawnType != MobSpawnType.NATURAL || !(levelAccessor instanceof ServerLevelAccessor serverLevelAccessor)) {
                return true;
            }
            return !blocksSpawn(serverLevelAccessor.getLevel(), mob, x, y, z);
        });
    }

    private static boolean blocksSpawn(ServerLevel level, Mob mob, double x, double y, double z) {
        var pos = new BlockPos((int) x, (int) y, (int) z);
        Set<AversionObeliskBlockEntity> obelisks = ObeliskManagerAttacher.getAversionManager(level).getObelisksFor(pos);
        if (obelisks == null || obelisks.isEmpty()) {
            return false;
        }

        for (AversionObeliskBlockEntity obelisk : obelisks) {
            if (obelisk.handleSpawnEvent(mob, x, y, z)) {
                return true;
            }
        }
        return false;
    }
}
