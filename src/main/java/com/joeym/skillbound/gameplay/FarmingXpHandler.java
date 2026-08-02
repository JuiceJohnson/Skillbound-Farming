package com.joeym.skillbound.gameplay;

import com.joeym.skillbound.api.ResourceDuplicateHooks;
import com.joeym.skillbound.skill.SkillType;
import com.joeym.skillbound.skill.SkillsService;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public final class FarmingXpHandler {
    private FarmingXpHandler() {
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register(FarmingXpHandler::onBlockBreak);
    }

    public static void onBlockPlaced(ServerPlayerEntity player, BlockState state) {
        int xp = getPlantingXp(state);
        if (xp > 0) {
            SkillsService.addXp(player, SkillType.FARMING, xp, "farming:action");
        }
    }

    public static void onBonemealApplied(ServerPlayerEntity player, BlockState before, BlockState after) {
        int xp = getBonemealGrowthXp(before, after);
        if (xp > 0) {
            SkillsService.addXp(player, SkillType.FARMING, xp, "farming:action");
        }
    }

    private static void onBlockBreak(
        World world,
        PlayerEntity player,
        BlockPos pos,
        BlockState state,
        BlockEntity blockEntity
    ) {
        if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return;
        }

        int xp = getHarvestXp(world, pos, state, blockEntity, serverPlayer);
        if (xp > 0) {
            SkillsService.addXp(serverPlayer, SkillType.FARMING, xp, "farming:action");
            maybeDropExtraHarvest(world, pos, state, blockEntity, serverPlayer);
        }
    }

    private static void maybeDropExtraHarvest(
        World world,
        BlockPos pos,
        BlockState state,
        BlockEntity blockEntity,
        ServerPlayerEntity player
    ) {
        double chance = ResourceDuplicateHooks.chance(player, SkillType.FARMING);
        if (chance <= 0.0 || player.getRandom().nextDouble() > chance) {
            return;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        List<ItemStack> drops = Block.getDroppedStacks(state, serverWorld, pos, blockEntity, player, player.getMainHandStack());
        if (drops.isEmpty()) {
            return;
        }

        ItemStack extra = drops.get(player.getRandom().nextInt(drops.size())).copy();
        if (extra.isEmpty()) {
            return;
        }

        extra.setCount(1);
        Block.dropStack(world, pos, extra);
    }

    private static int getPlantingXp(BlockState state) {
        Block block = state.getBlock();
        int requiredLevel = farmingRequirementForBlock(block);

        if (block instanceof SaplingBlock) {
            return xpFromRequirement(requiredLevel, 8, 4);
        }
        if (block instanceof CropBlock) {
            return xpFromRequirement(requiredLevel, 5, 6);
        }
        if (block instanceof NetherWartBlock || block instanceof CocoaBlock) {
            return xpFromRequirement(requiredLevel, 8, 5);
        }
        if (block instanceof SweetBerryBushBlock) {
            return xpFromRequirement(requiredLevel, 6, 6);
        }
        if (state.isOf(Blocks.SUGAR_CANE) || state.isOf(Blocks.CACTUS) || state.isOf(Blocks.BAMBOO)) {
            return xpFromRequirement(requiredLevel, 4, 8);
        }
        if (state.isOf(Blocks.MELON_STEM) || state.isOf(Blocks.PUMPKIN_STEM)) {
            return xpFromRequirement(requiredLevel, 6, 6);
        }

        return 0;
    }

    private static int getBonemealGrowthXp(BlockState before, BlockState after) {
        if (before == null || before.isAir()) {
            return 0;
        }

        Block beforeBlock = before.getBlock();
        int requiredLevel = farmingRequirementForBlock(beforeBlock);
        if (beforeBlock instanceof SaplingBlock) {
            int base = xpFromRequirement(requiredLevel, 10, 4);
            return after != null && !after.isOf(beforeBlock) ? base * 2 : base;
        }
        if (beforeBlock instanceof CropBlock) {
            return xpFromRequirement(requiredLevel, 7, 6);
        }
        if (beforeBlock instanceof NetherWartBlock || beforeBlock instanceof CocoaBlock) {
            return xpFromRequirement(requiredLevel, 9, 5);
        }
        if (beforeBlock instanceof SweetBerryBushBlock) {
            return xpFromRequirement(requiredLevel, 6, 6);
        }

        return 0;
    }

    private static int getHarvestXp(
        World world,
        BlockPos pos,
        BlockState state,
        BlockEntity blockEntity,
        ServerPlayerEntity player
    ) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return 0;
        }

        Block block = state.getBlock();

        if (block instanceof CropBlock cropBlock) {
            if (!cropBlock.isMature(state)) {
                return 0;
            }
            int requiredLevel = farmingRequirementForBlock(block);
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, cropProduceItem(block), xpFromRequirement(requiredLevel, 5, 5), xpFromRequirement(requiredLevel, 18, 3));
        }

        if (block instanceof NetherWartBlock) {
            if (state.get(NetherWartBlock.AGE) < 3) {
                return 0;
            }
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.NETHER_WART, 9, 26);
        }

        if (block instanceof CocoaBlock) {
            if (state.get(CocoaBlock.AGE) < 2) {
                return 0;
            }
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.COCOA_BEANS, 8, 24);
        }

        if (block instanceof SweetBerryBushBlock) {
            if (state.get(SweetBerryBushBlock.AGE) < 2) {
                return 0;
            }
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.SWEET_BERRIES, 8, 16);
        }

        if (state.isOf(Blocks.SUGAR_CANE)) {
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.SUGAR_CANE, 6, 6);
        }

        if (state.isOf(Blocks.CACTUS)) {
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.CACTUS, 6, 6);
        }

        if (state.isOf(Blocks.BAMBOO)) {
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.BAMBOO, 4, 4);
        }

        if (state.isOf(Blocks.MELON)) {
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.MELON_SLICE, 4, 18);
        }

        if (state.isOf(Blocks.PUMPKIN)) {
            return dropProduceXp(serverWorld, pos, state, blockEntity, player, Items.PUMPKIN, 18, 18);
        }

        return 0;
    }

    private static int farmingRequirementForBlock(Block block) {
        String id = Registries.BLOCK.getId(block).toString();
        Integer cropRequired = ProgressionConfig.get().cropFarmingLevels.get(id);
        if (cropRequired != null) {
            return cropRequired;
        }

        Integer treeRequired = ProgressionConfig.get().treeFarmingLevels.get(id);
        if (treeRequired != null) {
            return treeRequired;
        }

        return 1;
    }

    private static int xpFromRequirement(int requiredLevel, int base, int levelsPerXp) {
        int safeRequirement = Math.max(1, requiredLevel);
        return base + Math.max(0, safeRequirement - 1) / Math.max(1, levelsPerXp);
    }

    private static int dropProduceXp(
        ServerWorld world,
        BlockPos pos,
        BlockState state,
        BlockEntity blockEntity,
        ServerPlayerEntity player,
        Item produceItem,
        int xpPerItem,
        int fallbackXp
    ) {
        if (produceItem == null) {
            return fallbackXp;
        }

        List<ItemStack> drops = Block.getDroppedStacks(state, world, pos, blockEntity, player, player.getMainHandStack());
        int produceCount = 0;
        for (ItemStack stack : drops) {
            if (stack.isOf(produceItem)) {
                produceCount += stack.getCount();
            }
        }

        if (produceCount <= 0) {
            return fallbackXp;
        }
        return Math.max(fallbackXp, produceCount * xpPerItem);
    }

    private static Item cropProduceItem(Block block) {
        if (block == Blocks.WHEAT) {
            return Items.WHEAT;
        }
        if (block == Blocks.CARROTS) {
            return Items.CARROT;
        }
        if (block == Blocks.POTATOES) {
            return Items.POTATO;
        }
        if (block == Blocks.BEETROOTS) {
            return Items.BEETROOT;
        }
        return null;
    }
}
