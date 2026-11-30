package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Chicken;
import xenoworld.Xeno;

public class AlienChickenRenderer extends MobRenderer<Chicken, AlienChickenModel> {
    private final ResourceLocation tex;
    private final float scale;

    public AlienChickenRenderer(EntityRendererProvider.Context ctx) { this(ctx, Xeno.id("textures/entity/alien/chicken.png"), 1f); }

    public AlienChickenRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienChickenModel(ctx.bakeLayer(AlienChickenModel.LAYER)), 0.3f * scale);
        this.tex = tex; this.scale = scale;
    }

    @Override public ResourceLocation getTextureLocation(Chicken e) { return tex; }

    @Override protected void scale(Chicken e, PoseStack ps, float partial) {
        float s = scale * (e.isBaby() ? 0.5f : 1f);
        ps.scale(s, s, s);
    }

    /** same flap bob as vanilla ChickenRenderer */
    @Override protected float getBob(Chicken e, float partial) {
        float f = Mth.lerp(partial, e.oFlap, e.flap), g = Mth.lerp(partial, e.oFlapSpeed, e.flapSpeed);
        return (Mth.sin(f) + 1f) * g;
    }
}
