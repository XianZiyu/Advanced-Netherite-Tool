package io.github.xianziyu.advanced_netherite_tool.common.util;

import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Shared checks for creatures pacified by a wolf wearing the matching Advanced Netherite Tool wolf armor.
 * Which armor pacifies what is read from Advanced Netherite's pacify tags via {@link AddonWolfArmorItem}.
 */
public final class WolfPacifier {
    private WolfPacifier() {
    }

    public static boolean isPacifiedBy(LivingEntity creature, Wolf wolf) {
        ItemStack stack = wolf.getItemBySlot(EquipmentSlot.BODY);
        if (!(stack.getItem() instanceof AddonWolfArmorItem armor)) {
            return false;
        }
        if (creature instanceof Phantom) {
            return armor.pacifyPhantoms(stack);
        }
        if (creature instanceof AbstractPiglin) {
            return armor.pacifiesPiglins(stack);
        }
        if (creature instanceof Enderman) {
            return armor.pacifyEndermen(stack);
        }
        return false;
    }

    public static Wolf findNearestPacifyingWolf(Mob creature, double horizontal, double vertical) {
        if (!(creature.level() instanceof ServerLevel level)) {
            return null;
        }
        List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class, creature.getBoundingBox().inflate(horizontal, vertical, horizontal),
                wolf -> wolf.isAlive() && isPacifiedBy(creature, wolf));
        Wolf nearest = null;
        double best = Double.MAX_VALUE;
        for (Wolf wolf : wolves) {
            double dist = creature.distanceToSqr(wolf);
            if (dist < best) {
                best = dist;
                nearest = wolf;
            }
        }
        return nearest;
    }
}