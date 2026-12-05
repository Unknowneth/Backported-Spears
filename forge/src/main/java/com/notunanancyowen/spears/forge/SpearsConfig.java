package com.notunanancyowen.spears.forge;

import com.notunanancyowen.spears.Spears;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Spears.MOD_ID)
public class SpearsConfig {
    static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    static final ForgeConfigSpec.BooleanValue LUNGE_HUNGER_CUTOFF = BUILDER
            .comment("Stops lunge from working if the player is below 3 hunger points")
            .define("lunge_hunger_cutoff", true);

    static final ForgeConfigSpec.BooleanValue SPEAR_CHARGE_ATTACKS = BUILDER
            .comment("Whether spears have a charge attack")
            .define("spear_charge_attacks", true);

    static final ForgeConfigSpec.BooleanValue SPEAR_STABBING_ANIMATION = BUILDER
            .comment("Whether spears have a stabbing animation")
            .define("spear_stabbing_animation", true);

    static final ForgeConfigSpec.BooleanValue TRIDENTS_USE_SPEAR_ATTACK_ANIMATION = BUILDER
            .comment("Whether tridents attack like spears")
            .define("tridents_use_spear_attack_animation", false);

    static final ForgeConfigSpec.BooleanValue CAN_LUNGE_WHILE_GLIDING = BUILDER
            .comment("Allows lunging while using an Elytra")
            .define("can_use_lunge_while_gliding", false);

    static final ForgeConfigSpec.BooleanValue CAN_LUNGE_WHILE_SWIMMING = BUILDER
            .comment("Allows lunging while underwater")
            .define("can_use_lunge_while_in_water", false);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    @SubscribeEvent static void onLoad(final ModConfigEvent event) {
        Spears.config = Spears.makeConfig();
        Spears.config.put("lunge_hunger_cutoff", LUNGE_HUNGER_CUTOFF.get());
        Spears.config.put("spear_charge_attacks", SPEAR_CHARGE_ATTACKS.get());
        Spears.config.put("spear_stabbing_animation", SPEAR_STABBING_ANIMATION.get());
        Spears.config.put("can_use_lunge_while_gliding", CAN_LUNGE_WHILE_GLIDING.get());
        Spears.config.put("can_use_lunge_while_in_water", CAN_LUNGE_WHILE_SWIMMING.get());
        Spears.config.put("tridents_use_spear_attack_animation", TRIDENTS_USE_SPEAR_ATTACK_ANIMATION.get());
    }
}
