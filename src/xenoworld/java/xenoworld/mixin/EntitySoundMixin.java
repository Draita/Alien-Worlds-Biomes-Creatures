package xenoworld.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xenoworld.XenoMobs;

/** Alien mobs (xenoworld:* types built from vanilla classes) play the alien version of every entity sound. */
@Mixin(Entity.class)
public class EntitySoundMixin {
    @ModifyVariable(method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", at = @At("HEAD"), argsOnly = true)
    private SoundEvent xeno$alien(SoundEvent s) { return XenoMobs.sound((Entity) (Object) this, s); }
}
