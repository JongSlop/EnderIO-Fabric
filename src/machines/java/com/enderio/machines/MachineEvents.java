package com.enderio.machines;

import com.enderio.machines.common.block.CapacitorBankBlock;
import com.enderio.machines.common.blockentity.SlicerRecipeManager;
import com.enderio.machines.common.blockentity.SoulEngineBlockEntity;
import com.enderio.machines.common.blockentity.task.SpawnerMachineTask;
import com.enderio.machines.common.obelisk.AversionObeliskManager;
import com.enderio.machines.common.recipe.RecipeCaches;
import com.enderio.machines.common.souldata.EngineSoul;
import com.enderio.machines.common.souldata.SpawnerSoul;

/**
 * Registers the machines module's game event callbacks.
 */
public final class MachineEvents {
    private MachineEvents() {
    }

    public static void register() {
        RecipeCaches.register();
        SlicerRecipeManager.register();
        EngineSoul.register();
        SpawnerSoul.register();
        AversionObeliskManager.register();
        CapacitorBankBlock.registerEvents();
        SoulEngineBlockEntity.registerEvents();
        SpawnerMachineTask.registerEvents();
    }
}
