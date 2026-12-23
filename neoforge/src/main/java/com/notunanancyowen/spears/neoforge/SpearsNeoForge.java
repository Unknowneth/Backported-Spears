package com.notunanancyowen.spears.neoforge;

import com.notunanancyowen.spears.PseudoMixinTargets;
import com.notunanancyowen.spears.SpearsClient;
import com.notunanancyowen.spears.components.*;
import com.notunanancyowen.spears.criteria.SpearedMobs;
import com.notunanancyowen.spears.packets.PlayerStabC2SPacket;
import com.notunanancyowen.spears.packets.TriggerStabEffectsC2SPacket;
import net.minecraft.component.ComponentType;
import net.minecraft.enchantment.effect.EnchantmentEffectEntry;
import net.minecraft.enchantment.effect.EnchantmentEntityEffect;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.item.ItemGroup.StackVisibility;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import com.notunanancyowen.spears.Spears;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Optional;

@Mod(Spears.MOD_ID)
public final class SpearsNeoForge {
    public SpearsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        Spears.hasBetterCombat = ModList.get().isLoaded("bettercombat");
        Spears.hasModifite = ModList.get().isLoaded("modefite");
        Spears.init();
        PseudoMixinTargets.onNeoForgeLoad();
        modEventBus.addListener(this::registerStuff);
        modEventBus.addListener(this::modifyComponents);
        modEventBus.addListener(this::buildContents);
        modEventBus.addListener(this::registerPayloads);
        modContainer.registerConfig(ModConfig.Type.COMMON, SpearsConfig.SPEC);
    }
    private void registerStuff(final RegisterEvent event) {
        event.register(RegistryKeys.DATA_COMPONENT_TYPE, registry -> {
            registry.register(Identifier.ofVanilla("use_effects"), Spears.USE_EFFECTS = new ComponentType.Builder<UseEffects>().codec(UseEffects.CODEC).packetCodec(UseEffects.PACKET_CODEC).build());
            registry.register(Identifier.ofVanilla("attack_range"), Spears.ATTACK_RANGE = new ComponentType.Builder<AttackRange>().codec(AttackRange.CODEC).packetCodec(AttackRange.PACKET_CODEC).build());
            registry.register(Identifier.ofVanilla("kinetic_weapon"), Spears.KINETIC_WEAPON = new ComponentType.Builder<KineticWeapon>().codec(KineticWeapon.CODEC).packetCodec(KineticWeapon.PACKET_CODEC).build());
            registry.register(Identifier.ofVanilla("swing_animation"), Spears.SWING_ANIMATION = new ComponentType.Builder<SwingAnimation>().codec(SwingAnimation.CODEC).packetCodec(SwingAnimation.PACKET_CODEC).build());
            registry.register(Identifier.ofVanilla("piercing_weapon"), Spears.PIERCING_WEAPON = new ComponentType.Builder<PiercingWeapon>().codec(PiercingWeapon.CODEC).packetCodec(PiercingWeapon.PACKET_CODEC).build());
            registry.register(Identifier.ofVanilla("minimum_attack_charge"), Spears.MINIMUM_ATTACK_CHARGE = new ComponentType.Builder<Float>().codec(Spears.rangedInclusiveFloat(0.0F, 1.0F)).packetCodec(PacketCodecs.FLOAT).build());
        });
        event.register(RegistryKeys.SOUND_EVENT, registry -> {
            registry.register(Identifier.ofVanilla("item.spear.attack"), Spears.SPEAR_ATTACK = SoundEvent.of(Identifier.ofVanilla("item.spear.attack")));
            registry.register(Identifier.ofVanilla("item.spear.use"), Spears.SPEAR_USE = SoundEvent.of(Identifier.ofVanilla("item.spear.use")));
            registry.register(Identifier.ofVanilla("item.spear.hit"), Spears.SPEAR_HIT = SoundEvent.of(Identifier.ofVanilla("item.spear.hit")));
            registry.register(Identifier.ofVanilla("item.spear_wood.attack"), Spears.SPEAR_WOOD_ATTACK = SoundEvent.of(Identifier.ofVanilla("item.spear_wood.attack")));
            registry.register(Identifier.ofVanilla("item.spear_wood.hit"), Spears.SPEAR_WOOD_HIT = SoundEvent.of(Identifier.ofVanilla("item.spear_wood.hit")));
            registry.register(Identifier.ofVanilla("item.spear_wood.use"), Spears.SPEAR_WOOD_USE = SoundEvent.of(Identifier.ofVanilla("item.spear_wood.use")));
            registry.register(Identifier.ofVanilla("item.spear.lunge"), Spears.SPEAR_LUNGE = SoundEvent.of(Identifier.ofVanilla("item.spear.lunge")));
        });
        event.register(RegistryKeys.ITEM, registry -> {
            registry.register(Identifier.ofVanilla("wooden_spear"), Spears.WOODEN_SPEAR = Spears.registerSpearRaw(ToolMaterials.WOOD, 0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 6.0F, 5.1F, 15.0F, 4.6F));
            registry.register(Identifier.ofVanilla("stone_spear"), Spears.STONE_SPEAR = Spears.registerSpearRaw(ToolMaterials.STONE, 0.75F, 0.82F, 0.7F, 4.5F, 10.0F, 5.5F, 5.1F, 13.75F, 4.6F));
            registry.register(Identifier.ofVanilla("golden_spear"), Spears.GOLDEN_SPEAR = Spears.registerSpearRaw(ToolMaterials.GOLD, 0.95F, 0.7F, 0.7F, 3.5F, 10.0F, 5.5F, 5.1F, 13.75F, 4.6F));
            registry.register(Identifier.ofVanilla("iron_spear"), Spears.IRON_SPEAR = Spears.registerSpearRaw(ToolMaterials.IRON, 0.95F, 0.95F, 0.6F, 2.5F, 8.0F, 4.5F, 5.1F, 11.25F, 4.6F));
            registry.register(Identifier.ofVanilla("diamond_spear"), Spears.DIAMOND_SPEAR = Spears.registerSpearRaw(ToolMaterials.DIAMOND, 1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 4.0F, 5.1F, 10.0F, 4.6F));
            registry.register(Identifier.ofVanilla("netherite_spear"), Spears.NETHERITE_SPEAR = Spears.registerSpearRaw(ToolMaterials.NETHERITE, 1.15F, 1.2F, 0.4F, 2.5F, 7.0F, 3.5F, 5.1F, 8.75F, 4.6F));
            if(ModList.get().isLoaded("copperagebackport") && Spears.COPPER_SPEAR == null) registry.register(Identifier.ofVanilla("copper_spear"), Spears.tryLoadCopperSpear(true, true));
            if(ModList.get().isLoaded("oreganized") && Spears.ELECTRUM_SPEAR == null) registry.register(Identifier.of("oreganized", "electrum_spear"), Spears.tryLoadElectrumSpear(true, true));
            if(ModList.get().isLoaded("dragonloot") && Spears.DRAGON_SPEAR == null) registry.register(Identifier.of("dragonloot", "dragon_spear"), Spears.tryLoadDragonSpear(true, true, "dragonloot"));
            else if(ModList.get().isLoaded("ender_dragon_loot") && Spears.DRAGON_SPEAR == null) registry.register(Identifier.of("ender_dragon_loot", "dragon_spear"), Spears.tryLoadDragonSpear(true, true, "ender_dragon_loot"));
            if(ModList.get().isLoaded("enderitemod") && Spears.ENDERITE_SPEAR == null) try {
                registry.register(Identifier.of("enderitemod", "enderite_spear"), Spears.tryLoadEnderiteSpear(true, true));
            }
            catch (Throwable ignore) {}
        });
        event.register(RegistryKeys.ENCHANTMENT_EFFECT_COMPONENT_TYPE, registry -> registry.register(Identifier.ofVanilla("post_piercing_attack"), Spears.POST_PIERCING_ATTACK = new ComponentType.Builder<List<EnchantmentEffectEntry<EnchantmentEntityEffect>>>().codec(EnchantmentEffectEntry.createCodec(EnchantmentEntityEffect.CODEC, LootContextTypes.ENCHANTED_DAMAGE).listOf()).build()));
        event.register(RegistryKeys.CRITERION, registry -> registry.register(Identifier.ofVanilla("spear_mobs"), Spears.SPEARED_MOBS = new SpearedMobs()));
    }
    private void modifyComponents(ModifyDefaultComponentsEvent event) {
        if(Spears.makeConfig().getOrDefault("tridents_use_spear_attack_animation", false)) event.modifyMatching(item -> item instanceof TridentItem, builder -> builder.add(Spears.PIERCING_WEAPON, new PiercingWeapon(0.2F, true, false, Optional.of(SoundEvents.ITEM_TRIDENT_THROW), Optional.empty())).add(Spears.SWING_ANIMATION, new SwingAnimation(20, "stab")).add(Spears.MINIMUM_ATTACK_CHARGE, 0.9F).add(Spears.ATTACK_RANGE, new AttackRange(0F, 4F)));
    }
    private void buildContents(final BuildCreativeModeTabContentsEvent itemGroup) {
        if(itemGroup.getTabKey() == ItemGroups.COMBAT) {
            itemGroup.insertAfter(Items.NETHERITE_SWORD.getDefaultStack(), Spears.WOODEN_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            itemGroup.insertAfter(Spears.WOODEN_SPEAR.getDefaultStack(), Spears.STONE_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            if(Spears.COPPER_SPEAR != null) {
                itemGroup.insertAfter(Spears.STONE_SPEAR.getDefaultStack(), Spears.COPPER_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
                itemGroup.insertAfter(Spears.COPPER_SPEAR.getDefaultStack(), Spears.IRON_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            }
            else itemGroup.insertAfter(Spears.STONE_SPEAR.getDefaultStack(), Spears.IRON_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            itemGroup.insertAfter(Spears.IRON_SPEAR.getDefaultStack(), Spears.GOLDEN_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            if(Spears.ELECTRUM_SPEAR != null) {
                itemGroup.insertAfter(Spears.GOLDEN_SPEAR.getDefaultStack(), Spears.ELECTRUM_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
                itemGroup.insertAfter(Spears.ELECTRUM_SPEAR.getDefaultStack(), Spears.DIAMOND_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            }
            else itemGroup.insertAfter(Spears.GOLDEN_SPEAR.getDefaultStack(), Spears.DIAMOND_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
            itemGroup.insertAfter(Spears.DIAMOND_SPEAR.getDefaultStack(), Spears.NETHERITE_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
        }
        if(ModList.get().isLoaded("dragonloot") && Spears.DRAGON_SPEAR != null && Registries.ITEM.get(Identifier.of("dragonloot", "dragon_sword")) instanceof Item i) try {
            itemGroup.insertAfter(i.getDefaultStack(), Spears.DRAGON_SPEAR.getDefaultStack(), StackVisibility.PARENT_AND_SEARCH_TABS);
        }
        catch (Throwable ignore) {}
        if(Spears.ENDERITE_SPEAR != null && itemGroup.getTabKey().getRegistry().equals(Identifier.of("enderitemod", "enderite_group"))) itemGroup.add(Spears.ENDERITE_SPEAR);
    }
    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                PlayerStabC2SPacket.ID,
                PlayerStabC2SPacket.PACKET_CODEC,
                (packet, context) -> {
                    var p = packet.getEntity(context.player().getWorld());
                    if(p instanceof ServerPlayerEntity sp) {
                        if(sp.getMainHandStack().get(Spears.PIERCING_WEAPON) instanceof PiercingWeapon pw) pw.stab(sp, EquipmentSlot.MAINHAND);
                        sp.resetLastAttackedTicks();
                    }
                });
        registrar.playToServer(
                TriggerStabEffectsC2SPacket.ID,
                TriggerStabEffectsC2SPacket.PACKET_CODEC,
                (packet, context) -> {
                    if(packet.toggle() && context.player() instanceof ServerPlayerEntity s) packet.trigger(s);
                });
    }
    @EventBusSubscriber(modid = Spears.MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> SpearsClient.sendPacketUniversal = PacketDistributor::sendToServer);
        }
    }
}
