package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import xenoworld.Xeno;

/** No collar/armor layers (tame collar skipped). */
public class AlienWolfRenderer extends MobRenderer<Wolf, AlienWolfModel> {
    private final ResourceLocation tex;
    private final float scale;

    public AlienWolfRenderer(EntityRendererProvider.Context ctx) { this(ctx, Xeno.id("textures/entity/alien/wolf.png"), 1f); }

    public AlienWolfRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienWolfModel(ctx.bakeLayer(AlienWolfModel.LAYER)), 0.5f * scale);
        this.tex = tex; this.scale = scale;
    }

    @Override public ResourceLocation getTextureLocation(Wolf e) { return tex; }

    @Override protected void scale(Wolf e, PoseStack ps, float partial) {
        float s = scale * (e.isBaby() ? 0.5f : 1f);
        ps.scale(s, s, s);
    }
}
