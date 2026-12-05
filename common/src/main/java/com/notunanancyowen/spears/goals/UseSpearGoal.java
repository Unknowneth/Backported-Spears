package com.notunanancyowen.spears.goals;

import com.notunanancyowen.spears.dataholders.SpearLike;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieHorseEntity;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

///Unused for now, shit doesn't work
public class UseSpearGoal<T extends HostileEntity> extends Goal {
    private final T mob;
    double speedModifierWhenCharging;
    double speedModifierWhenRepositioning;
    float approachDistanceSq;
    float targetInRangeRadiusSq;
    int engageTime = -1;
    int fleeingTime = -1;
    Vec3d awayPos;
    public UseSpearGoal(T mob, double d, double e, float f, float g) {
        this.mob = mob;
        this.speedModifierWhenCharging = d;
        this.speedModifierWhenRepositioning = e;
        this.approachDistanceSq = f * f;
        this.targetInRangeRadiusSq = g * g;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }
    @Override public boolean canStart() {
        return shouldContinue() && !mob.isUsingItem();
    }
    @Override public boolean shouldContinue() {
        return mob.getTarget() != null && mob.getMainHandStack().getItem() instanceof SpearLike spear && spear.canChargeAttack();
    }
    @Override public void start() {
        super.start();
        this.mob.setAttacking(true);
    }
    @Override public void stop() {
        super.stop();
        this.mob.getNavigation().stop();
        this.mob.setAttacking(false);
        this.mob.stopUsingItem();
    }
    @Override public void tick() {
        LivingEntity target = mob.getTarget();
        if(target != null) {
            double d = this.mob.squaredDistanceTo(target);
            Entity entity = this.mob.getRootVehicle();
            float f = 1.0F;
            if(entity instanceof ZombieHorseEntity) f = 1.4F;
            if(entity instanceof CamelEntity) f = 4.0F;
            int i = this.mob.hasVehicle() ? 2 : 0;
            this.mob.lookAtEntity(target, 30.0F, 30.0F);
            this.mob.getLookControl().lookAt(target, 30.0F, 30.0F);
            if (engageTime < 0) {
                if (d > this.approachDistanceSq) {
                    this.mob.getNavigation().startMovingTo(target, f * this.speedModifierWhenRepositioning);
                    return;
                }
                engageTime = toGoalTicks(this.mob.getMainHandStack().getItem() instanceof SpearLike spear && spear.canChargeAttack() ? spear.getUseTicks() : 0);
                this.mob.setCurrentHand(Hand.MAIN_HAND);
            }
            if(engageTime > 0) if (--engageTime == 0) {
                this.mob.stopUsingItem();
                double e = Math.sqrt(d);
                this.awayPos = NoPenaltyTargeting.findFrom(this.mob, (int)Math.max(1.0, 11 + i - e), 7, target.getPos());
                this.fleeingTime = 1;
            }
            else mob.getNavigation().startMovingTo(target, f * this.speedModifierWhenCharging);
            if(fleeingTime > 0) if(++fleeingTime <= toGoalTicks(100)) {
                if (this.awayPos != null) {
                    this.mob.getNavigation().startMovingTo(this.awayPos.x, this.awayPos.y, this.awayPos.z, f * this.speedModifierWhenRepositioning);
                    if (this.mob.getNavigation().isIdle()) {
                        if (this.fleeingTime > 0) return;
                        this.awayPos = null;
                    }
                }
                else {
                    this.mob.getNavigation().startMovingTo(target, f * this.speedModifierWhenCharging);
                    if (d < this.targetInRangeRadiusSq || this.mob.getNavigation().isIdle()) this.awayPos = NoPenaltyTargeting.findFrom(this.mob, 7 + i, 7, target.getPos());
                }
            }
        }
    }
}
