package com.enderio.conduits.common.init;

import net.minecraft.core.Registry;
import com.enderio.EnderIO;
import com.enderio.api.conduit.ConduitType;
import com.enderio.api.registry.EnderIORegistries;
import com.enderio.conduits.common.conduit.type.energy.EnergyConduitType;
import com.enderio.conduits.common.conduit.type.fluid.FluidConduitType;
import com.enderio.conduits.common.conduit.type.item.ItemConduitType;
import com.enderio.conduits.common.conduit.type.redstone.RedstoneConduitType;
import io.github.fabricators_of_create.porting_lib.util.LazyRegistrar;
import io.github.fabricators_of_create.porting_lib.util.RegistryObject;

import java.util.function.Supplier;

public class EIOConduitTypes {
    public static final LazyRegistrar<ConduitType<?>> CONDUIT_TYPES = LazyRegistrar.create(EnderIORegistries.Keys.CONDUIT_TYPES, EnderIO.MODID);

    public static final Supplier<Registry<ConduitType<?>>> REGISTRY = CONDUIT_TYPES.makeRegistry();

    // TODO: 1.20.1: Remove these and just use the ResourceLocations instead.
    public static int getConduitId(ConduitType<?> type) {
        return REGISTRY.get().getId(type);
    }

    public static ConduitType<?> getById(int id) {
        return REGISTRY.get().byId(id);
    }

    public static final RegistryObject<EnergyConduitType> ENERGY =
        CONDUIT_TYPES.register("energy_conduit", EnergyConduitType::new);

    public static final RegistryObject<RedstoneConduitType> REDSTONE =
        CONDUIT_TYPES.register("redstone_conduit", RedstoneConduitType::new);

    public static final RegistryObject<FluidConduitType> FLUID =
        fluidConduit("fluid_conduit", 50, false);

    public static final RegistryObject<FluidConduitType> FLUID2 =
        fluidConduit("pressurized_fluid_conduit", 100, false);

    public static final RegistryObject<FluidConduitType> FLUID3 =
        fluidConduit("ender_fluid_conduit", 200, true);

    public static final RegistryObject<ItemConduitType> ITEM =
        CONDUIT_TYPES.register("item_conduit", ItemConduitType::new);

    private static RegistryObject<FluidConduitType> fluidConduit(String name, int tier, boolean isMultiFluid) {
        return CONDUIT_TYPES.register(name,
            () -> new FluidConduitType(EnderIO.loc(name), tier, isMultiFluid));
    }

    public static void register() {
        CONDUIT_TYPES.register();
    }
}
