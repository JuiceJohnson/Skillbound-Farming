package com.joeym.skillbound.mixin;

import com.joeym.skillbound.gameplay.FarmingXpHandler;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class FarmingBlockPlacementMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void skillbound$recordFarmingPlacement(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (!cir.getReturnValue().isAccepted()
            || !(context.getPlayer() instanceof ServerPlayerEntity player)
            || !(context.getWorld() instanceof ServerWorld world)) {
            return;
        }
        BlockState state = world.getBlockState(context.getBlockPos());
        FarmingXpHandler.onBlockPlaced(player, state);
    }
}
