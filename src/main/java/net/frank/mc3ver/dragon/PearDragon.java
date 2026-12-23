package net.frank.mc3ver.dragon;

import net.frank.mc3ver.tree.PearTreeItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Birnbaumdrache: kleiner, friedlicher Drache, der in der Krone eines alten Birnbaums von Sitzplatz zu Sitzplatz
 * fliegt. Birnen locken ihn herunter und besänftigen ihn; wer ihn schlägt, wird gebissen.
 */
public class PearDragon extends PathfinderMob {

    private static final float WING_STEP = 0.2f;

    // Nur Anzeige: 0 = Flügel angelegt, 1 = ausgebreitet
    private float wingSpread;
    private float oldWingSpread;

    public PearDragon(EntityType<? extends PearDragon> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl<>(this, 20, false);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                // Reicht vom Wipfel bis zum Spieler auf der Lichtung
                .add(Attributes.FOLLOW_RANGE, PearDragonLogic.TERRITORY_RADIUS)
                .add(Attributes.TEMPT_RANGE, 24.0);
    }

    /** Setzt bei der Welterzeugung einen Drachen auf den Wipfel; dort bleibt er zu Hause. */
    public static void settle(ServerLevelAccessor level, BlockPos crownTop) {
        PearDragon dragon = ModPearDragon.PEAR_DRAGON.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (dragon == null) {
            return;
        }
        dragon.setPersistenceRequired();
        dragon.setHomeTo(crownTop, PearDragonLogic.TERRITORY_RADIUS);
        dragon.snapTo(crownTop.getX() + 0.5, crownTop.getY(), crownTop.getZ() + 0.5, 0.0f, 0.0f);
        dragon.finalizeSpawn(level, level.getCurrentDifficultyAt(crownTop), EntitySpawnReason.STRUCTURE, null);
        level.addFreshEntityWithPassengers(dragon);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(2, new TemptGoal(this, 1.0, stack -> stack.is(PearTreeItems.PEAR), false));
        goalSelector.addGoal(3, new PerchGoal(this));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0f));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        oldWingSpread = wingSpread;
        wingSpread = Mth.clamp(wingSpread + (onGround() ? -WING_STEP : WING_STEP), 0.0f, 1.0f);
        // Gleitet herab statt zu fallen
        Vec3 movement = getDeltaMovement();
        if (!onGround() && movement.y < 0.0) {
            setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
        }
    }

    public float wingSpread(float partialTicks) {
        return Mth.lerp(partialTicks, oldWingSpread, wingSpread);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(PearTreeItems.PEAR)) {
            return super.mobInteract(player, hand);
        }
        if (level() instanceof ServerLevel level) {
            usePlayerItem(player, hand, stack);
            heal(PearDragonLogic.PEAR_HEALING);
            calmDown();
            playSound(ModPearDragon.EAT_SOUND);
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.0, getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        }
        return InteractionResult.SUCCESS;
    }

    // Ein laufendes HurtByTargetGoal merkt sich den Angreifer und würde setTarget(null) rückgängig machen
    private void calmDown() {
        setLastHurtByMob(null);
        targetSelector.getAvailableGoals().stream()
                .filter(WrappedGoal::isRunning)
                .forEach(WrappedGoal::stop);
        setTarget(null);
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    // Eine Leine würde sein Zuhause überschreiben (Mob.setHomeTo); er gehört in seinen Baum
    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModPearDragon.AMBIENT_SOUND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModPearDragon.HURT_SOUND;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModPearDragon.DEATH_SOUND;
    }

    /** Fliegt zu einem freien Platz auf Laub oder Holz der Krone; ohne Zuhause (Spawn-Ei) frei umher. */
    private static class PerchGoal extends WaterAvoidingRandomFlyingGoal {

        private static final int ATTEMPTS = 10;
        // Im Mittel so viele Ticks sitzt er, bevor er weiterfliegt; Vanilla-Vögel 120
        private static final int INTERVAL = 60;

        PerchGoal(PearDragon dragon) {
            super(dragon, 1.0);
            setInterval(INTERVAL);
        }

        @Override
        @Nullable
        protected Vec3 getPosition() {
            if (!mob.hasHome()) {
                return super.getPosition();
            }
            for (int i = 0; i < ATTEMPTS; i++) {
                BlockPos perch = perchInColumn(mob.getHomePosition()
                        .offset(
                                mob.getRandom()
                                        .nextIntBetweenInclusive(
                                                -PearDragonLogic.PERCH_RADIUS, PearDragonLogic.PERCH_RADIUS),
                                0,
                                mob.getRandom()
                                        .nextIntBetweenInclusive(
                                                -PearDragonLogic.PERCH_RADIUS, PearDragonLogic.PERCH_RADIUS)));
                if (perch != null) {
                    return Vec3.atBottomCenterOf(perch);
                }
            }
            return null;
        }

        @Nullable
        private BlockPos perchInColumn(BlockPos column) {
            for (int dy = PearDragonLogic.PERCH_ABOVE; dy >= -PearDragonLogic.PERCH_BELOW; dy--) {
                BlockPos pos = column.above(dy);
                BlockState below = mob.level().getBlockState(pos.below());
                if (!below.isAir()) {
                    boolean crown = below.is(BlockTags.LEAVES) || below.is(BlockTags.LOGS);
                    boolean free = mob.level().isEmptyBlock(pos) && mob.level().isEmptyBlock(pos.above());
                    return crown && free ? pos : null;
                }
            }
            return null;
        }
    }
}
