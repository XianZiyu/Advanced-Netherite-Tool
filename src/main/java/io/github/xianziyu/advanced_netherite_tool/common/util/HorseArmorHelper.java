package io.github.xianziyu.advanced_netherite_tool.common.util;

import io.github.xianziyu.advanced_netherite_tool.common.item.AddonHorseArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonHorseArmorItem.Ability;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared checks and ticking logic for the Advanced Netherite Tool horse armor abilities.
 */
public final class HorseArmorHelper {
    private static final double WATER_SURFACE_OFFSET = 0.02D;
    private static final int MAX_AIR_JUMPS = 2;

    /** Number of mid-air jumps already used since the horse last touched the ground. */
    private static final Map<AbstractHorse, Integer> AIR_JUMPS_USED = Collections.synchronizedMap(new WeakHashMap<>());

    private static Field jumpPendingScaleField;
    private static boolean jumpPendingScaleChecked;

    private HorseArmorHelper() {
    }

    public static @Nullable AddonHorseArmorItem equippedArmor(AbstractHorse horse) {
        ItemStack stack = horse.getItemBySlot(EquipmentSlot.BODY);
        return stack.getItem() instanceof AddonHorseArmorItem armor ? armor : null;
    }

    public static boolean hasAbility(AbstractHorse horse, Ability ability) {
        AddonHorseArmorItem armor = equippedArmor(horse);
        return armor != null && armor.hasAbility(ability);
    }

    public static boolean isRiddenByPlayer(AbstractHorse horse) {
        return horse.getControllingPassenger() instanceof Player;
    }

    /** Runs before the horse's own tick: keeps the jump pending scale full and suppresses fire. */
    public static void tickHorsePre(AbstractHorse horse) {
        AddonHorseArmorItem armor = equippedArmor(horse);
        if (armor == null) {
            return;
        }
        if (armor.hasAbility(Ability.FIRE_IMMUNITY)) {
            horse.clearFire();
        }
        if (armor.hasAbility(Ability.FALL_IMMUNITY)) {
            horse.resetFallDistance();
        }
        if (armor.hasAbility(Ability.FULL_JUMP)) {
            float pending = getJumpPendingScale(horse);
            if (pending > 0.0F && pending < 1.0F) {
                setJumpPendingScale(horse, 1.0F);
            }
        }
        if (isRiddenByPlayer(horse)) {
            applyFluidSurface(horse, armor);
        }
    }

    /** Runs after the horse's own tick: keeps it on the fluid surface, handles mid-air jumps. */
    public static void tickHorsePost(AbstractHorse horse) {
        AddonHorseArmorItem armor = equippedArmor(horse);
        if (armor == null) {
            clearAirJumps(horse);
            return;
        }
        if (armor.hasAbility(Ability.FIRE_IMMUNITY)) {
            horse.clearFire();
        }
        if (armor.hasAbility(Ability.FALL_IMMUNITY)) {
            horse.resetFallDistance();
            if (horse.getControllingPassenger() instanceof Player rider) {
                rider.resetFallDistance();
            }
        }

        Player controller = horse.getControllingPassenger() instanceof Player player ? player : null;
        if (controller != null) {
            applyFluidSurface(horse, armor);
        }

        if (horse.onGround()) {
            clearAirJumps(horse);
            return;
        }
        if (controller == null || !armor.hasAbility(Ability.TRIPLE_JUMP)) {
            return;
        }
        float pending = getJumpPendingScale(horse);
        if (pending <= 0.0F) {
            return;
        }
        int used = airJumpsUsed(horse);
        setJumpPendingScale(horse, 0.0F);
        if (used >= MAX_AIR_JUMPS) {
            return;
        }
        horse.setOnGround(false);
        horse.jumpFromGround();
        AIR_JUMPS_USED.put(horse, used + 1);
    }

    /**
     * Keeps a ridden horse standing on the surface of water/lava instead of sinking in.
     * Lifts it to the fluid surface top and marks it on ground so vanilla land movement is used.
     */
    private static void applyFluidSurface(AbstractHorse horse, AddonHorseArmorItem armor) {
        boolean canWalkWater = armor.hasAbility(Ability.WATER_WALK);
        boolean canWalkLava = armor.hasAbility(Ability.LAVA_WALK);
        if (!canWalkWater && !canWalkLava) {
            return;
        }
        Level level = horse.level();
        BlockPos feetPos = horse.blockPosition();
        FluidState feetFluid = level.getFluidState(feetPos);
        TagKey<Fluid> fluidTag = null;
        if (canWalkWater && feetFluid.is(FluidTags.WATER)) {
            fluidTag = FluidTags.WATER;
        } else if (canWalkLava && feetFluid.is(FluidTags.LAVA)) {
            fluidTag = FluidTags.LAVA;
        }
        if (fluidTag == null) {
            return;
        }

        BlockPos topPos = feetPos;
        for (int i = 0; i < 64; i++) {
            BlockPos above = topPos.above();
            if (!level.getFluidState(above).is(fluidTag)) {
                break;
            }
            topPos = above;
        }
        FluidState topFluid = level.getFluidState(topPos);
        double surfaceY = topPos.getY() + topFluid.getHeight(level, topPos);
        double targetY = surfaceY + WATER_SURFACE_OFFSET;
        double horseY = horse.getY();
        Vec3 movement = horse.getDeltaMovement();
        if (horseY < targetY - 0.001D) {
            horse.setPos(horse.getX(), targetY, horse.getZ());
            if (movement.y < 0.0D) {
                horse.setDeltaMovement(movement.x, 0.0D, movement.z);
                movement = horse.getDeltaMovement();
            }
            horse.resetFallDistance();
            horse.setOnGround(true);
        } else if (horseY <= targetY + 0.08D && movement.y <= 0.1D) {
            if (movement.y < 0.0D) {
                horse.setDeltaMovement(movement.x, 0.0D, movement.z);
            }
            horse.resetFallDistance();
            horse.setOnGround(true);
        }
    }

    private static float getJumpPendingScale(AbstractHorse horse) {
        Field field = jumpPendingScaleField();
        if (field == null) {
            return 0.0F;
        }
        try {
            return field.getFloat(horse);
        } catch (IllegalAccessException ignored) {
            return 0.0F;
        }
    }

    private static void setJumpPendingScale(AbstractHorse horse, float value) {
        Field field = jumpPendingScaleField();
        if (field == null) {
            return;
        }
        try {
            field.setFloat(horse, value);
        } catch (IllegalAccessException ignored) {
        }
    }

    private static @Nullable Field jumpPendingScaleField() {
        if (!jumpPendingScaleChecked) {
            jumpPendingScaleChecked = true;
            try {
                Field field = AbstractHorse.class.getDeclaredField("playerJumpPendingScale");
                field.setAccessible(true);
                jumpPendingScaleField = field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return jumpPendingScaleField;
    }

    private static int airJumpsUsed(AbstractHorse horse) {
        Integer used = AIR_JUMPS_USED.get(horse);
        return used != null ? used : 0;
    }

    private static void clearAirJumps(AbstractHorse horse) {
        if (AIR_JUMPS_USED.containsKey(horse)) {
            AIR_JUMPS_USED.remove(horse);
        }
    }
}