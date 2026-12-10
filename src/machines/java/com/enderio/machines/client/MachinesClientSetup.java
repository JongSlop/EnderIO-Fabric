package com.enderio.machines.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import io.github.fabricators_of_create.porting_lib.models.geometry.RegisterGeometryLoadersCallback;
import com.enderio.core.client.EnderIOClientModule;
import com.enderio.EnderIO;
import com.enderio.base.common.init.EIOBlocks;
import com.enderio.machines.client.rendering.blockentity.CapacitorBankBER;
import com.enderio.machines.client.rendering.blockentity.FluidTankBER;
import com.enderio.machines.client.rendering.blockentity.ObeliskBER;
import com.enderio.machines.client.rendering.blockentity.XPObeliskBER;
import com.enderio.machines.client.rendering.model.IOOverlayBakedModel;
import com.enderio.machines.client.rendering.travel.TravelAnchorHud;
import com.enderio.machines.common.blockentity.capacitorbank.CapacitorBankBlockEntity;
import com.enderio.machines.common.init.MachineBlockEntities;
import com.enderio.machines.common.init.MachineBlocks;
import com.enderio.machines.client.rendering.item.FluidTankBEWLR;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public class MachinesClientSetup implements EnderIOClientModule {

    @Override
    public void onInitializeClient() {
        RegisterGeometryLoadersCallback.EVENT.register(loaders -> loaders.put(EnderIO.loc("io_overlay"), new IOOverlayBakedModel.Loader()));

        BlockEntityRenderers.register(MachineBlockEntities.FLUID_TANK.get(), FluidTankBER::new);
        BlockEntityRenderers.register(MachineBlockEntities.PRESSURIZED_FLUID_TANK.get(), FluidTankBER::new);
        BlockEntityRenderers.register(MachineBlockEntities.XP_OBELISK.get(), XPObeliskBER::new);
        BlockEntityRenderers.register(MachineBlockEntities.AVERSION_OBELISK.get(), (ctx) -> new ObeliskBER(ctx, EIOBlocks.ENDERMAN_HEAD.asItem()));
        for (BlockEntityEntry<CapacitorBankBlockEntity> value : MachineBlockEntities.CAPACITOR_BANKS.values()) {
            BlockEntityRenderers.register(value.get(), CapacitorBankBER::new);
        }

        // Tank items draw the tank model plus their contents (their item model is builtin/entity).
        for (var tank : java.util.List.of(MachineBlocks.FLUID_TANK, MachineBlocks.PRESSURIZED_FLUID_TANK)) {
            // Lambda, not a method reference: FluidTankBEWLR.INSTANCE must not be created before the client is set up.
            BuiltinItemRendererRegistry.INSTANCE.register(tank.get(), (stack, mode, pose, buffers, light, overlay) -> FluidTankBEWLR.INSTANCE.renderByItem(stack, mode, pose, buffers, light, overlay));
        }

        HudRenderCallback.EVENT.register(TravelAnchorHud.INSTANCE::render);
        MachinesClientEvents.register();
        com.enderio.machines.common.recipe.RecipeCaches.registerClient();
        com.enderio.machines.common.blockentity.SlicerRecipeManager.registerClient();
        com.enderio.machines.common.blockentity.SoulEngineBlockEntity.registerClient();
    }
}
