package com.notunanancyowen.spears.mixin;

import com.notunanancyowen.spears.dataholders.SpearLike;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    @Inject(method = "tryAttack", at = @At("HEAD"), cancellable = true)
    private void useSpearAttackInstead(Entity target, CallbackInfoReturnable<Boolean> cir) {
        MobEntity mobEntity = MobEntity.class.cast(this);
        if(mobEntity.getMainHandStack().getItem() instanceof SpearLike spear) cir.setReturnValue(spear.stab(mobEntity, EquipmentSlot.MAINHAND));
    }
    @Inject(method = "squaredAttackRange", at = @At("HEAD"), cancellable = true)
    private void useSpearAttackDistanceInstead(LivingEntity target, CallbackInfoReturnable<Double> cir) {
        if(MobEntity.class.cast(this).getMainHandStack().getItem() instanceof SpearLike spear) cir.setReturnValue(spear.attackReachMax() * spear.attackReachMax() + target.getWidth() * 1.0);
    }
}
