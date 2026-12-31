package io.github.xianziyu.advanced_netherite_tool.common.event;

import io.github.xianziyu.advanced_netherite_tool.Advanced_netherite_tool;
import io.github.xianziyu.advanced_netherite_tool.common.ai.FleePacifiedNautilusGoal;
import io.github.xianziyu.advanced_netherite_tool.common.ai.FleePacifiedWolfGoal;
import io.github.xianziyu.advanced_netherite_tool.common.ai.PhantomFleePacifiedWolfGoal;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonHorseArmorItem.Ability;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem;
import io.github.xianziyu.advanced_netherite_tool.common.item.AddonWolfArmorItem.Extra;
import io.github.xianziyu.advanced_netherite_tool.common.util.HorseArmorHelper;
import io.github.xianziyu.advanced_netherite_tool.common.util.NautilusArmorHelper;
import io.github.xianziyu.advanced_netherite_tool.common.util.WolfPacifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = Advanced_netherite_tool.MODID)
public final class ModEvents {
    private ModEvents() {
    }

    private static ItemStack wolfArmorStack(LivingEntity entity) {
        if (!(entity instanceof Wolf)) {
            return ItemStack.EMPTY;
        }
        return entity.getItemBySlot(EquipmentSlot.BODY);
    }

    /** One matching material repairs the wolf armor to full durability in an anvil. */
    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        if (!(left.getItem() instanceof AddonWolfArmorItem armor) || !left.isDamaged()) {
            return;
        }
        ItemStack right = event.getRight();
        if (right.isEmpty() || !armor.canRepairWith(right)) {
            return;
        }
        ItemStack output = left.copy();
        output.setDamageValue(0);
        String name = event.getName();
        if (name != null && !name.isEmpty()) {
            output.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        int vanillaXp = event.getVanillaResult() != null ? event.getVanillaResult().xpCost() : 0;
        event.setOutput(output);
        event.setXpCost(Math.max(vanillaXp, 1));
        event.setMaterialCost(1);
    }

