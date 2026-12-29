package net.frank.mc3ver.dragon;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import org.jspecify.annotations.Nullable;

/**
 * Greift das Monster an, das den Besitzer des Drachen zuletzt getroffen hat (Nahkampf oder Geschoss). Analog zu
 * Vanillas OwnerHurtByTargetGoal, aber für OwnableEntity statt TamableAnimal und nur gegen Enemy.
 */
final class GuardOwnerGoal extends TargetGoal {

    private final PearDragon dragon;

    @Nullable
    private LivingEntity attacker;

    private int lastHandledTimestamp;

    GuardOwnerGoal(PearDragon dragon) {
        super(dragon, false);
        this.dragon = dragon;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = dragon.getOwner();
        LivingEntity candidate = owner != null ? owner.getLastHurtByMob() : null;
        int hurtTimestamp = owner != null ? owner.getLastHurtByMobTimestamp() : 0;
        if (!PearDragonLogic.shouldGuardOwner(
                owner != null, candidate instanceof Enemy, hurtTimestamp, lastHandledTimestamp)) {
            return false;
        }
        if (!canAttack(candidate, TargetingConditions.DEFAULT)) {
            return false;
        }
        this.attacker = candidate;
        return true;
    }

    @Override
    public void start() {
        mob.setTarget(attacker);
        LivingEntity owner = dragon.getOwner();
        if (owner != null) {
            lastHandledTimestamp = owner.getLastHurtByMobTimestamp();
        }
        super.start();
    }

    /** Merkt sich den aktuellen Treffer am Besitzer als erledigt, damit calmDown() nicht sofort neu auslöst. */
    void calmDown() {
        LivingEntity owner = dragon.getOwner();
        if (owner != null) {
            lastHandledTimestamp = owner.getLastHurtByMobTimestamp();
        }
        attacker = null;
    }
}
