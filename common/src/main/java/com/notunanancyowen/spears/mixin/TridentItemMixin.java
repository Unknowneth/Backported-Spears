package com.notunanancyowen.spears.mixin;

import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.dataholders.SpearLike;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin implements SpearLike {
    @Override public int swingTicks() {
        return 20;
    }
    @Override public int delayTicks() {
        return Integer.MAX_VALUE;
    }
    @Override public int getUseTicks() {
        return Integer.MAX_VALUE;
    }
    @Override public int getMaxDurationForDismountInTicks() {
        return 0;
    }
    @Override public int getMaxDurationForChargeDamageInTicks() {
        return 0;
    }
    @Override public int getMaxDurationForChargeKnockbackInTicks() {
        return 0;
    }
    @Override public float attackReachMin() {
        return 0F;
    }
    @Override public float attackReachMax() {
        return 4F;
    }
    @Override public float hitboxMargin() {
        return 0.2F;
    }
    @Override @Nullable public SoundEvent hitSound() {
        return null;
    }
    @Override @Nullable public SoundEvent attackSound() {
        return SoundEvents.ITEM_TRIDENT_THROW;
    }
    @Override public boolean shouldHoldUp(ItemStack stack, LivingEntity entity, float handSwingProgress) {
        return ((entity.isUsingItem() && !entity.isUsingRiptide()) || !entity.isPlayer()) || (handSwingProgress > 0F && canStabAttack());
    }
    @Override public boolean canStabAttack() {
        return Spears.makeConfig().getOrDefault("tridents_use_spear_attack_animation", false);
    }
    @Override public boolean canChargeAttack() {
        return false;
    }
}