    /**
     * Pacify checks:
     * - Wolf: Phantoms / Piglins / Endermen (Advanced Netherite tags + IAdvancedHooks; AN's own listener only covers players).
     * - Nautilus: iron/diamond armor makes Drowned refuse to target the nautilus.
     * - Guardian: players within 3 blocks of a gold/diamond armored nautilus cannot be targeted.
     */
    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getOriginalAboutToBeSetTarget();
        LivingEntity attacker = event.getEntity();
        if (target == null) {
            return;
        }
        if (target instanceof Wolf wolf) {
            if (attacker.getLastHurtByMob() == target) {
                return;
            }
            if (WolfPacifier.isPacifiedBy(attacker, wolf)) {
                event.setNewAboutToBeSetTarget(null);
            }
            return;
        }
        if (attacker instanceof Drowned && target instanceof AbstractNautilus nautilus && NautilusArmorHelper.pacifiesDrowned(nautilus)) {
            event.setNewAboutToBeSetTarget(null);
            return;
        }
        if (attacker instanceof Guardian && target instanceof Player player && NautilusArmorHelper.isProtectedFromGuardians(player)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    /** Adds skeleton-style wolf avoidance to Phantoms and Endermen, and nautilus avoidance to Drowned. */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob instanceof Phantom phantom) {
            if (mob.goalSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof PhantomFleePacifiedWolfGoal)) {
                mob.goalSelector.addGoal(0, new PhantomFleePacifiedWolfGoal(phantom));
            }
        } else if (mob instanceof Enderman && mob instanceof PathfinderMob pathfinder) {
            if (mob.goalSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof FleePacifiedWolfGoal)) {
                mob.goalSelector.addGoal(0, new FleePacifiedWolfGoal(pathfinder));
            }
        } else if (mob instanceof Drowned drowned) {
            if (mob.goalSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof FleePacifiedNautilusGoal)) {
                mob.goalSelector.addGoal(0, new FleePacifiedNautilusGoal(drowned));
            }
        }
    }

    /** Horse armor: full jump charge and fire suppression must be applied before the horse ticks. */
    @SubscribeEvent
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof AbstractHorse horse) {
            HorseArmorHelper.tickHorsePre(horse);
        }
    }

    /**
     * Piglins run on a brain, not goals: regular Piglins use their vanilla AVOID_TARGET memory
     * (Activity.AVOID walks away from it at speed 1.0, distance 12); Piglin Brutes have no AVOID
     * activity in vanilla, so they get an away walk target directly.
     * Also ticks nautilus/horse armor passive abilities, player mining fatigue immunity, and guardian target cleanup.
     */
    @SubscribeEvent
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof AbstractHorse horse) {
            HorseArmorHelper.tickHorsePost(horse);
            return;
        }
        if (event.getEntity() instanceof AbstractNautilus nautilus) {
            NautilusArmorHelper.tickNautilusAbilities(nautilus);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            NautilusArmorHelper.tickPlayerMiningFatigue(player);
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel)) {
            return;
        }
        if (mob instanceof Guardian guardian && guardian.getTarget() instanceof Player player && NautilusArmorHelper.isProtectedFromGuardians(player)) {
            guardian.setTarget(null);
        }
        if (!(mob instanceof Piglin) && !(mob instanceof PiglinBrute)) {
            return;
        }
        Wolf wolf = WolfPacifier.findNearestPacifyingWolf(mob, FleePacifiedWolfGoal.FLEE_RANGE, 3.0D);
        if (wolf == null) {
            return;
        }
        if (mob instanceof Piglin piglin) {
            Brain<Piglin> brain = piglin.getBrain();
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, wolf, 20L);
        } else if (mob instanceof PiglinBrute brute) {
            Brain<PiglinBrute> brain = brute.getBrain();
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            Vec3 away = brute.position().subtract(wolf.position());
            away = new Vec3(away.x, 0.0D, away.z);
            if (away.horizontalDistanceSqr() < 0.01D) {
                away = new Vec3(brute.getRandom().nextDouble() - 0.5D, 0.0D, brute.getRandom().nextDouble() - 0.5D);
                if (away.horizontalDistanceSqr() < 0.01D) {
                    away = new Vec3(1.0D, 0.0D, 0.0D);
                }
            }
            Vec3 target = brute.position().add(away.normalize().scale(12.0D));
            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 1.2F, 0));
        }
    }

    /**
     * Iron/diamond nautilus armor: while ridden, tridents hitting the rider or the mount are reflected back at the thrower.
     */
    private static void reflectTrident(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ThrownTrident trident)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        AbstractNautilus nautilus = null;
        Player rider = null;
        if (victim instanceof Player player && player.getVehicle() instanceof AbstractNautilus n) {
            nautilus = n;
            rider = player;
        } else if (victim instanceof AbstractNautilus n) {
            nautilus = n;
            if (n.getFirstPassenger() instanceof Player player) {
                rider = player;
            }
        }
        if (nautilus == null || !NautilusArmorHelper.reflectsTridents(nautilus)) {
            return;
        }
        Entity owner = trident.getOwner();
        if (owner == null || owner == victim || owner == rider || owner == nautilus) {
            return;
        }
        event.setCanceled(true);
        if (!(trident.level() instanceof ServerLevel)) {
            return;
        }
        Entity reflector = rider != null ? rider : nautilus;
        Vec3 direction = owner.getEyePosition().subtract(trident.position());
        if (direction.lengthSqr() < 1.0E-4D) {
            direction = reflector.getLookAngle();
        }
        double speed = Math.max(trident.getDeltaMovement().length(), 1.5D);
        trident.setOwner(reflector);
        trident.setDeltaMovement(direction.normalize().scale(speed));
    }

    /** Gold/diamond nautilus armor: riders never receive Mining Fatigue (also for 20s after dismounting). */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() == null || !event.getEffectInstance().is(MobEffects.MINING_FATIGUE)) {
            return;
        }
        if (NautilusArmorHelper.isProtectedFromMiningFatigue(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** Emerald/diamond horse armor: the horse and its rider take no fall damage. */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof AbstractHorse horse && HorseArmorHelper.hasAbility(horse, Ability.FALL_IMMUNITY)) {
            event.setCanceled(true);
            horse.resetFallDistance();
            return;
        }
        if (entity instanceof Player player && player.getVehicle() instanceof AbstractHorse horse
                && HorseArmorHelper.hasAbility(horse, Ability.FALL_IMMUNITY)) {
            event.setCanceled(true);
            player.resetFallDistance();
        }
    }

    /** Negates low (<= 1), fire and magic damage on a wolf wearing the matching armor; gold horse armor negates fire damage; reflects tridents on nautilus riders. */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        reflectTrident(event);
        if (event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity instanceof AbstractHorse horse && event.getSource().is(DamageTypeTags.IS_FIRE)
                && HorseArmorHelper.hasAbility(horse, Ability.FIRE_IMMUNITY)) {
            event.setCanceled(true);
            horse.clearFire();
            return;
        }
        ItemStack stack = wolfArmorStack(entity);
        if (!(stack.getItem() instanceof AddonWolfArmorItem armor)) {
            return;
        }
        float amount = event.getAmount();
        if (armor.hasExtra(Extra.NEGATE_LOW_DAMAGE) && amount > 0.0F && amount <= 1.0F) {
            event.setCanceled(true);
        } else if (armor.hasExtra(Extra.NEGATE_FIRE) && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            event.setCanceled(true);
        } else if (armor.hasExtra(Extra.NEGATE_MAGIC) && event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            event.setCanceled(true);
        }
    }

    /** Diamond wolf armor loses exactly 1 durability per hit. */
    @SubscribeEvent
    public static void onArmorHurt(ArmorHurtEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack stack = wolfArmorStack(entity);
        if (!(stack.getItem() instanceof AddonWolfArmorItem armor) || !armor.hasExtra(Extra.FIXED_DURABILITY_LOSS)) {
            return;
        }
        Float original = event.getOriginalDamage(EquipmentSlot.BODY);
        if (original != null && original > 0.0F) {
            event.setNewDamage(EquipmentSlot.BODY, 1.0F);
        }
    }
}