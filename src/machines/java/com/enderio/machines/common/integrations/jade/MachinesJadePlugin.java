package com.enderio.machines.common.integrations.jade;

import com.enderio.EnderIO;
import com.enderio.machines.common.blockentity.AlloySmelterBlockEntity;
import com.enderio.machines.common.blockentity.PaintingMachineBlockEntity;
import com.enderio.machines.common.blockentity.PoweredSpawnerBlockEntity;
import com.enderio.machines.common.blockentity.SagMillBlockEntity;
import com.enderio.machines.common.blockentity.SlicerBlockEntity;
import com.enderio.machines.common.blockentity.SoulBinderBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.Accessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ProgressView;
import snownee.jade.api.view.ViewGroup;

import java.util.List;

/**
 * Jade support for machines. Energy (Team Reborn Energy), fluids and items already show through Jade's own Transfer
 * API providers; this adds crafting progress.
 */
public class MachinesJadePlugin implements IWailaPlugin {
    private static final ResourceLocation PROGRESS = EnderIO.loc("progress");

    private static final List<Class<? extends BlockEntity>> PROGRESS_MACHINES = List.of(AlloySmelterBlockEntity.class, SagMillBlockEntity.class,
        SlicerBlockEntity.class, SoulBinderBlockEntity.class, PaintingMachineBlockEntity.class, PoweredSpawnerBlockEntity.class);

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<? extends BlockEntity> machine : PROGRESS_MACHINES) {
            registration.registerProgress(Progress.INSTANCE, machine);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerProgressClient(Progress.INSTANCE);
    }

    /** Machine progress, 0 to 1. Machines without a running task show nothing. */
    static float progressOf(BlockEntity machine) {
        if (machine instanceof AlloySmelterBlockEntity be) return be.getCraftingProgress();
        if (machine instanceof SagMillBlockEntity be) return be.getCraftingProgress();
        if (machine instanceof SlicerBlockEntity be) return be.getCraftingProgress();
        if (machine instanceof SoulBinderBlockEntity be) return be.getCraftingProgress();
        if (machine instanceof PaintingMachineBlockEntity be) return be.getCraftingProgress();
        if (machine instanceof PoweredSpawnerBlockEntity be) return be.getSpawnProgress();
        return 0;
    }

    private enum Progress implements IServerExtensionProvider<BlockEntity, CompoundTag>, IClientExtensionProvider<CompoundTag, ProgressView> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return PROGRESS;
        }

        @Override
        public List<ViewGroup<CompoundTag>> getGroups(ServerPlayer player, ServerLevel level, BlockEntity machine, boolean showDetails) {
            float progress = progressOf(machine);
            return progress <= 0 ? List.of() : List.of(new ViewGroup<>(List.of(ProgressView.create(progress))));
        }

        @Override
        public List<ClientViewGroup<ProgressView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<CompoundTag>> groups) {
            return ClientViewGroup.map(groups, ProgressView::read, null);
        }
    }
}
