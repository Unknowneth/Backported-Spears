package com.notunanancyowen.spears.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.notunanancyowen.spears.dataholders.SpearLike;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.PathAwareEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MeleeAttackGoal.class)
public abstract class MeleeAttackGoalMixin {
    @Shadow private int cooldown;
    @Shadow @Final protected PathAwareEntity mob;
    @Inject(method = "resetCooldown", at = @At("TAIL"))
    private void longerAttackCooldownForSpears(CallbackInfo ci) {
        if(mob.getMainHandStack().getItem() instanceof SpearLike spear) {
            if(spear.canStabAttack()) mob.setBodyYaw(mob.getHeadYaw());
            cooldown += Math.max(spear.swingTicks() - 6, 0);
        }
    }
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/EntityNavigation;startMovingTo(Lnet/minecraft/entity/Entity;D)Z"))
    private boolean applyMinimumAttackDistanceForSpearsActively(EntityNavigation instance, Entity entity, double speed, Operation<Boolean> original) {
        if(mob.getMainHandStack().getItem() instanceof SpearLike spear) {
            var path = instance.findPathTo(entity, (int)spear.attackReachMin());
            return path != null && instance.startMovingAlong(path, speed);
        }
        return original.call(instance, entity, speed);
    }
    @WrapOperation(method = "canStart", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/EntityNavigation;findPathTo(Lnet/minecraft/entity/Entity;I)Lnet/minecraft/entity/ai/pathing/Path;"))
    private Path applyMinimumAttackDistanceForSpearsOnStart(EntityNavigation instance, Entity entity, int distance, Operation<Path> original) {
        if(mob.getMainHandStack().getItem() instanceof SpearLike spear) distance += (int)spear.attackReachMin();
        return original.call(instance, entity, distance);
    }
    @Inject(method = "getSquaredMaxAttackDistance", at = @At("HEAD"), cancellable = true)
    private void longerAttackReachForSpears(LivingEntity entity, CallbackInfoReturnable<Double> cir) {
        if(mob.getMainHandStack().getItem() instanceof SpearLike spear) cir.setReturnValue(spear.attackReachMax() * spear.attackReachMax() + entity.getWidth() * 1.0);
    }
}
