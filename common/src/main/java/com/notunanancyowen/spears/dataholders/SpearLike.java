package com.notunanancyowen.spears.dataholders;

import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.items.SpearItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public interface SpearLike {
    int swingTicks();
    int delayTicks();
    int getUseTicks();
    int getMaxDurationForDismountInTicks();
    int getMaxDurationForChargeDamageInTicks();
    int getMaxDurationForChargeKnockbackInTicks();
    float attackReachMin();
    float attackReachMax();
    float hitboxMargin();
    @Nullable SoundEvent hitSound();
    @Nullable SoundEvent attackSound();
    default boolean stab(LivingEntity attacker, EquipmentSlot slot) {
        float f = (float)attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        boolean bl = false;
        if(attacker instanceof SpearUser s) for(EntityHitResult entityHitResult : SpearItem.collectPiercingCollisions(attacker, attackReachMin(), attackReachMax(), hitboxMargin(), entity -> SpearItem.canHit(attacker, entity))) bl |= s.pierce(slot, entityHitResult.getEntity(), f, true, true, false);
        ItemStack stack = attacker.getEquippedStack(slot);
        int lunge = EnchantmentHelper.getLevel(Spears.LUNGE, stack);
        if((!attacker.isFallFlying() || Spears.makeConfig().getOrDefault("can_use_lunge_while_gliding", false)) && (!attacker.isTouchingWater() || Spears.makeConfig().getOrDefault("can_use_lunge_while_in_water", false)) && (!(attacker instanceof PlayerEntity player) || player.getHungerManager().getFoodLevel() > 5) && lunge > 0) {
            Vec3d vec3d2 = SpearItem.transformLocalPos(SpearItem.getYawAndPitch(attacker.getRotationVector()), new Vec3d(0, 0, 1)).multiply(new Vec3d(1, 0, 1)).multiply(lunge * 0.458);
            attacker.addVelocity(vec3d2);
            attacker.velocityModified = true;
            attacker.velocityDirty = true;
            if(attacker.getWorld() instanceof ServerWorld server) server.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), Spears.SPEAR_LUNGE, attacker.getSoundCategory(), 1F, 1F);
            if(attacker instanceof PlayerEntity player && !player.isCreative() && Spears.makeConfig().getOrDefault("lunge_hunger_cutoff", true)) player.addExhaustion(lunge * 4F);
            stack.damage(1, attacker, (user) -> user.sendEquipmentBreakStatus(slot));
        }
        if(attacker.getWorld() instanceof ServerWorld server) {
            if(bl && hitSound() != null) server.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), hitSound(), attacker.getSoundCategory(), 1F, 1F);
            if(attackSound() != null) server.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), attackSound(), attacker.getSoundCategory(), 1F, 1F);
        }
        attacker.swingHand(Hand.MAIN_HAND, false);
        return bl;
    }
    ///Whether the spear-like weapon should be held like regular spears do
    default boolean shouldHoldUp(ItemStack stack, LivingEntity entity, float handSwingProgress) {
        return false;
    }
    ///Exists for toggling spear left-click behavior since data components didn't exist yet
    default boolean canStabAttack() {
        return Spears.makeConfig().getOrDefault("spear_stabbing_animation", true);
    }
    ///Exists for toggling spear right-click behavior (mostly animations) since data components didn't exist yet
    default boolean canChargeAttack() {
        return Spears.makeConfig().getOrDefault("spear_charge_attacks", true);
    }
}
