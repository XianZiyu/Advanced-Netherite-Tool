package io.github.xianziyu.advanced_netherite_tool.common.util;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonNautilusArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonNautilusArmorItem.Ability;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared checks and ticking logic for the Advanced Netherite Tool nautilus armor abilities.
 */
public final class NautilusArmorHelper {
    private static final Identifier SPEED_BOOST_MODIFIER_ID = Identifier.fromNamespaceAndPath(Advanced_netherite_tool.MODID, "nautilus_speed_boost");
    private static final double SPEED_BOOST_AMOUNT = 0.5D;
    public static final double GUARDIAN_PROTECT_RADIUS = 3.0D;
    public static final int MINING_FATIGUE_GRACE_TICKS = 400;

    /** Server-side: last game tick at which each player was riding a mining-fatigue-immune nautilus. */
    private static final Map<UUID, Long> LAST_IMMUNE_RIDING_TICK = new ConcurrentHashMap<>();

    private static Field dashCooldownField;

    private NautilusArmorHelper() {
    }

    public static boolean hasAbility(AbstractNautilus nautilus, Ability ability) {
        ItemStack stack = nautilus.getItemBySlot(EquipmentSlot.BODY);
        return stack.getItem() instanceof AddonNautilusArmorItem armor && armor.hasAbility(ability);
    }

    public static boolean pacifiesDrowned(AbstractNautilus nautilus) {
        return hasAbility(nautilus, Ability.PACIFY_DROWNED);
    }

    public static boolean reflectsTridents(AbstractNautilus nautilus) {
        return hasAbility(nautilus, Ability.TRIDENT_REFLECT);
    }

    public static boolean protectsFromGuardians(AbstractNautilus nautilus) {
        return hasAbility(nautilus, Ability.GUARDIAN_PACIFY);
    }

    public static boolean grantsMiningFatigueImmunity(AbstractNautilus nautilus) {
        return hasAbility(nautilus, Ability.MINING_FATIGUE_IMMUNITY);
    }

    /** Whether the player is within 3 blocks of a nautilus wearing gold/diamond nautilus armor. */
    public static boolean isProtectedFromGuardians(Player player) {
        double radiusSqr = GUARDIAN_PROTECT_RADIUS * GUARDIAN_PROTECT_RADIUS;
        List<AbstractNautilus> nautiluses = player.level().getEntitiesOfClass(AbstractNautilus.class,
                player.getBoundingBox().inflate(GUARDIAN_PROTECT_RADIUS),
                nautilus -> nautilus.isAlive() && protectsFromGuardians(nautilus));
        for (AbstractNautilus nautilus : nautiluses) {
            if (nautilus.distanceToSqr(player) <= radiusSqr) {
                return true;
            }
        }
        return false;
    }

    public static boolean isRidingMiningFatigueImmune(Player player) {
        return player.getVehicle() instanceof AbstractNautilus nautilus && grantsMiningFatigueImmunity(nautilus);
    }

    /** True while riding a gold/diamond nautilus, and for 20 seconds after dismounting. */
    public static boolean isProtectedFromMiningFatigue(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        if (isRidingMiningFatigueImmune(player)) {
            return true;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        Long last = LAST_IMMUNE_RIDING_TICK.get(player.getUUID());
        return last != null && level.getGameTime() - last <= MINING_FATIGUE_GRACE_TICKS;
    }

    /** Server-side per-tick tracking for the mining fatigue immunity and its 20 second post-dismount grace period. */
    public static void tickPlayerMiningFatigue(ServerPlayer player) {
        long now = player.level().getGameTime();
        UUID id = player.getUUID();
        boolean riding = isRidingMiningFatigueImmune(player);
        if (riding) {
            LAST_IMMUNE_RIDING_TICK.put(id, now);
        }
        Long last = LAST_IMMUNE_RIDING_TICK.get(id);
        boolean active = riding || (last != null && now - last <= MINING_FATIGUE_GRACE_TICKS);
        if (active) {
            if (player.hasEffect(MobEffects.MINING_FATIGUE)) {
                player.removeEffect(MobEffects.MINING_FATIGUE);
            }
        } else if (last != null) {
            LAST_IMMUNE_RIDING_TICK.remove(id);
        }
    }

    /** Runs on both logical sides: +50% movement speed (nautilus swim/dash speed) and zero dash cooldown. */
    public static void tickNautilusAbilities(AbstractNautilus nautilus) {
        boolean speedBoost = hasAbility(nautilus, Ability.SPEED_BOOST);
        AttributeInstance speed = nautilus.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            if (speedBoost) {
                if (!speed.hasModifier(SPEED_BOOST_MODIFIER_ID)) {
                    speed.addTransientModifier(new AttributeModifier(SPEED_BOOST_MODIFIER_ID, SPEED_BOOST_AMOUNT, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
            } else if (speed.hasModifier(SPEED_BOOST_MODIFIER_ID)) {
                speed.removeModifier(SPEED_BOOST_MODIFIER_ID);
            }
        }

        if (hasAbility(nautilus, Ability.NO_DASH_COOLDOWN)) {
            Field field = dashCooldownField();
            if (field != null) {
                try {
                    field.setInt(nautilus, 0);
                } catch (IllegalAccessException ignored) {
                }
            }
        }
    }

    private static Field dashCooldownField() {
        if (dashCooldownField == null) {
            Field found = null;
            try {
                found = AbstractNautilus.class.getDeclaredField("dashCooldown");
            } catch (NoSuchFieldException ignored) {
            }
            if (found == null) {
                for (Field field : AbstractNautilus.class.getDeclaredFields()) {
                    if (field.getType() == int.class && field.getName().toLowerCase(Locale.ROOT).contains("dash")) {
                        found = field;
                        break;
                    }
                }
            }
            if (found != null) {
                found.setAccessible(true);
            }
            dashCooldownField = found;
        }
        return dashCooldownField;
    }
}