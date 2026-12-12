package com.enderio.machines.common.integrations.emi;

import com.enderio.EnderIO;
import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.integrations.emi.EIOEmiRecipe;
import com.enderio.base.common.item.tool.SoulVialItem;
import com.enderio.base.common.lang.EIOLang;
import com.enderio.base.common.util.GrindingBallManager;
import com.enderio.api.transfer.FluidUnits;
import com.enderio.core.common.recipes.CountedIngredient;
import com.enderio.machines.common.init.MachineBlocks;
import com.enderio.machines.common.init.MachineRecipes;
import com.enderio.machines.common.recipe.AlloySmeltingRecipe;
import com.enderio.machines.common.recipe.EnchanterRecipe;
import com.enderio.machines.common.recipe.MachineRecipe;
import com.enderio.machines.common.recipe.SagMillingRecipe;
import com.enderio.machines.common.recipe.SlicingRecipe;
import com.enderio.machines.common.recipe.SoulBindingRecipe;
import com.enderio.machines.common.recipe.TankRecipe;
import com.enderio.machines.common.souldata.EngineSoul;
import com.enderio.machines.common.souldata.SoulDataReloadListener;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * EMI support for EnderIO machines. Replaces the JEI plugin: every machine recipe type, soul engine fuels, and the
 * machines as workstations.
 */
