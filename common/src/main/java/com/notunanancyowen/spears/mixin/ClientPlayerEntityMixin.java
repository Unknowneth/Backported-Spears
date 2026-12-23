package com.notunanancyowen.spears.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.SpearsClient;
import com.notunanancyowen.spears.components.UseEffects;
import com.notunanancyowen.spears.packets.TriggerStabEffectsC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends PlayerEntity {
    @Shadow public Input input;
    @Shadow @Final protected MinecraftClient client;
    @Shadow protected abstract boolean isWalking();
    @Shadow protected abstract boolean canStartSprinting();
    public ClientPlayerEntityMixin(World world, BlockPos pos, float yaw, GameProfile gameProfile) {
        super(world, pos, yaw, gameProfile);
    }
    @Inject(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z", shift = At.Shift.AFTER))
    private void removeMovementSpeedPenalty(CallbackInfo ci) {
        if(getActiveItem() != null && getActiveItem().get(Spears.USE_EFFECTS) instanceof UseEffects u) {
            float f = 5F * u.strafeSpeed();
            input.movementForward *= f;
            input.movementSideways *= f;
            if(u.allowSprinting() && canStartSprinting() && isWalking() && client.options.sprintKey.isPressed()) setSprinting(true);
        }
    }
    @WrapOperation(method = "tickMovement", at = @At(value = "FIELD", target = "Lnet/minecraft/client/network/ClientPlayerEntity;ticksLeftToDoubleTapSprint:I", ordinal = 2, opcode = Opcodes.PUTFIELD), require = 0)
    private void fixSprintToggle(ClientPlayerEntity instance, int value, Operation<Void> original) {
        if(instance.getActiveItem().get(Spears.USE_EFFECTS) instanceof UseEffects u && u.allowSprinting()) return;
        original.call(instance, value);
    }
    @WrapOperation(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean makeSurePlayerCanSprint(ClientPlayerEntity instance, Operation<Boolean> original) {
        if(getActiveItem() != null && getActiveItem().get(Spears.USE_EFFECTS) instanceof UseEffects u && u.allowSprinting()) return false;
        return original.call(instance);
    }
    @Inject(method = "tick", at = @At("TAIL"))
    private void triggerOnSwingEffects(CallbackInfo ci) {
        if(Spears.hasBetterCombat && client.getNetworkHandler() != null) try {
            if(SpearsClient.getUpswingTicks == null) SpearsClient.getUpswingTicks = MinecraftClient.class.getDeclaredMethod("getUpswingTicks");
            if(SpearsClient.getUpswingTicks.invoke(client) instanceof Integer i) {
                if(i > SpearsClient.lastUpswingTicksForBetterCombat) SpearsClient.sendPacketUniversal.accept(new TriggerStabEffectsC2SPacket(true));
                SpearsClient.lastUpswingTicksForBetterCombat = i;
            }
        }
        catch (Throwable ignore) {
        }
    }
}
