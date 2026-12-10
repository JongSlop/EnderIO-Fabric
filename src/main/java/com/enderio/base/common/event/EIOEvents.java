package com.enderio.base.common.event;

import com.enderio.base.common.advancement.UseGliderAdvancementBenefit;
import com.enderio.base.common.enchantment.SoulBoundHandler;
import com.enderio.base.common.enchantment.XPBoostHandler;
import com.enderio.base.common.handler.FireCraftingHandler;
import com.enderio.base.common.handler.GrindingHandler;
import com.enderio.base.common.hangglider.PlayerMovementHandler;
import com.enderio.base.common.integrations.WrenchCompat;
import com.enderio.base.common.item.tool.SoulVialItem;
import com.enderio.base.common.travel.TravelSavedData;
import com.enderio.base.common.util.GrindingBallManager;

/**
 * Registers the base module's game event callbacks (Forge found these through annotations).
 */
public final class EIOEvents {
    private EIOEvents() {
    }

    public static void register() {
        SoulBoundHandler.register();
        XPBoostHandler.register();
        FireCraftingHandler.register();
        GrindingBallManager.register();
        GrindingHandler.register();
        TravelSavedData.register();
        UseGliderAdvancementBenefit.register();
        WrenchCompat.register();
        PlayerMovementHandler.register();
        SoulVialItem.register();
    }
}
