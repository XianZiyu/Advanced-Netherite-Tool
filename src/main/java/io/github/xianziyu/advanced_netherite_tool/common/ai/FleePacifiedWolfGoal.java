package io.github.xianziyu.advanced_netherite_tool.common.ai;

import io.github.xianziyu.advanced_netherite_tool.common.util.WolfPacifier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;

/**
 * Same avoidance AI skeletons use against wolves (range 6, walk 1.0 / sprint 1.2),
 * but only for wolves wearing armor that pacifies this mob.
 */
public class FleePacifiedWolfGoal extends AvoidEntityGoal<Wolf> {
    public static final float FLEE_RANGE = 6.0F;

    public FleePacifiedWolfGoal(PathfinderMob mob) {
        super(mob, Wolf.class, FLEE_RANGE, 1.0D, 1.2D, entity -> entity instanceof Wolf wolf && WolfPacifier.isPacifiedBy(mob, wolf));
    }

    @Override
    public void start() {
        if (this.toAvoid != null && this.mob.getTarget() == this.toAvoid) {
            this.mob.setTarget(null);
        }
        super.start();
    }
}