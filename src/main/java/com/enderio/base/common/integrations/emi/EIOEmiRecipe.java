package com.enderio.base.common.integrations.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The one layout all EnderIO recipe pages share: inputs, then catalysts (tools, grinding balls), an arrow, the
 * outputs, and text lines (energy, XP, ...) below.
 */
public class EIOEmiRecipe extends BasicEmiRecipe {
    private static final int SLOT = 18;
    private static final int ARROW_WIDTH = 24;
    private static final int LINE_HEIGHT = 10;

    private final List<Component> lines;

    public EIOEmiRecipe(EmiRecipeCategory category, ResourceLocation id, List<EmiIngredient> inputs, List<EmiIngredient> catalysts,
        List<EmiStack> outputs, List<Component> lines) {
        super(category, id, 0, 0);
        this.inputs = inputs;
        this.catalysts = catalysts;
        this.outputs = outputs;
        this.lines = lines;

        int slotsWidth = (inputs.size() + catalysts.size() + outputs.size()) * SLOT + ARROW_WIDTH + 8;
        int textWidth = lines.stream().mapToInt(line -> Minecraft.getInstance().font.width(line)).max().orElse(0);
        this.width = Math.max(slotsWidth, textWidth);
        this.height = SLOT + (lines.isEmpty() ? 0 : 2 + lines.size() * LINE_HEIGHT);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int x = 0;
        for (EmiIngredient input : inputs) {
            widgets.addSlot(input, x, 0);
            x += SLOT;
        }
        for (EmiIngredient catalyst : catalysts) {
            widgets.addSlot(catalyst, x, 0).catalyst(true);
            x += SLOT;
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, x + 3, 1);
        x += ARROW_WIDTH + 8;
        for (EmiStack output : outputs) {
            widgets.addSlot(output, x, 0).recipeContext(this);
            x += SLOT;
        }
        int y = SLOT + 2;
        for (Component line : lines) {
            widgets.addText(line, 0, y, 0x404040, false);
            y += LINE_HEIGHT;
        }
    }
}
