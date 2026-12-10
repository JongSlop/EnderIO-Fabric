package com.enderio.test;

import com.enderio.base.common.init.EIOItems;
import com.enderio.base.common.item.misc.BrokenSpawnerItem;
import com.enderio.base.common.item.tool.SoulVialItem;
import com.enderio.machines.common.blockentity.PoweredSpawnerBlockEntity;
import com.enderio.machines.common.blockentity.base.PoweredMachineBlockEntity;
import com.enderio.machines.common.init.MachineBlocks;
import com.enderio.machines.common.io.energy.MachineEnergyStorage;
import io.github.fabricators_of_create.porting_lib.entity.events.LivingEntityEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SoulSpawnerLootTests implements FabricGameTest {
    private static final ResourceLocation ZOMBIE = BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ZOMBIE);

    /** Places a machine, gives it a basic capacitor when it takes one, and fills its energy. */
    static PoweredMachineBlockEntity powered(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block);
        var machine = (PoweredMachineBlockEntity) helper.getBlockEntity(pos);
        if (machine.getInventoryLayout().supportsCapacitor()) {
            machine.getInventory().setStackInSlot(machine.getInventoryLayout().getCapacitorSlot(), new ItemStack(EIOItems.BASIC_CAPACITOR.get()));
        }
        var energy = (MachineEnergyStorage) machine.getEnergyStorage();
        energy.setEnergyStored(energy.getMaxEnergyStored());
        return machine;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void soulVialCapturesAndReleases(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(EIOItems.EMPTY_SOUL_VIAL.get()));

        player.interactOn(zombie, InteractionHand.MAIN_HAND);
        ItemStack filled = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!filled.is(EIOItems.FILLED_SOUL_VIAL.get())) {
            // The filled vial may have gone to the inventory instead of the hand.
            filled = player.getInventory().items.stream().filter(s -> s.is(EIOItems.FILLED_SOUL_VIAL.get())).findFirst().orElse(ItemStack.EMPTY);
        }
        EIOAssert.isTrue(filled.is(EIOItems.FILLED_SOUL_VIAL.get()), "no filled soul vial after catching");
        EIOAssert.equal(helper, ZOMBIE, SoulVialItem.getEntityData(filled).flatMap(d -> d.getEntityType()).orElse(null), "captured entity type");
        EIOAssert.isTrue(zombie.isRemoved(), "captured zombie is still in the world");

        helper.setBlock(new BlockPos(3, 1, 1), Blocks.STONE);
        ConduitNetworkTests.rightClick(helper, player, filled, new BlockPos(3, 1, 1), Direction.UP);
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityType.ZOMBIE));
    }

    private static void placeZombieSpawner(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, Blocks.SPAWNER);
        ((SpawnerBlockEntity) helper.getBlockEntity(pos)).setEntityId(EntityType.ZOMBIE, helper.getLevel().getRandom());
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void brokenSpawnerDropsWhenMined(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        placeZombieSpawner(helper, pos);
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));

        player.gameMode.destroyBlock(helper.absolutePos(pos));

        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(2));
        EIOAssert.isTrue(drops.stream().anyMatch(drop -> drop.getItem().is(EIOItems.BROKEN_SPAWNER.get())
            && BrokenSpawnerItem.getEntityType(drop.getItem()).map(ZOMBIE::equals).orElse(false)), "no broken zombie spawner dropped: " + drops);
        helper.succeed();
    }

    /** Upstream 5ddbbabc4: loot without a BLOCK_ENTITY parameter (other mods' block breakers) must not crash. */
    @GameTest(template = EMPTY_STRUCTURE)
    public void brokenSpawnerLootWithoutBlockEntityParameter(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        placeZombieSpawner(helper, pos);
        var params = new LootParams.Builder(helper.getLevel())
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(pos)))
            .withParameter(LootContextParams.TOOL, new ItemStack(Items.DIAMOND_PICKAXE));
        List<ItemStack> drops = helper.getBlockState(pos).getDrops(params);
        EIOAssert.isTrue(drops.stream().noneMatch(stack -> stack.is(EIOItems.BROKEN_SPAWNER.get())), "broken spawner dropped without spawner data");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 2400)
    public void poweredSpawnerSpawnsItsEntity(GameTestHelper helper) {
        var spawner = (PoweredSpawnerBlockEntity) powered(helper, new BlockPos(1, 2, 1), MachineBlocks.POWERED_SPAWNER.get());
        spawner.setEntityType(ZOMBIE);
        helper.succeedWhen(() -> {
            // Keep it powered: the spawn costs more than one buffer of energy for some mobs.
            var energy = (MachineEnergyStorage) spawner.getEnergyStorage();
            energy.setEnergyStored(energy.getMaxEnergyStored());
            EIOAssert.isTrue(!helper.getLevel().getEntitiesOfClass(Zombie.class, new AABB(helper.absolutePos(new BlockPos(1, 2, 1))).inflate(10)).isEmpty(),
                "no zombie yet; progress " + spawner.getSpawnProgress() + ", states " + spawner.getMachineStates());
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void aversionObeliskBlocksNaturalSpawnsInRange(GameTestHelper helper) {
        BlockPos obelisk = new BlockPos(1, 2, 1);
        var machine = powered(helper, obelisk, MachineBlocks.AVERSION_OBELISK.get());

        helper.runAfterDelay(5, () -> {
            BlockPos near = helper.absolutePos(obelisk.east(2));
            BlockPos far = helper.absolutePos(obelisk).offset(200, 0, 0);
            Zombie zombie = EntityType.ZOMBIE.create(helper.getLevel());
            int energyBefore = machine.getEnergyStorage().getEnergyStored();
            boolean nearBlocked = LivingEntityEvents.CHECK_SPAWN.invoker().onCheckSpawn(zombie, helper.getLevel(), near.getX(), near.getY(), near.getZ(), null, MobSpawnType.NATURAL);
            // Blocking a spawn costs energy (it used to be simulated only, so it was free).
            EIOAssert.equal(helper, com.enderio.machines.common.config.MachinesConfig.COMMON.ENERGY.AVERSION_USAGE.get(),
                energyBefore - machine.getEnergyStorage().getEnergyStored(), "energy used to block one spawn");
            boolean farBlocked = LivingEntityEvents.CHECK_SPAWN.invoker().onCheckSpawn(zombie, helper.getLevel(), far.getX(), far.getY(), far.getZ(), null, MobSpawnType.NATURAL);
            boolean spawnerBlocked = LivingEntityEvents.CHECK_SPAWN.invoker().onCheckSpawn(zombie, helper.getLevel(), near.getX(), near.getY(), near.getZ(), null, MobSpawnType.SPAWNER);
            EIOAssert.isTrue(nearBlocked, "natural spawn next to a powered aversion obelisk was allowed");
            EIOAssert.isTrue(!farBlocked, "natural spawn far from the obelisk was blocked");
            EIOAssert.isTrue(!spawnerBlocked, "aversion obelisk blocked a spawner spawn (only natural spawns are affected)");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 200)
    public void vacuumChestPullsInItems(GameTestHelper helper) {
        BlockPos chest = new BlockPos(1, 2, 1);
        helper.setBlock(chest, MachineBlocks.VACUUM_CHEST.get());
        helper.spawnItem(Items.DIAMOND, 4.5f, 2.5f, 1.5f);

        helper.succeedWhen(() -> {
            var storage = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(chest), Direction.UP);
            EIOAssert.isTrue(storage != null && StorageUtilCompat.amount(storage, ItemVariant.of(Items.DIAMOND)) == 1, "vacuum chest did not collect the diamond");
        });
    }
}
