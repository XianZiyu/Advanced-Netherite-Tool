package io.github.xianziyu.advanced_netherite_tool.common.ai;

import io.github.xianziyu.advanced_netherite_tool.common.util.WolfPacifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.EnumSet;

/**
 * Phantoms are not PathfinderMobs, so they cannot use AvoidEntityGoal.
 * Instead this goal steers Phantom's own flight target (its move control follows moveTargetPoint)
 * away from a wolf wearing armor that pacifies phantoms.
 */
public class PhantomFleePacifiedWolfGoal extends Goal {
    private static final double FLEE_RANGE = 16.0D;
    private static final double KEEP_FLEEING_RANGE = 20.0D;
    private static final Field MOVE_TARGET_POINT = resolveMoveTargetPointField();

    private final Phantom phantom;
    private @Nullable Wolf wolf;

    public PhantomFleePacifiedWolfGoal(Phantom phantom) {
        this.phantom = phantom;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    private static Field resolveMoveTargetPointField() {
        try {
            Field field = Phantom.class.getDeclaredField("moveTargetPoint");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            for (Field field : Phantom.class.getDeclaredFields()) {
                if (field.getType() == Vec3.class) {
                    field.setAccessible(true);
                    return field;
                }
            }
            throw new IllegalStateException("No Vec3 move target field found on Phantom", e);
        }
    }

    private static void setMoveTargetPoint(Phantom phantom, Vec3 pos) {
        try {
            MOVE_TARGET_POINT.set(phantom, pos);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Failed to steer Phantom away from wolf", e);
        }
    }

    @Override
    public boolean canUse() {
        this.wolf = WolfPacifier.findNearestPacifyingWolf(this.phantom, FLEE_RANGE, FLEE_RANGE);
        return this.wolf != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.wolf != null
                && this.wolf.isAlive()
                && WolfPacifier.isPacifiedBy(this.phantom, this.wolf)
                && this.phantom.distanceToSqr(this.wolf) <= KEEP_FLEEING_RANGE * KEEP_FLEEING_RANGE;
    }

    @Override
    public void start() {
        this.steerAway();
    }

    @Override
    public void tick() {
        this.steerAway();
    }

    @Override
    public void stop() {
        this.wolf = null;
    }

    private void steerAway() {
        if (this.wolf == null) {
            return;
        }
        Vec3 away = this.phantom.position().subtract(this.wolf.position());
        away = new Vec3(away.x, 0.0D, away.z);
        if (away.horizontalDistanceSqr() < 0.01D) {
            float yaw = this.phantom.getYRot() * ((float) Math.PI / 180.0F);
            away = new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
        }
        Vec3 target = this.phantom.position().add(away.normalize().scale(16.0D)).add(0.0D, 4.0D, 0.0D);
        setMoveTargetPoint(this.phantom, target);
    }
}