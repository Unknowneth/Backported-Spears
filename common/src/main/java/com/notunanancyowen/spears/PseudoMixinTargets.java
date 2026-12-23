package com.notunanancyowen.spears;

import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function6;
import com.notunanancyowen.spears.components.*;
import com.notunanancyowen.spears.dataholders.SpearUser;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import oshi.util.tuples.Pair;
import oshi.util.tuples.Quintet;
import oshi.util.tuples.Triplet;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

///Exists for cross-modding purposes
@SuppressWarnings("unused")
public class PseudoMixinTargets {
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:attack_range</code> component to an <code>ItemStack</code> and returns itself with the newly added component.
    ///Second and third parameter are minimum and maximum attack ranges respectively.
    private final static Function3<ItemStack, Float, Float, ItemStack> setAttackRangeForItemStack = (stack, min, max) -> {
        stack.set(Spears.ATTACK_RANGE, new AttackRange(min, max));
        return stack;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:attack_range</code> component to an <code>Item</code>'s default item components and returns itself with the newly added component.
    ///Useful for when you are passing this to the first parameter of an <code>Item</code> during initialization.
    private final static Function3<Item.Settings, Float, Float, Item.Settings> addAttackRangeToDefaultItem = (settings, min, max) -> settings.component(Spears.ATTACK_RANGE, new AttackRange(min, max));
    ///<code>@Shadow</code>able target.
    ///Used to get the <code>minecraft:attack_range</code> component from an <code>ItemStack</code>. Returns <code>null</code> if it does not have the component.
    ///<code>getA()</code> returns minimum attack range while <code>getB()</code> returns the max.
    private final static Function<ItemStack, Pair<Float, Float>> getAttackRangeFromItemStack = (stack) -> {
        if(stack.get(Spears.ATTACK_RANGE) instanceof AttackRange(float minReach, float maxReach)) return new Pair<>(minReach, maxReach);
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:swing_animation</code> component to an <code>ItemStack</code> and returns itself with the newly added component.
    ///Second parameter is swing ticks and third parameter is swing type (currently only supports <code>swing</code>, <code>stab</code> and <code>none</code>).
    private final static Function3<ItemStack, Integer, String, ItemStack> setSwingAnimationForItemStack = (stack, ticks, type) -> {
        stack.set(Spears.SWING_ANIMATION, new SwingAnimation(ticks, type));
        return stack;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:swing_animation</code> component to an <code>Item</code>'s default item components and returns itself with the newly added component.
    ///Useful for when you are passing this to the first parameter of an <code>Item</code> during initialization.
    ///Second parameter is swing ticks and third parameter is swing type (currently only supports <code>swing</code>, <code>stab</code> and <code>none</code>).
    private final static Function3<Item.Settings, Integer, String, Item.Settings> addSwingAnimationToDefaultItem = (settings, ticks, type) -> settings.component(Spears.SWING_ANIMATION, new SwingAnimation(ticks, type));
    ///<code>@Shadow</code>able target.
    ///Used to get the <code>minecraft:swing_animation</code> component from an <code>ItemStack</code>. Returns <code>null</code> if it does not have the component.
    ///<code>getA()</code> returns the swing ticks while <code>getB()</code> returns the animation type.
    private final static Function<ItemStack, Pair<Integer, String>> getSwingAnimationFromItemStack = (stack) -> {
        if(stack.get(Spears.SWING_ANIMATION) instanceof SwingAnimation(int ticks, String type)) return new Pair<>(ticks, type);
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:use_effects</code> component to an <code>ItemStack</code> and returns itself with the newly added component.
    ///Second parameter is strafe speed, third is whether to allow sprinting, and fourth is whether to emit vibrations when used.
    private final static Function4<ItemStack, Float, Boolean, Boolean, ItemStack> setUseEffectsForItemStack = (stack, strafeSpeed, allowSprinting, emitVibrations) -> {
        stack.set(Spears.USE_EFFECTS, new UseEffects(strafeSpeed, allowSprinting, emitVibrations));
        return stack;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:use_effects</code> component to an <code>Item</code>'s default item components and returns itself with the newly added component.
    ///Useful for when you are passing this to the first parameter of an <code>Item</code> during initialization.
    ///Second parameter is strafe speed, third is whether to allow sprinting, and fourth is whether to emit vibrations when used.
    private final static Function4<Item.Settings, Float, Boolean, Boolean, Item.Settings> addUseEffectsToDefaultItem = (settings, strafeSpeed, allowSprinting, emitVibrations) -> settings.component(Spears.USE_EFFECTS, new UseEffects(strafeSpeed, allowSprinting, emitVibrations));
    ///<code>@Shadow</code>able target.
    ///Used to get the <code>minecraft:use_effects</code> component from an <code>ItemStack</code>. Returns <code>null</code> if it does not have the component.
    ///<code>getA()</code> returns strafe speed, <code>getB()</code> returns whether sprinting is allowed, <code>getC()</code> returns whether vibrations are emitted on use.
    private final static Function<ItemStack, Triplet<Float, Boolean, Boolean>> getUseEffectsFromItemStack = (stack) -> {
        if(stack.get(Spears.USE_EFFECTS) instanceof UseEffects(float strafeSpeed, boolean allowSprinting, boolean emitVibrations)) return new Triplet<>(strafeSpeed, allowSprinting, emitVibrations);
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:piercing_weapon</code> component to an <code>ItemStack</code> and returns itself with the newly added component.
    ///Second parameter is the hitbox margin (default is 0.25 in vanilla 1.21.11), third parameter is whether it can dismount hit targets, fourth is if it can cause knockback, fifth and sixth are swing sound and hit sound respectively.
    private final static Function6<ItemStack, Float, Boolean, Boolean, Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>, ItemStack> setPiercingWeaponForItemStack = (stack, hitboxMargin, dealsKnockback, dismounts, sound, hitSound) -> {
        stack.set(Spears.PIERCING_WEAPON, new PiercingWeapon(hitboxMargin, dealsKnockback, dismounts, sound, hitSound));
        return stack;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:piercing_weapon</code> component to an <code>Item</code>'s default item components and returns itself with the newly added component.
    ///Useful for when you are passing this to the first parameter of an <code>Item</code> during initialization.
    ///Second parameter is the hitbox margin (default is 0.25 in vanilla 1.21.11), third parameter is whether it can dismount hit targets, fourth is if it can cause knockback, fifth and sixth are swing sound and hit sound respectively.
    private final static Function6<Item.Settings, Float, Boolean, Boolean, Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>, Item.Settings> addPiercingWeaponToDefaultItem = (settings, hitboxMargin, dealsKnockback, dismounts, sound, hitSound) -> settings.component(Spears.PIERCING_WEAPON, new PiercingWeapon(hitboxMargin, dealsKnockback, dismounts, sound, hitSound));
    ///<code>@Shadow</code>able target.
    ///Used to get the <code>minecraft:piercing_weapons</code> component from an <code>ItemStack</code>. Returns <code>null</code> if it does not have the component.
    ///<code>getA()</code> returns hitbox margin, <code>getB()</code> returns whether it dismounts hit targets, <code>getC()</code> returns if it can knockback, <code>getD()</code> returns swing sound, <code>getE()</code> returns hit sound.
    private final static Function<ItemStack, Quintet<Float, Boolean, Boolean, Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>>> getPiercingWeaponFromItemStack = (stack) -> {
        if(stack.get(Spears.PIERCING_WEAPON) instanceof PiercingWeapon(float hitboxMargin, boolean dealsKnockback, boolean dismounts, Optional<RegistryEntry<SoundEvent>> sound, Optional<RegistryEntry<SoundEvent>> hitSound)) return new Quintet<>(hitboxMargin, dealsKnockback, dismounts, sound, hitSound);
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:kinetic_weapon</code> component to an <code>ItemStack</code> and returns itself with the newly added component.
    ///Second parameter is the hitbox margin (default is 0.25 in vanilla 1.21.11), third parameter is i-frame duration, fourth, fifth and sixth are dismount, knockback and damage conditions respectively (their subparameters are max use duration, minimum speed and minimum hit target speed respectively), seventh is minimum required forward speed, eight is damage multiplier, ninth and tenth are charge and hit sounds respectively.
    private final static Function11<ItemStack, Float, Integer, Integer, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Float, Float, Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>, ItemStack> setKineticWeaponForItemStack = (stack, hitboxMargin, contactCooldownTicks, delayTicks, dismountConditions, knockbackConditions, damageConditions, forwardMovement, damageMultiplier, sound, hitSound) -> {
        stack.set(Spears.KINETIC_WEAPON, new KineticWeapon(hitboxMargin, contactCooldownTicks, delayTicks, dismountConditions.isPresent() ? dismountConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), knockbackConditions.isPresent() ? knockbackConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), damageConditions.isPresent() ? damageConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), forwardMovement, damageMultiplier, sound, hitSound));
        return stack;
    };
    ///<code>@Shadow</code>able target.
    ///Adds the <code>minecraft:kinetic_weapon</code> component to an <code>Item</code>'s default item components and returns itself with the newly added component.
    ///Useful for when you are passing this to the first parameter of an <code>Item</code> during initialization.
    ///Second parameter is the hitbox margin (default is 0.25 in vanilla 1.21.11), third parameter is i-frame duration, fourth, fifth and sixth are dismount, knockback and damage conditions respectively (their subparameters are max use duration, minimum speed and minimum hit target speed respectively), seventh is minimum required forward speed, eight is damage multiplier, ninth and tenth are charge and hit sounds respectively.
    private final static Function11<Item.Settings, Float, Integer, Integer, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Float, Float, Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>, Item.Settings> addKineticWeaponToDefaultItem = (settings, hitboxMargin, contactCooldownTicks, delayTicks, dismountConditions, knockbackConditions, damageConditions, forwardMovement, damageMultiplier, sound, hitSound) -> settings.component(Spears.KINETIC_WEAPON, new KineticWeapon(hitboxMargin, contactCooldownTicks, delayTicks, dismountConditions.isPresent() ? dismountConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), knockbackConditions.isPresent() ? knockbackConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), damageConditions.isPresent() ? damageConditions.map(t -> new KineticWeapon.Condition(t.getA(), t.getB(), t.getC())) : Optional.empty(), forwardMovement, damageMultiplier, sound, hitSound));
    ///<code>@Shadow</code>able target.
    ///Gets the dismount (<code>getA()</code>), knockback (<code>getB()</code>) and damage (<code>getC()</code>) conditions as <code>Optional<Triplet<Integer, Float, Float>></code>s where the parameters are max use duration, minimum speed and minimum hit target speed respectively.
    ///Returns <code>null</code> if the <code>ItemStack</code> does not have the <code>minecraft:kinetic_weapon</code> component.
    ///This is separated into three functions due to limitations.
    private final static Function<ItemStack, Triplet<Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>>> getKineticWeaponConditionsFromItemStack = (stack) -> {
        if(stack.get(Spears.KINETIC_WEAPON) instanceof KineticWeapon k) return new Triplet<>(k.dismountConditions().isPresent() ? k.dismountConditions().map(d -> new Triplet<>(d.maxDurationTicks(), d.minSpeed(), d.minRelativeSpeed())) : Optional.empty(), k.knockbackConditions().isPresent() ? k.knockbackConditions().map(d -> new Triplet<>(d.maxDurationTicks(), d.minSpeed(), d.minRelativeSpeed())) : Optional.empty(), k.damageConditions().isPresent() ? k.damageConditions().map(d -> new Triplet<>(d.maxDurationTicks(), d.minSpeed(), d.minRelativeSpeed())) : Optional.empty());
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Gets the hitbox margin (<code>getA()</code>), i-frame duration (<code>getB()</code>), delay ticks (<code>getC()</code>), minimum required forward speed (<code>getD()</code>) and damage multiplier (<code>getE()</code>).
    ///Returns <code>null</code> if the <code>ItemStack</code> does not have the <code>minecraft:kinetic_weapon</code> component.
    ///This is separated into three functions due to limitations.
    private final static Function<ItemStack, Quintet<Float, Integer, Integer, Float, Float>> getKineticWeaponStatsFromItemStack = (stack) -> {
        if(stack.get(Spears.KINETIC_WEAPON) instanceof KineticWeapon k) return new Quintet<>(k.hitboxMargin(), k.contactCooldownTicks(), k.delayTicks(), k.forwardMovement(), k.damageMultiplier());
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Gets the use sound (<code>getA()</code>) and hit sound (<code>getB()</code>).
    ///Returns <code>null</code> if the <code>ItemStack</code> does not have the <code>minecraft:kinetic_weapon</code> component.
    ///This is separated into three functions due to limitations.
    private final static Function<ItemStack, Pair<Optional<RegistryEntry<SoundEvent>>, Optional<RegistryEntry<SoundEvent>>>> getKineticWeaponSoundsFromItemStack = (stack) -> {
        if(stack.get(Spears.KINETIC_WEAPON) instanceof KineticWeapon k) return new Pair<>(k.sound(), k.hitSound());
        return null;
    };
    ///<code>@Shadow</code>able target.
    ///Starts the i-frames caused by charge attacks on this entity.
    private final static BiConsumer<LivingEntity, Entity> startSpearIFrames = (livingEntity, entity) -> {
        if(livingEntity instanceof SpearUser s) s.startPiercingCooldown(entity);
    };
    ///<code>@Shadow</code>able target.
    ///Gets the number of mobs speared by this entity. Mostly used by the "Mob Kebab" advancement.
    private final static Function<LivingEntity, Integer> getSpearedMobsCount = (livingEntity) -> livingEntity instanceof SpearUser s ? s.countSpearedMobs() : 0;
    ///<code>@Shadow</code>able target.
    ///Checks if the hit entity still has I-frames from spear charge attacks.
    ///The <code>Integer</code> parameter is for comparison, basically recorded I-frames < i.
    private final static Function3<LivingEntity, Entity, Integer, Boolean> hitEntityHasIFrames = (livingEntity, entity, i) -> livingEntity instanceof SpearUser s && s.isInPiercingCooldown(entity, i);
    ///Called when the Fabric version of the mod is loaded. This is where you should register your items if you are <code>@Mixin</code>-ing to it. Otherwise, load order will cause random, unexplained crashes.
    public static void onFabricLoad() {
    }
    ///Called when the NeoForge version of the mod is loaded. You should probably copy any function you wanna <code>@Shadow</code> and assign them to a <code>public static</code> variable somewhere else.
    ///For example: <code>SomeOtherClass.PublicVersionOfAddAttackRange = addAttackRangeToDefaultItem</code>.
    public static void onNeoForgeLoad() {
    }
}
