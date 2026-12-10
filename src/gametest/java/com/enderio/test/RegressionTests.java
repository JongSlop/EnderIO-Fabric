package com.enderio.test;

import com.enderio.EnderIO;
import io.github.fabricators_of_create.porting_lib.entity.events.LivingEntityEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

/**
 * Bugs found while running the port, so they stay fixed.
 */
public class RegressionTests implements FabricGameTest {
    /** EIOBaseEnchantment.canEnchant and Porting Lib's canApplyAtEnchantingTable hook used to recurse forever. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void enchantmentChecksTerminate(GameTestHelper helper) {
        List<ItemStack> stacks = List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.BOOK), new ItemStack(Items.STICK));
        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if (!BuiltInRegistries.ENCHANTMENT.getKey(enchantment).getNamespace().equals(EnderIO.MODID)) {
                continue;
            }
            for (ItemStack stack : stacks) {
                enchantment.canEnchant(stack);
            }
        }
        helper.succeed();
    }

    /** A natural spawn with no aversion obelisk nearby used to throw from Porting Lib's LazyOptional.map. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void naturalSpawnWithoutObelisk(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        Zombie zombie = EntityType.ZOMBIE.create(helper.getLevel());
        boolean blocked = LivingEntityEvents.CHECK_SPAWN.invoker().onCheckSpawn(zombie, helper.getLevel(), pos.getX(), pos.getY(), pos.getZ(), null, MobSpawnType.NATURAL);
        EIOAssert.isTrue(!blocked, "spawn blocked with no aversion obelisk around");
        helper.succeed();
    }

    /** Porting Lib's canReach reported a reach of 0, so every machine menu closed right after opening. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void machineMenuStaysOpenWithinReach(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, com.enderio.machines.common.init.MachineBlocks.ALLOY_SMELTER.get());
        var machine = (com.enderio.machines.common.blockentity.base.MachineBlockEntity) helper.getBlockEntity(pos);
        var player = helper.makeMockPlayer();

        BlockPos abs = helper.absolutePos(pos);
        player.setPos(abs.getX() + 0.5, abs.getY(), abs.getZ() + 3.5); // 3 blocks away: normal reach
        EIOAssert.isTrue(machine.stillValid(player), "menu must stay valid 3 blocks away");

        player.setPos(abs.getX() + 0.5, abs.getY(), abs.getZ() + 20.5);
        EIOAssert.isTrue(!machine.stillValid(player), "menu must close 20 blocks away");
        helper.succeed();
    }
}
