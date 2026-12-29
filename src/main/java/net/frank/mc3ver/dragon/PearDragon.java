package net.frank.mc3ver.dragon;

import java.util.Optional;
import net.frank.mc3ver.tree.PearTreeItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Birnbaumdrache: kleiner, friedlicher Drache, der in der Krone eines alten Birnbaums von Sitzplatz zu Sitzplatz
 * fliegt. Birnen locken ihn herunter und besänftigen ihn; wer ihn schlägt, wird gebissen. Mit genug Birnen wächst er
 * zum Reittier heran. Er gehört dann dem Spieler, der ihm die letzte Birne gab; nur der sattelt, fliegt und färbt ihn,
 * und der Drache verteidigt ihn gegen angreifende Monster.
 */
public class PearDragon extends PathfinderMob implements OwnableEntity {

    private static final EntityDataAccessor<Integer> PEARS_EATEN =
            SynchedEntityData.defineId(PearDragon.class, EntityDataSerializers.INT);
    // Farb-ID nach DyeColor, NO_DYE = ungefärbt
    private static final EntityDataAccessor<Integer> DYE =
            SynchedEntityData.defineId(PearDragon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER =
            SynchedEntityData.defineId(PearDragon.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final int NO_DYE = -1;
    private static final String OWNER_TAG = "Owner";
    private static final String DYE_TAG = "DyeColor";
    private static final String PEARS_EATEN_TAG = "PearsEaten";
    private static final String HEALTH_TAG = "Health";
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
                .add(Attributes.MAX_HEALTH, PearDragonLogic.BABY_MAX_HEALTH)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, PearDragonLogic.BABY_ATTACK_DAMAGE)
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PEARS_EATEN, 0);
        builder.define(DYE, NO_DYE);
        builder.define(OWNER, Optional.empty());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(PEARS_EATEN_TAG, pearsEaten());
        output.storeNullable(DYE_TAG, DyeColor.CODEC, getDye());
        EntityReference.store(getOwnerReference(), output, OWNER_TAG);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setPearsEaten(input.getIntOr(PEARS_EATEN_TAG, 0));
        // LivingEntity.readAdditionalSaveData kappt Health auf den vorher geladenen MAX_HEALTH-Wert
        setHealth(input.getFloatOr(HEALTH_TAG, getMaxHealth()));
        setDye(input.read(DYE_TAG, DyeColor.CODEC).orElse(null));
        entityData.set(OWNER, Optional.ofNullable(EntityReference.read(input, OWNER_TAG)));
    }

    /** Leer, solange der Drache noch wächst. */
    @Override
    @Nullable
    public EntityReference<LivingEntity> getOwnerReference() {
        return entityData.get(OWNER).orElse(null);
    }

    private boolean isOwnedBy(@Nullable Entity entity) {
        EntityReference<LivingEntity> owner = getOwnerReference();
        return entity instanceof LivingEntity living && owner != null && owner.matches(living);
    }

    private boolean belongsToSomeoneElse(Player player) {
        EntityReference<LivingEntity> owner = getOwnerReference();
        return owner != null && !owner.matches(player);
    }

    // Verschont den Drachen beim Rundumschlag (Sweep) und bei Ziel-Abfragen des Besitzers, analog TamableAnimal
    @Override
    protected boolean considersEntityAsAlly(Entity entity) {
        return isOwnedBy(entity) || super.considersEntityAsAlly(entity);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !isOwnedBy(target) && super.canAttack(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (isOwnedBy(target)) {
            return;
        }
        super.setTarget(target);
    }

    /** Farbe von Nackenkamm und Blatträndern, null = ungefärbt. */
    @Nullable
    public DyeColor getDye() {
        int id = entityData.get(DYE);
        return id == NO_DYE ? null : DyeColor.byId(id);
    }

    private void setDye(@Nullable DyeColor dye) {
        entityData.set(DYE, dye == null ? NO_DYE : dye.getId());
    }

    private int pearsEaten() {
        return entityData.get(PEARS_EATEN);
    }

    private void setPearsEaten(int pears) {
        entityData.set(PEARS_EATEN, pears);
        setBaseAttribute(Attributes.SCALE, PearDragonLogic.scale(pears));
        setBaseAttribute(Attributes.MAX_HEALTH, PearDragonLogic.maxHealth(pears));
        setBaseAttribute(Attributes.ATTACK_DAMAGE, PearDragonLogic.attackDamage(pears));
    }

    private void setBaseAttribute(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public boolean isGrown() {
        return PearDragonLogic.isGrown(pearsEaten());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(2, new TemptGoal(this, 1.0, stack -> stack.is(PearTreeItems.PEAR), false));
        goalSelector.addGoal(3, new PerchGoal(this));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0f));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new GuardOwnerGoal(this));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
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
        if (!onGround() && movement.y < 0.0 && !isVehicle()) {
            setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
        }
    }

    public float wingSpread(float partialTicks) {
        return Mth.lerp(partialTicks, oldWingSpread, wingSpread);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(PearTreeItems.PEAR) || !wantsPear()) {
            if (belongsToSomeoneElse(player) && isReservedForOwner(player, stack)) {
                return refuse(player);
            }
            DyeColor dye = stack.get(DataComponents.DYE);
            // Nur der großgefütterte, also zahme Drache lässt sich färben
            return dye != null && isGrown() && dye != getDye()
                    ? dye(player, hand, stack, dye)
                    : saddleOrRide(player, hand, stack);
        }
        if (level() instanceof ServerLevel level) {
            usePlayerItem(player, hand, stack);
            if (!isGrown()) {
                setPearsEaten(pearsEaten() + 1);
            }
            heal(PearDragonLogic.PEAR_HEALING);
            if (isGrown() && getOwnerReference() == null) {
                entityData.set(OWNER, Optional.of(EntityReference.of(player)));
            }
            calmDown();
            playSound(ModPearDragon.EAT_SOUND);
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.0, getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        }
        return InteractionResult.SUCCESS;
    }

    // Satteln, Färben, Scheren und Aufsteigen; anderes in der Hand (Essen, Namensschild) bleibt benutzbar
    private boolean isReservedForOwner(Player player, ItemStack stack) {
        return stack.has(DataComponents.DYE)
                || isEquippableInSlot(stack, EquipmentSlot.SADDLE)
                || (isSaddled() && !isVehicle() && !player.isSecondaryUseActive());
    }

    // SUCCESS, weil Vanilla den Sattel nach PASS oder FAIL selbst auflegen würde (Player.interactOn)
    private InteractionResult refuse(Player player) {
        if (!level().isClientSide()) {
            player.sendOverlayMessage(
                    Component.translatable("message.mc3ver.pear_dragon_owned").withStyle(ChatFormatting.YELLOW));
        }
        return InteractionResult.SUCCESS;
    }

    // Die Schere wirkt in Entity.interact, noch vor mobInteract
    @Override
    protected boolean canShearEquipment(Player player) {
        return super.canShearEquipment(player) && !belongsToSomeoneElse(player);
    }

    private InteractionResult dye(Player player, InteractionHand hand, ItemStack stack, DyeColor color) {
        if (!level().isClientSide()) {
            usePlayerItem(player, hand, stack);
            setDye(color);
            playSound(SoundEvents.DYE_USE);
        }
        return InteractionResult.SUCCESS;
    }

    private boolean wantsPear() {
        return !isGrown() || getOwnerReference() == null || getHealth() < getMaxHealth() || getTarget() != null;
    }

    private InteractionResult saddleOrRide(Player player, InteractionHand hand, ItemStack stack) {
        if (isSaddled() && !isVehicle() && !player.isSecondaryUseActive()) {
            if (!level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        if (isEquippableInSlot(stack, EquipmentSlot.SADDLE)) {
            return stack.interactLivingEntity(player, this, hand);
        }
        return super.mobInteract(player, hand);
    }

    // Einen Sattel trägt nur der ausgewachsene Drache
    @Override
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.SADDLE ? isAlive() && isGrown() : super.canUseSlot(slot);
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return isSaddled() && getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    // Eigene Ziele (Angriff, Lockruf, Sitzplatz) ruhen, solange ein Spieler lenkt
    @Override
    protected void updateControlFlags() {
        super.updateControlFlags();
        if (getControllingPassenger() instanceof Player) {
            goalSelector.setControlFlag(Goal.Flag.MOVE, false);
            goalSelector.setControlFlag(Goal.Flag.LOOK, false);
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        getNavigation().stop();
    }

    // Wo der Reiter absteigt, ist das neue Zuhause; im alten Baum wäre er sonst weg, sobald man sich umdreht
    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        setHomeTo(blockPosition(), PearDragonLogic.PARKING_RADIUS);
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        setRot(rider.getYRot(), rider.getXRot() * 0.5f);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    /** Vorwärts fliegt in Blickrichtung, auch steil nach oben und unten; Springen steigt. */
    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 selfInput) {
        float pitch = rider.getXRot() * Mth.DEG_TO_RAD;
        float forward = rider.zza < 0.0f ? rider.zza * 0.5f : rider.zza;
        double up = -Mth.sin(pitch) * forward + (rider.isJumping() ? 0.5 : 0.0);
        return new Vec3(rider.xxa * 0.5, up, Mth.cos(pitch) * forward);
    }

    @Override
    public void travel(Vec3 input) {
        if (getControllingPassenger() instanceof Player) {
            float acceleration = PearDragonLogic.RIDE_ACCELERATION;
            travelFlying(input, acceleration, acceleration, acceleration);
        } else {
            super.travel(input);
        }
    }

    // Laufende Ziel-Goals merken sich den Angreifer und würden setTarget(null) rückgängig machen
    private void calmDown() {
        setLastHurtByMob(null);
        for (WrappedGoal wrapped : targetSelector.getAvailableGoals()) {
            if (wrapped.isRunning()) {
                wrapped.stop();
            }
            if (wrapped.getGoal() instanceof GuardOwnerGoal guard) {
                guard.calmDown();
            }
        }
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

    /**
     * Fliegt zu einem freien Platz auf Laub oder Holz der Krone. Ohne Krone am Zuhause (Spawn-Ei, abgestellt)
     * fliegt er frei umher, so weit das Zuhause es erlaubt.
     */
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
            if (!mob.hasHome() || mob.isSaddled()) {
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
            // Schon in der Krone: sitzen bleiben und später neu suchen
            return isCrown(mob.getBlockStateOn()) ? null : super.getPosition();
        }

        private static boolean isCrown(BlockState state) {
            return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS);
        }

        @Nullable
        private BlockPos perchInColumn(BlockPos column) {
            for (int dy = PearDragonLogic.PERCH_ABOVE; dy >= -PearDragonLogic.PERCH_BELOW; dy--) {
                BlockPos pos = column.above(dy);
                BlockState below = mob.level().getBlockState(pos.below());
                if (!below.isAir()) {
                    return isCrown(below) && fits(pos) ? pos : null;
                }
            }
            return null;
        }

        // Ausgewachsen braucht er mehr Platz als einen Block
        private boolean fits(BlockPos pos) {
            return mob.level()
                    .noCollision(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(pos)));
        }
    }
}
