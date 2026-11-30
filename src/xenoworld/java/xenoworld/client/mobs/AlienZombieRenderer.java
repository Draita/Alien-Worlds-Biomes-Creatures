package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import xenoworld.Xeno;

public class AlienZombieRenderer<T extends Zombie> extends MobRenderer<T, AlienZombieModel<T>> {
    private static final ResourceLocation ZOMBIE = Xeno.id("textures/entity/alien/zombie.png");
    private static final RenderType GLOW = RenderType.eyes(Xeno.id("textures/entity/alien/zombie_glow.png"));
    private final ResourceLocation tex;
    private final float scale;

    public AlienZombieRenderer(EntityRendererProvider.Context ctx) { this(ctx, ZOMBIE, 1f); }

    public AlienZombieRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienZombieModel<>(ctx.bakeLayer(AlienZombieModel.LAYER)), 0.5f * scale);
        this.tex = tex; this.scale = scale;
        addLayer(new EyesLayer<T, AlienZombieModel<T>>(this) { @Override public RenderType renderType() { return GLOW; } });
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }

    @Override protected void scale(T e, PoseStack pose, float partial) {
        float s = scale * (e.isBaby() ? 0.5f : 1f);
        pose.scale(s, s, s);
    }
}
