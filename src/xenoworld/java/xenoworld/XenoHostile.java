package xenoworld;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import xenoworld.mixin.MobAccessor;

/** Hostile world: in Xenoworld biomes passive animals fight back as a herd, hunt players at night, and sheep attack whoever shears them. */
public final class XenoHostile {
    private XenoHostile() {}

    static boolean xeno(Level l, LivingEntity e) { return xeno(l, e.blockPosition()); }
    public static boolean xeno(net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos p) { return l.getBiome(p).unwrapKey().map(k -> k.location().getNamespace().equals(Xeno.ID)).orElse(false); }

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((e, l) -> {
            if (!(e instanceof Animal a) || a instanceof Fleecebeast || a instanceof TamableAnimal t && t.isTame() || !xeno(l, a)) return;
            MobAccessor m = (MobAccessor) a;
            m.xeno$goals().removeAllGoals(g -> g instanceof PanicGoal);
            m.xeno$goals().addGoal(1, new Bite(a));
            m.xeno$targets().addGoal(1, new HurtByTargetGoal(a).setAlertOthers());
            m.xeno$targets().addGoal(3, new NearestAttackableTargetGoal<>(a, Player.class, 10, true, false, p -> l instanceof ServerLevel s && s.isNight()));
        });
        UseEntityCallback.EVENT.register((p, l, hand, e, hit) -> {
            if (!l.isClientSide && e instanceof Sheep s && s.readyForShearing() && p.getItemInHand(hand).is(Items.SHEARS) && xeno(l, s) && !p.getAbilities().instabuild) {
                s.setTarget(p);
                s.setLastHurtByMob(p); // HurtByTargetGoal + alertOthers spreads it to the flock
            }
            return InteractionResult.PASS;
        });
    }

    /** MeleeAttackGoal for mobs with no ATTACK_DAMAGE attribute: damage scales with body size. */
    static final class Bite extends MeleeAttackGoal {
        final PathfinderMob mob;
        Bite(PathfinderMob m) { super(m, 1.3, true); mob = m; }

        @Override
        protected void checkAndPerformAttack(LivingEntity t) {
            if (!canPerformAttack(t)) return;
            resetAttackCooldown();
            mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            t.hurt(mob.damageSources().mobAttack(mob), 1.5f + mob.getBbWidth() * 2.5f);
        }
    }
}
