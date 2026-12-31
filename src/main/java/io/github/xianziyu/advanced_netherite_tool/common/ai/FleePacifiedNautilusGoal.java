package io.github.xianziyu.advanced_netherite_tool.common.ai;

import io.github.xianziyu.advanced_netherite_tool.common.util.NautilusArmorHelper;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;

/**
 * Same avoidance AI skeletons use against wolves (range 6, walk 1.0 / sprint 1.2),
 * but only for nautiluses wearing iron/diamond nautilus armor (which pacifies Drowned).
 */
public class FleePacifiedNautilusGoal extends AvoidEntityGoal<AbstractNautilus> {
    public static final float FLEE_RANGE = 6.0F;

    public FleePacifiedNautilusGoal(PathfinderMob mob) {
        super(mob, AbstractNautilus.class, FLEE_RANGE, 1.0D, 1.2D,
                entity -> entity instanceof AbstractNautilus nautilus && NautilusArmorHelper.pacifiesDrowned(nautilus));
    }

    @Override
    public void start() {
        if (this.toAvoid != null && this.mob.getTarget() == this.toAvoid) {
            this.mob.setTarget(null);
        }
        super.start();
    }
}