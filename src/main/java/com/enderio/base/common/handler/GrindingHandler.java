package com.enderio.base.common.handler;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import com.enderio.EnderIO;
import com.enderio.base.common.init.EIOItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import io.github.fabricators_of_create.porting_lib.tags.Tags;

public class GrindingHandler {
    public static void register() {
        UseBlockCallback.EVENT.register(GrindingHandler::onRightClickBlock);
    }

    private static InteractionResult onRightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        //Server Side Only
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        if (!player.isCrouching()) {
            return InteractionResult.PASS;
        }

        BlockState target = level.getBlockState(hitResult.getBlockPos());
        if (!(target.is(Blocks.GRINDSTONE) || target.is(Tags.Blocks.OBSIDIAN) || target.is(Blocks.CRYING_OBSIDIAN))) {
            return InteractionResult.PASS;
        }

        ItemStack mainhand = player.getMainHandItem();
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.is(Items.FLINT)) {
            return InteractionResult.PASS;
        }

        if (mainhand.is(Items.DEEPSLATE) || mainhand.is(Items.COBBLED_DEEPSLATE)) {
            mainhand.shrink(1);
            // Grindstone consumes Flint 33% of the time
            if (target.is(Blocks.GRINDSTONE) && RandomSource.create().nextInt(3) == 0) {
                offhand.shrink(1);
            }
            int output = 1;
            // Crying Obsidian has a 33% chance to double the output
            if (target.is(Blocks.CRYING_OBSIDIAN) && RandomSource.create().nextInt(3) == 0) {
                output = 2;
            }
            player.addItem(new ItemStack(EIOItems.GRAINS_OF_INFINITY.get(), output));
            return InteractionResult.SUCCESS;
        } else if (mainhand.is(Items.COAL) && mainhand.getCount() >= 3) {
            int cost = 3;
            // Crying Obsidian had a 33% chance to only consume 1 coal instead of 3
            if (target.is(Blocks.CRYING_OBSIDIAN) && RandomSource.create().nextInt(3) == 0) {
                cost = 1;
            }
            mainhand.shrink(cost);
            // Grindstone consumes Flint 33% of the time
            if (target.is(Blocks.GRINDSTONE) && RandomSource.create().nextInt(3) == 0) {
                offhand.shrink(1);
            }
            player.addItem(new ItemStack(EIOItems.POWDERED_COAL.get(), 1));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
