package com.enderio.conduits.common.conduit.upgrade;

import com.enderio.api.capability.MultiCapabilityProvider;
import com.enderio.api.capability.IMultiCapabilityItem;
import com.enderio.conduits.common.capability.ExtractionSpeedUpgrade;
import com.enderio.conduits.common.init.ConduitCapabilities;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.enderio.api.capability.Capability;
import com.enderio.api.capability.ICapabilityProvider;
import io.github.fabricators_of_create.porting_lib.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpeedUpgradeItem extends Item implements IMultiCapabilityItem {

    private final LazyOptional<ExtractionSpeedUpgrade> upgradeCapability;

    public SpeedUpgradeItem(Properties properties, int tier) {
        super(properties);
        upgradeCapability = LazyOptional.of(() -> new ExtractionSpeedUpgrade(tier));
    }

    @Override
    public MultiCapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt, MultiCapabilityProvider provider) {
        provider.add(ConduitCapabilities.CONDUIT_UPGRADE, upgradeCapability);
        return provider;
    }
}
