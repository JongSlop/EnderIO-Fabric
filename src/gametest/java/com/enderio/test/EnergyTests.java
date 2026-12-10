package com.enderio.test;

import com.enderio.machines.common.blockentity.capacitorbank.CapacitorTier;
import com.enderio.machines.common.blockentity.solar.SolarPanelBlockEntity;
import com.enderio.machines.common.blockentity.solar.SolarPanelTier;
import com.enderio.machines.common.init.MachineBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import team.reborn.energy.api.EnergyStorage;

public class EnergyTests implements FabricGameTest {
    private static final BlockPos SOLAR = new BlockPos(1, 2, 1);

    private static long energy(GameTestHelper helper, BlockPos pos) {
        EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), Direction.UP);
        EIOAssert.isTrue(storage != null, "no EnergyStorage at " + pos);
        return storage.getAmount();
    }

    private static void noonAndClearSky(GameTestHelper helper) {
        helper.getLevel().setDayTime(6000);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime")
    public void solarGeneratesAtNoon(GameTestHelper helper) {
        noonAndClearSky(helper);
        helper.setBlock(SOLAR, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.ENERGETIC).get());
        var panel = (SolarPanelBlockEntity) helper.getBlockEntity(SOLAR);

        helper.succeedWhen(() -> {
            EIOAssert.isTrue(panel.getGenerationRate() > 0, "generation rate at noon is 0");
            EIOAssert.isTrue(panel.isGenerating(), "solar panel with open sky is not generating");
            EIOAssert.isTrue(energy(helper, SOLAR) > 0, "solar panel stored no energy");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "energy_daytime")
    public void solarPushesIntoCapacitorBank(GameTestHelper helper) {
        noonAndClearSky(helper);
        BlockPos bank = SOLAR.below();
        helper.setBlock(bank, MachineBlocks.CAPACITOR_BANKS.get(CapacitorTier.BASIC).get());
        helper.setBlock(SOLAR, MachineBlocks.SOLAR_PANELS.get(SolarPanelTier.ENERGETIC).get());

        helper.succeedWhen(() -> EIOAssert.isTrue(energy(helper, bank) > 0, "capacitor bank under a solar panel received no energy"));
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void everyCapacitorBankTierAcceptsEnergy(GameTestHelper helper) {
        int x = 1;
        for (CapacitorTier tier : CapacitorTier.values()) {
            BlockPos pos = new BlockPos(x, 2, 1);
            x += 2;
            helper.setBlock(pos, MachineBlocks.CAPACITOR_BANKS.get(tier).get());
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), Direction.UP);
            EIOAssert.isTrue(storage != null, tier + " bank exposes no EnergyStorage");
            EIOAssert.isTrue(storage.supportsInsertion(), tier + " bank does not support insertion");
            try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter()) {
                long accepted = storage.insert(1000, tx);
                EIOAssert.isTrue(accepted > 0, tier + " bank accepted no energy (capacity " + storage.getCapacity() + ")");
                tx.commit();
            }
            EIOAssert.isTrue(storage.getAmount() > 0, tier + " bank stored nothing after commit");
        }
        helper.succeed();
    }
}
