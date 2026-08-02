package com.joeym.skillbound.mixin;

import com.joeym.skillbound.gameplay.FarmingXpHandler;
import net.minecraft.block.BlockState;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
public class ProfessionsBoneMealItemMixin {
    @Unique
    private static final ThreadLocal<BlockState> SKILLBOUND_PROFESSIONS_BEFORE_STATE = new ThreadLocal<>();

    @Inject(method = "useOnBlock", at = @At("HEAD"))
    private void skillbound$captureProfessionState(
        ItemUsageContext context,
        CallbackInfoReturnable<ActionResult> cir
    ) {
        World world = context.getWorld();
        if (world.isClient) {
            SKILLBOUND_PROFESSIONS_BEFORE_STATE.remove();
            return;
        }
        SKILLBOUND_PROFESSIONS_BEFORE_STATE.set(world.getBlockState(context.getBlockPos()));
    }

    @Inject(method = "useOnBlock", at = @At("RETURN"))
    private void skillbound$awardFarmingXp(
        ItemUsageContext context,
        CallbackInfoReturnable<ActionResult> cir
    ) {
        BlockState before = SKILLBOUND_PROFESSIONS_BEFORE_STATE.get();
        SKILLBOUND_PROFESSIONS_BEFORE_STATE.remove();
        if (!cir.getReturnValue().isAccepted()
            || !(context.getPlayer() instanceof ServerPlayerEntity player)
            || context.getWorld().isClient) {
            return;
        }

        BlockState after = context.getWorld().getBlockState(context.getBlockPos());
        FarmingXpHandler.onBonemealApplied(player, before, after);
    }
}