public class MachinesEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory ALLOY_SMELTING = category("alloy_smelting", MachineBlocks.ALLOY_SMELTER.get());
    public static final EmiRecipeCategory SAG_MILLING = category("sag_milling", MachineBlocks.SAG_MILL.get());
    public static final EmiRecipeCategory SLICING = category("slicing", MachineBlocks.SLICE_AND_SPLICE.get());
    public static final EmiRecipeCategory SOUL_BINDING = category("soul_binding", MachineBlocks.SOUL_BINDER.get());
    public static final EmiRecipeCategory ENCHANTING = category("enchanting", MachineBlocks.ENCHANTER.get());
    public static final EmiRecipeCategory TANK = category("tank", MachineBlocks.FLUID_TANK.get());
    public static final EmiRecipeCategory SOUL_ENGINE = category("soul_engine", MachineBlocks.SOUL_ENGINE.get());

    private static EmiRecipeCategory category(String name, ItemLike icon) {
        return new EmiRecipeCategory(EnderIO.loc(name), EmiStack.of(icon));
    }

    @Override
    public void register(EmiRegistry registry) {
        RegistryAccess access = Minecraft.getInstance().level.registryAccess();
        var recipes = registry.getRecipeManager();

        for (EmiRecipeCategory category : List.of(ALLOY_SMELTING, SAG_MILLING, SLICING, SOUL_BINDING, ENCHANTING, TANK, SOUL_ENGINE)) {
            registry.addCategory(category);
        }
        registry.addWorkstation(ALLOY_SMELTING, EmiStack.of(MachineBlocks.ALLOY_SMELTER.get()));
        registry.addWorkstation(ALLOY_SMELTING, EmiStack.of(MachineBlocks.PRIMITIVE_ALLOY_SMELTER.get()));
        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(MachineBlocks.ALLOY_SMELTER.get()));
        registry.addWorkstation(SAG_MILLING, EmiStack.of(MachineBlocks.SAG_MILL.get()));
        registry.addWorkstation(SLICING, EmiStack.of(MachineBlocks.SLICE_AND_SPLICE.get()));
        registry.addWorkstation(SOUL_BINDING, EmiStack.of(MachineBlocks.SOUL_BINDER.get()));
        registry.addWorkstation(ENCHANTING, EmiStack.of(MachineBlocks.ENCHANTER.get()));
        registry.addWorkstation(TANK, EmiStack.of(MachineBlocks.FLUID_TANK.get()));
        registry.addWorkstation(TANK, EmiStack.of(MachineBlocks.PRESSURIZED_FLUID_TANK.get()));
        registry.addWorkstation(SOUL_ENGINE, EmiStack.of(MachineBlocks.SOUL_ENGINE.get()));

        for (AlloySmeltingRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.ALLOY_SMELTING.type().get())) {
            registry.addRecipe(new EIOEmiRecipe(ALLOY_SMELTING, recipe.getId(), recipe.getInputs().stream().map(MachinesEmiPlugin::counted).toList(),
                List.of(), results(recipe, access), List.of(energy(recipe.getBaseEnergyCost()))));
        }

        EmiIngredient grindingBalls = EmiIngredient.of(GrindingBallManager.getGrindingBalls().stream().map(EmiStack::of).toList());
        for (SagMillingRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.SAG_MILLING.type().get())) {
            List<EmiStack> outputs = new ArrayList<>();
            for (SagMillingRecipe.OutputItem output : recipe.getOutputs()) {
                EmiStack stack = EmiStack.of(output.getItemStack());
                if (!stack.isEmpty()) {
                    outputs.add(output.chance() < 1 ? stack.setChance(output.chance()) : stack);
                }
            }
            registry.addRecipe(new EIOEmiRecipe(SAG_MILLING, recipe.getId(), List.of(EmiIngredient.of(recipe.getInput())),
                recipe.getBonusType().useGrindingBall() ? List.of(grindingBalls) : List.of(), outputs, List.of(energy(recipe.getBaseEnergyCost()))));
        }

        // The slicer needs an axe and shears in its tool slots.
        List<EmiIngredient> slicerTools = List.of(EmiIngredient.of(ItemTags.AXES), EmiIngredient.of(ConventionalItemTags.SHEARS));
        for (SlicingRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.SLICING.type().get())) {
            registry.addRecipe(new EIOEmiRecipe(SLICING, recipe.getId(), recipe.getInputs().stream().map(EmiIngredient::of).toList(),
                slicerTools, results(recipe, access), List.of(energy(recipe.getBaseEnergyCost()))));
        }

        for (SoulBindingRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.SOUL_BINDING.type().get())) {
            registry.addRecipe(new EIOEmiRecipe(SOUL_BINDING, recipe.getId(),
                List.of(EmiIngredient.of(soulVialsFor(recipe).stream().map(EmiStack::of).toList()), EmiIngredient.of(recipe.getInput())), List.of(),
                Stream.concat(Stream.of(EmiStack.of(EIOItems.EMPTY_SOUL_VIAL.get())), results(recipe, access).stream()).toList(),
                List.of(energy(recipe.getBaseEnergyCost()), Component.translatable("container.enchant.level.requirement", recipe.getExpCost()))));
        }

        EmiIngredient lapis = EmiIngredient.of(ConventionalItemTags.LAPIS);
        for (EnchanterRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.ENCHANTING.type().get())) {
            for (int level = 1; level <= recipe.getEnchantment().getMaxLevel(); level++) {
                CountedIngredient input = recipe.getInput();
                ResourceLocation id = new ResourceLocation(recipe.getId().getNamespace(), "/" + recipe.getId().getPath() + "/level_" + level);
                registry.addRecipe(new EIOEmiRecipe(ENCHANTING, id,
                    List.of(EmiStack.of(Items.WRITABLE_BOOK), EmiIngredient.of(input.ingredient(), (long) input.count() * level),
                        lapis.copy().setAmount(recipe.getLapisForLevel(level))),
                    List.of(), List.of(EmiStack.of(recipe.getBookForLevel(level))),
                    List.of(Component.translatable("container.enchant.level.requirement", recipe.getXPCostForLevel(level)))));
            }
        }

        for (TankRecipe recipe : recipes.getAllRecipesFor(MachineRecipes.TANK.type().get())) {
            EmiStack fluid = EmiStack.of(recipe.getFluid().getFluid(), recipe.getFluid().getAmount());
            List<EmiIngredient> inputs = recipe.isEmptying() ? List.of(EmiIngredient.of(recipe.getInput())) : List.of(EmiIngredient.of(recipe.getInput()), fluid);
            List<EmiStack> outputs = recipe.isEmptying() ? List.of(EmiStack.of(recipe.getOutput()), fluid) : List.of(EmiStack.of(recipe.getOutput()));
            registry.addRecipe(new EIOEmiRecipe(TANK, recipe.getId(), inputs, List.of(), outputs, List.of()));
        }

        for (EngineSoul.SoulData soul : EngineSoul.ENGINE.map.values()) {
            ItemStack vial = new ItemStack(EIOItems.FILLED_SOUL_VIAL.get());
            SoulVialItem.setEntityType(vial, soul.entitytype());
            ResourceLocation id = EnderIO.loc("/soul_engine/" + soul.entitytype().getNamespace() + "/" + soul.entitytype().getPath());
            registry.addRecipe(new EIOEmiRecipe(SOUL_ENGINE, id, List.of(EmiStack.of(vial), soulFuel(soul.fluid())), List.of(), List.of(),
                List.of(Component.literal(soul.powerpermb() + " µI/mB, " + soul.tickpermb() + " ticks/mB"))));
        }

        // Spawners and soul engines carry the entity in NBT.
        registry.setDefaultComparison(MachineBlocks.POWERED_SPAWNER.get().asItem(), Comparison.compareNbt());
        registry.setDefaultComparison(MachineBlocks.SOUL_ENGINE.get().asItem(), Comparison.compareNbt());

        // Drag stacks from EMI into ghost slots (crafter grid, soul binder and enchanter samples, ...).
        dev.emi.emi.api.EmiDragDropHandler<com.enderio.machines.client.gui.screen.MachineScreen<?>> ghostSlots =
            new dev.emi.emi.api.EmiDragDropHandler.SlotBased<>(
                (screen, slot) -> slot instanceof com.enderio.machines.common.menu.GhostMachineSlot && slot.isActive(),
                (screen, slot, ingredient) -> {
                    var stack = ingredient.getEmiStacks().isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : ingredient.getEmiStacks().get(0).getItemStack();
                    if (!stack.isEmpty() && slot.mayPlace(stack)) {
                        slot.safeInsert(stack.copy());
                        com.enderio.core.common.network.CoreNetwork.sendToServer(
                            new com.enderio.base.common.network.C2SSetItemFilterSlot(screen.getMenu().containerId, slot.index, stack));
                    }
                });
        // EMI matches handlers by exact screen class, so check the type ourselves.
        registry.addGenericDragDropHandler(new dev.emi.emi.api.EmiDragDropHandler<>() {
            @Override
            public boolean dropStack(net.minecraft.client.gui.screens.Screen screen, EmiIngredient stack, int x, int y) {
                return screen instanceof com.enderio.machines.client.gui.screen.MachineScreen<?> machineScreen && ghostSlots.dropStack(machineScreen, stack, x, y);
            }

            @Override
            public void render(net.minecraft.client.gui.screens.Screen screen, EmiIngredient dragged, net.minecraft.client.gui.GuiGraphics draw,
                int mouseX, int mouseY, float delta) {
                if (screen instanceof com.enderio.machines.client.gui.screen.MachineScreen<?> machineScreen) {
                    ghostSlots.render(machineScreen, dragged, draw, mouseX, mouseY, delta);
                }
            }
        });

        RecipeClickAreas.register();
    }

    /**
     * Machine recipes report their results through getResultStacks; their getResultItem is always empty.
     */
    private static List<EmiStack> results(MachineRecipe<?> recipe, RegistryAccess access) {
        return recipe.getResultStacks(access).stream()
            .map(output -> output.isFluid()
                ? EmiStack.of(output.getFluid().getFluid(), output.getFluid().getAmount())
                : EmiStack.of(output.getItem()))
            .filter(stack -> !stack.isEmpty())
            .toList();
    }

    private static EmiIngredient counted(CountedIngredient ingredient) {
        return EmiIngredient.of(ingredient.ingredient(), ingredient.count());
    }

    private static Component energy(int amount) {
        // EIOLang.ENERGY_AMOUNT is "%s µI"; reuse its key with the formatted amount.
        String key = ((TranslatableContents) EIOLang.ENERGY_AMOUNT.getContents()).getKey();
        return Component.translatable(key, String.format("%,d", amount));
    }

    /** Soul engine fuel: a fluid id, or a fluid tag written as "#namespace:path", shown per bucket. */
    private static EmiIngredient soulFuel(String fluid) {
        long amount = FluidUnits.BUCKET;
        if (fluid.startsWith("#")) {
            return EmiIngredient.of(TagKey.create(Registries.FLUID, new ResourceLocation(fluid.substring(1))), amount);
        }
        Fluid value = BuiltInRegistries.FLUID.get(new ResourceLocation(fluid));
        return EmiStack.of(value, amount);
    }

    /** The filled soul vials a soul binding recipe accepts. */
    private static List<ItemStack> soulVialsFor(SoulBindingRecipe recipe) {
        List<ResourceLocation> entities;
        if (recipe.getEntityType() != null) {
            entities = List.of(recipe.getEntityType());
        } else if (recipe.getMobCategory() != null) {
            entities = BuiltInRegistries.ENTITY_TYPE.stream().filter(type -> type.getCategory() == recipe.getMobCategory())
                .map(BuiltInRegistries.ENTITY_TYPE::getKey).toList();
        } else if (recipe.getSouldata() != null) {
            var soulData = SoulDataReloadListener.fromString(recipe.getSouldata());
            entities = BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(soulData.map::containsKey).toList();
        } else {
            return SoulVialItem.getAllFilled();
        }
        return entities.stream().map(entity -> {
            ItemStack vial = new ItemStack(EIOItems.FILLED_SOUL_VIAL.get());
            SoulVialItem.setEntityType(vial, entity);
            return vial;
        }).toList();
    }
}
