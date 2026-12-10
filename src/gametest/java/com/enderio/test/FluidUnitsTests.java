package com.enderio.test;

import com.enderio.api.transfer.FluidUnits;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class FluidUnitsTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void constantsMatchFabric(GameTestHelper helper) {
        EIOAssert.equal(helper, FluidConstants.BUCKET, FluidUnits.BUCKET, "bucket");
        EIOAssert.equal(helper, FluidConstants.BUCKET / 1000, FluidUnits.DROPLETS_PER_MB, "droplets per mB");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void conversions(GameTestHelper helper) {
        EIOAssert.equal(helper, 81L, FluidUnits.fromMb(1), "1 mB");
        EIOAssert.equal(helper, 333L, FluidUnits.toMb(FluidConstants.BOTTLE), "bottle rounds down");
        EIOAssert.equal(helper, 0L, FluidUnits.toMb(80), "80 droplets");
        EIOAssert.equal(helper, 1000L, FluidUnits.toMb(FluidUnits.fromMb(1000)), "round trip");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void formatting(GameTestHelper helper) {
        EIOAssert.equal(helper, "0", FluidUnits.formatMb(0), "empty");
        EIOAssert.equal(helper, "1,000", FluidUnits.formatMb(FluidConstants.BUCKET), "bucket");
        EIOAssert.equal(helper, "333.33", FluidUnits.formatMb(FluidConstants.BOTTLE), "bottle");
        EIOAssert.equal(helper, "0.01", FluidUnits.formatMb(1), "one droplet must not show as 0");
        EIOAssert.equal(helper, "999.98", FluidUnits.formatMb(FluidConstants.BUCKET - 1), "nearly full must not show as full");
        helper.succeed();
    }
}
