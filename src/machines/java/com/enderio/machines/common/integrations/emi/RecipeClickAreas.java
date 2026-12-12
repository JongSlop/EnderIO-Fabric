package com.enderio.machines.common.integrations.emi;

import com.enderio.core.client.gui.screen.EIOScreen;
import com.enderio.machines.client.gui.screen.AlloySmelterScreen;
import com.enderio.machines.client.gui.screen.EnchanterScreen;
import com.enderio.machines.client.gui.screen.FluidTankScreen;
import com.enderio.machines.client.gui.screen.PrimitiveAlloySmelterScreen;
import com.enderio.machines.client.gui.screen.SagMillScreen;
import com.enderio.machines.client.gui.screen.SlicerScreen;
import com.enderio.machines.client.gui.screen.SoulBinderScreen;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;

import java.util.List;

/**
 * Clicking a machine's progress arrow opens its recipes in EMI, like JEI's recipe click areas did upstream.
 */
final class RecipeClickAreas {
    private record Area(Class<?> screen, int x, int y, int width, int height, EmiRecipeCategory category) {
        boolean contains(EIOScreen<?> screen, double mouseX, double mouseY) {
            double x = mouseX - screen.getGuiLeft() - this.x;
            double y = mouseY - screen.getGuiTop() - this.y;
            return x >= 0 && y >= 0 && x < width && y < height;
        }
    }

    // Positions from upstream's JEI plugin.
    private static final List<Area> AREAS = List.of(
        new Area(AlloySmelterScreen.class, 55, 35, 14, 14, MachinesEmiPlugin.ALLOY_SMELTING),
        new Area(AlloySmelterScreen.class, 103, 35, 14, 14, MachinesEmiPlugin.ALLOY_SMELTING),
        new Area(EnchanterScreen.class, 111, 35, 24, 17, MachinesEmiPlugin.ENCHANTING),
        new Area(FluidTankScreen.class, 62, 24, 15, 10, MachinesEmiPlugin.TANK),
        new Area(FluidTankScreen.class, 47, 40, 10, 9, MachinesEmiPlugin.TANK),
        new Area(FluidTankScreen.class, 98, 24, 15, 10, MachinesEmiPlugin.TANK),
        new Area(FluidTankScreen.class, 119, 40, 10, 9, MachinesEmiPlugin.TANK),
        new Area(PrimitiveAlloySmelterScreen.class, 79, 35, 24, 17, MachinesEmiPlugin.ALLOY_SMELTING),
        new Area(SagMillScreen.class, 80, 31, 16, 24, MachinesEmiPlugin.SAG_MILLING),
        new Area(SlicerScreen.class, 103, 49, 24, 16, MachinesEmiPlugin.SLICING),
        new Area(SoulBinderScreen.class, 80, 34, 24, 17, MachinesEmiPlugin.SOUL_BINDING));

    private static boolean registered;

    private RecipeClickAreas() {
    }

    /** EMI calls plugins again on every reload; the screen hook must only be added once. */
    static void register() {
        if (registered) {
            return;
        }
        registered = true;

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof EIOScreen<?> eioScreen)) {
                return;
            }
            List<Area> areas = AREAS.stream().filter(area -> area.screen().isInstance(screen)).toList();
            if (areas.isEmpty()) {
                return;
            }
            ScreenMouseEvents.allowMouseClick(screen).register((s, mouseX, mouseY, button) -> {
                for (Area area : areas) {
                    if (area.contains(eioScreen, mouseX, mouseY)) {
                        EmiApi.displayRecipeCategory(area.category());
                        return false;
                    }
                }
                return true;
            });
        });
    }
}
