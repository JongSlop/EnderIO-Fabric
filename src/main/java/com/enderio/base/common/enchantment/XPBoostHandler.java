package com.enderio.base.common.enchantment;

import com.enderio.base.common.init.EIOEnchantments;
import com.google.common.base.Throwables;
import io.github.fabricators_of_create.porting_lib.block.CustomExpBlock;
import io.github.fabricators_of_create.porting_lib.entity.events.LivingEntityEvents;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class XPBoostHandler {
    private static final String NBT_KEY = "EnderIOXpBoostLevel";

    public static void register() {
        LivingEntityEvents.EXPERIENCE_DROP.register(XPBoostHandler::handleExperienceDrop);
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> handleArrowFire(entity));
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> handleBlockBreak(level, player, pos, state));
    }

    private static int handleExperienceDrop(int droppedExperience, @Nullable Player attackingPlayer, LivingEntity entity) {
        if (attackingPlayer != null) {
            DamageSource lastDamageSource = entity.getLastDamageSource();

            int xpBoost = 0;
            if (lastDamageSource != null && lastDamageSource.getDirectEntity() instanceof Arrow arrow) {
                CompoundTag tag = arrow.getCustomData();
                if (tag.contains(NBT_KEY) && tag.getInt(NBT_KEY) >= 0) {
                    int level = tag.getInt(NBT_KEY);

                    // This makes the safe assumption that the attacking player is the one who dealt the last bow shot.
                    xpBoost = getXPBoost(entity, level);
                }
            } else {
                xpBoost = getXPBoost(entity, attackingPlayer);
            }

            if (xpBoost > 0) {
                return droppedExperience + xpBoost;
            }
        }
        return droppedExperience;
    }

    private static void handleArrowFire(Entity entity) {
        if (entity instanceof Arrow arrow && arrow.getOwner() != null && !arrow.getCustomData().contains(NBT_KEY)) {
            arrow.getCustomData().putInt(NBT_KEY, getXPBoostLevel(arrow.getOwner()));
        }
    }

    private static void handleBlockBreak(Level level, Player player, BlockPos pos, BlockState state) {
        int boostLevel = getXPBoostLevel(player);

        if (boostLevel >= 0) {
            final int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, player.getMainHandItem());
            final int xp = getExpDrop(state, level, RandomSource.create(), pos, fortune);
            if (xp > 0) {
                level.addFreshEntity(new ExperienceOrb(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, getXPBoost(xp, boostLevel)));
            }
        }
    }

    /**
     * The experience a block drops when mined without silk touch (Forge had this on every block).
     */
    private static int getExpDrop(BlockState state, Level level, RandomSource random, BlockPos pos, int fortune) {
        if (state.getBlock() instanceof CustomExpBlock custom) {
            return custom.getExpDrop(state, level, random, pos, fortune, 0);
        }
        if (state.getBlock() instanceof DropExperienceBlock dropExperience) {
            return dropExperience.xpRange.sample(random);
        }
        if (state.getBlock() instanceof RedStoneOreBlock) {
            return 1 + random.nextInt(5);
        }
        if (state.getBlock() instanceof SpawnerBlock) {
            return 15 + random.nextInt(15) + random.nextInt(15);
        }
        if (state.getBlock() instanceof SculkSensorBlock || state.getBlock() instanceof SculkCatalystBlock || state.getBlock() instanceof SculkShriekerBlock) {
            return 5;
        }
        return 0;
    }

    private static int getXPBoost(LivingEntity killed, Player player) {
        return getXPBoost(killed, getXPBoostLevel(player));
    }

    private static int getXPBoost(LivingEntity killed, int level) {
        if (level >= 0) {
            try {
                int xp = killed.getExperienceReward();
                return getXPBoost(xp, level);
            } catch (Exception e) {
                Throwables.throwIfUnchecked(e);
            }
        }
        return 0;
    }

    private static int getXPBoost(int xp, int level) {
        return Math.round(xp * ((float) Math.log10(level + 1) * 2));
    }

    private static int getXPBoostLevel(Entity entity) {
        if (entity instanceof Player player && !(player instanceof FakePlayer)) {
            ItemStack weapon = player.getMainHandItem();
            if (weapon.isEmpty()) {
                return -1;
            }

            int result = -1;

            for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(weapon).entrySet()) {
                if (entry.getKey() == Enchantments.SILK_TOUCH) {
                    return -1;
                }
                if (entry.getKey() == EIOEnchantments.XP_BOOST.get()) {
                    result = entry.getValue();
                }
            }
            return result;
        }
        return -1;
    }
}
