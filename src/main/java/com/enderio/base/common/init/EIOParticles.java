package com.enderio.base.common.init;

import net.minecraft.core.registries.Registries;
import com.enderio.EnderIO;
import com.enderio.base.common.particle.RangeParticleType;
import net.minecraft.core.particles.ParticleType;
import io.github.fabricators_of_create.porting_lib.util.LazyRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import io.github.fabricators_of_create.porting_lib.util.RegistryObject;

public class EIOParticles {

    public static final LazyRegistrar<ParticleType<?>> PARTICLE_TYPES = LazyRegistrar.create(Registries.PARTICLE_TYPE, EnderIO.MODID);

    public static final RegistryObject<RangeParticleType> RANGE_PARTICLE = PARTICLE_TYPES.register("range_particle", RangeParticleType::new);

    public static void register() {
        PARTICLE_TYPES.register();
    }

}
