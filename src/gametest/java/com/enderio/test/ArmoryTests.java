package com.enderio.test;

import com.enderio.armory.common.init.ArmoryItems;
import com.enderio.armory.common.item.darksteel.DarkSteelSwordItem;
import com.enderio.armory.common.item.darksteel.upgrades.DarkSteelUpgradeRegistry;
import com.enderio.armory.common.item.darksteel.upgrades.EmpoweredUpgrade;
import com.enderio.armory.common.item.darksteel.upgrades.ForkUpgrade;
import com.enderio.armory.common.item.darksteel.upgrades.SpoonUpgrade;
import com.enderio.armory.common.item.darksteel.upgrades.direct.DirectUpgrade;
import com.enderio.armory.common.item.darksteel.upgrades.explosive.ExplosivePenetrationUpgrade;
import com.enderio.armory.common.item.darksteel.upgrades.explosive.ExplosiveUpgrade;
import com.enderio.base.common.init.EIOBlocks;
import com.enderio.base.common.init.EIOItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;

/**
 * Upstream ships only the dark steel sword (pickaxe, axe and all upgrade items are commented out in ArmoryItems).
 * These cover the sword, and keep the dormant upgrade data safe to save and load.
 */
public class ArmoryTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void darkSteelSwordStats(GameTestHelper helper) {
        var sword = (DarkSteelSwordItem) ArmoryItems.DARK_STEEL_SWORD.get();
        EIOAssert.equal(helper, ArmoryItems.DARK_STEEL_TIER, sword.getTier(), "sword tier");
        EIOAssert.equal(helper, ArmoryItems.DARK_STEEL_TIER.getUses(), new ItemStack(sword).getMaxDamage(), "durability");
        EIOAssert.isTrue(ArmoryItems.DARK_STEEL_TIER.getRepairIngredient().test(new ItemStack(EIOItems.DARK_STEEL_INGOT.get())), "dark steel ingot does not repair it");
        // Same attack bonus as diamond, more durability (upstream values).
        EIOAssert.isTrue(sword.getDamage() >= ((net.minecraft.world.item.SwordItem) Items.DIAMOND_SWORD).getDamage(), "dark steel sword is weaker than diamond");
        EIOAssert.isTrue(new ItemStack(sword).getMaxDamage() > new ItemStack(Items.DIAMOND_SWORD).getMaxDamage(), "dark steel sword wears faster than diamond");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void darkSteelSwordHurtsAndWears(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArmoryItems.DARK_STEEL_SWORD.get()));
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 2, 2));
        float before = zombie.getHealth();

        player.attack(zombie);

        EIOAssert.isTrue(zombie.getHealth() < before, "zombie took no damage");
        EIOAssert.equal(helper, 1, player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), "sword wear after one hit");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void darkSteelSwordHeadDrops(GameTestHelper helper) {
        var level = helper.getLevel();
        EIOAssert.equal(helper, Items.ZOMBIE_HEAD, DarkSteelSwordItem.getSkull(EntityType.ZOMBIE.create(level)).map(ItemStack::getItem).orElse(null), "zombie head");
        EIOAssert.equal(helper, Items.SKELETON_SKULL, DarkSteelSwordItem.getSkull(EntityType.SKELETON.create(level)).map(ItemStack::getItem).orElse(null), "skeleton skull");
        EIOAssert.equal(helper, EIOBlocks.ENDERMAN_HEAD.asItem(), DarkSteelSwordItem.getSkull(EntityType.ENDERMAN.create(level)).map(ItemStack::getItem).orElse(null), "enderman head");
        EIOAssert.isTrue(DarkSteelSwordItem.getSkull(EntityType.COW.create(level)).isEmpty(), "cows have no head drop");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void everyUpgradeSurvivesSavingOnAnItem(GameTestHelper helper) {
        var registry = DarkSteelUpgradeRegistry.instance();
        for (String name : List.of(EmpoweredUpgrade.NAME, SpoonUpgrade.NAME, ForkUpgrade.NAME, DirectUpgrade.NAME, ExplosiveUpgrade.NAME, ExplosivePenetrationUpgrade.NAME)) {
            var upgrade = registry.createUpgrade(name);
            EIOAssert.isTrue(upgrade.isPresent(), "upgrade not registered: " + name);
            ItemStack stack = new ItemStack(ArmoryItems.DARK_STEEL_SWORD.get());
            registry.writeUpgradeToItemStack(stack, upgrade.get());

            // Through a full NBT copy, as when the item is saved and loaded.
            ItemStack reloaded = ItemStack.of(stack.save(new net.minecraft.nbt.CompoundTag()));
            EIOAssert.equal(helper, name, registry.readUpgradeFromStack(reloaded).map(u -> u.getName()).orElse(null), "upgrade after reload");
        }
        helper.succeed();
    }
}
