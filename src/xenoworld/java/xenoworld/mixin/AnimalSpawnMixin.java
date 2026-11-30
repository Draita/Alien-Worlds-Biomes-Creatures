package xenoworld.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xenoworld.XenoHostile;

/** Xenoworld ground is alien (moss, calcite, mud) and canopies are dark: animals may spawn on any sturdy ground there. */
@Mixin(Animal.class)
public class AnimalSpawnMixin {
    @Inject(method = "checkAnimalSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void xeno$spawn(EntityType<? extends Animal> t, LevelAccessor l, MobSpawnType s, BlockPos p, RandomSource r, CallbackInfoReturnable<Boolean> cir) {
        if (XenoHostile.xeno(l, p) && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP)) cir.setReturnValue(true);
    }
}
