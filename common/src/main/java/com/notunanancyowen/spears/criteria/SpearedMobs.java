package com.notunanancyowen.spears.criteria;

import com.google.gson.JsonObject;
import com.notunanancyowen.spears.dataholders.SpearLike;
import com.notunanancyowen.spears.dataholders.SpearUser;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.advancement.criterion.AbstractCriterionConditions;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.NumberRange;
import net.minecraft.predicate.entity.AdvancementEntityPredicateDeserializer;
import net.minecraft.predicate.entity.AdvancementEntityPredicateSerializer;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class SpearedMobs extends AbstractCriterion<SpearedMobs.Conditions> {
    static final Identifier ID = new Identifier("spear_mobs");
    @Override public Identifier getId() {
        return ID;
    }
    public void trigger(ServerPlayerEntity player, ItemStack stack) {
        this.trigger(player, conditions -> stack.getItem() instanceof SpearLike sl && sl.canChargeAttack() && conditions.spearedMobsOver(player instanceof SpearUser su ? su.countSpearedMobs() : 0));
    }
    public SpearedMobs.Conditions conditionsFromJson(JsonObject jsonObject, LootContextPredicate arg, AdvancementEntityPredicateDeserializer arg2) {
        NumberRange.IntRange intRange = NumberRange.IntRange.fromJson(jsonObject.get("count"));
        return new SpearedMobs.Conditions(arg, intRange);
    }
    public static class Conditions extends AbstractCriterionConditions {
        private final NumberRange.IntRange count;
        public Conditions(LootContextPredicate player, NumberRange.IntRange range) {
            super(ID, player);
            count = range;
        }
        public static SpearedMobs.Conditions create(EntityPredicate.Builder player, NumberRange.IntRange range) {
            return new SpearedMobs.Conditions(EntityPredicate.asLootContextPredicate(player.build()), range);
        }
        public boolean spearedMobsOver(int i) {
            return count.test(i);
        }
        @Override public JsonObject toJson(AdvancementEntityPredicateSerializer predicateSerializer) {
            JsonObject jsonObject = super.toJson(predicateSerializer);
            jsonObject.add("count", count.toJson());
            return jsonObject;
        }
    }
}
