package xenoworld;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

/** Alien hexapod grazer: docile until sheared or hit, then hostile until its wool regrows. */
public class Fleecebeast extends Sheep {
    private static final DyeColor[] COATS = {DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.BLACK, DyeColor.GRAY, DyeColor.LIGHT_BLUE};
    private int angerUntil;

    public Fleecebeast(EntityType<? extends Sheep> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Sheep.createAttributes().add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(g -> g instanceof PanicGoal);
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override public boolean doHurtTarget(Entity target) {
        return target.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean shears = player.getItemInHand(hand).is(Items.SHEARS), was = isSheared();
        var result = super.mobInteract(player, hand);
        if (shears && !was && isSheared() && result.consumesAction() && !level().isClientSide) {
            provoke(player);
            level().getEntitiesOfClass(Fleecebeast.class, getBoundingBox().inflate(12), f -> f != this && f.isAlive()).forEach(f -> f.provoke(player));
        }
        return result;
    }

    private void provoke(Player player) { setTarget(player); angerUntil = tickCount + 600; }

    @Override public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getTarget() != null && !isSheared() && getLastHurtByMob() == null && tickCount > angerUntil) setTarget(null);
    }

    @Override public Sheep getBreedOffspring(ServerLevel level, AgeableMob mate) {
        var child = Xeno.FLEECEBEAST.create(level);
        if (child != null) child.setColor(random.nextBoolean() ? getColor() : ((Sheep) mate).getColor());
        return child;
    }

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, @Nullable SpawnGroupData data) {
        var out = super.finalizeSpawn(level, diff, reason, data);
        setColor(COATS[random.nextInt(COATS.length)]);
        return out;
    }

    /** One table for every coat; it checks shearing itself. */
    @Override public ResourceKey<LootTable> getDefaultLootTable() { return getType().getDefaultLootTable(); }
}
