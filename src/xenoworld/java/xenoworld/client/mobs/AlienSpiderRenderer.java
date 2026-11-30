package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Spider;
import xenoworld.Xeno;

/** Spider + cave spider. Glow texture is the base texture name with _glow suffix. */
public class AlienSpiderRenderer<T extends Spider> extends MobRenderer<T, AlienSpiderModel<T>> {
    private final ResourceLocation tex;
    private final float scale;

    public AlienSpiderRenderer(EntityRendererProvider.Context ctx) { this(ctx, Xeno.id("textures/entity/alien/spider.png"), 1f); }

    public AlienSpiderRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienSpiderModel<>(ctx.bakeLayer(AlienSpiderModel.LAYER)), 0.8f * scale);
        this.tex = tex; this.scale = scale;
        RenderType glow = RenderType.eyes(tex.withPath(tex.getPath().replace(".png", "_glow.png")));
        addLayer(new EyesLayer<T, AlienSpiderModel<T>>(this) { @Override public RenderType renderType() { return glow; } });
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }

    @Override protected void scale(T e, PoseStack pose, float partial) { pose.scale(scale, scale, scale); }

    @Override protected float getFlipDegrees(T e) { return 180f; }
}
