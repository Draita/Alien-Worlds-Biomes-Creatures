package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
import xenoworld.Xeno;

/** Register for EntityType.COW (default ctor) and MOOSHROOM (ctx, mooshroom tex, 1f). */
public class AlienCowRenderer<T extends Cow> extends MobRenderer<T, AlienCowModel<T>> {
    private final ResourceLocation tex;
    private final float scale;

    public AlienCowRenderer(EntityRendererProvider.Context ctx) { this(ctx, Xeno.id("textures/entity/alien/cow.png"), 1f); }

    public AlienCowRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienCowModel<>(ctx.bakeLayer(AlienCowModel.LAYER)), 0.6f * scale);
        this.tex = tex; this.scale = scale;
        ResourceLocation glow = ResourceLocation.fromNamespaceAndPath(tex.getNamespace(), tex.getPath().replace(".png", "_glow.png"));
        addLayer(new EyesLayer<T, AlienCowModel<T>>(this) { @Override public RenderType renderType() { return RenderType.eyes(glow); } });
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }

    @Override protected void scale(T e, PoseStack ps, float pt) {
        float s = scale * (e.isBaby() ? 0.5f : 1f);
        ps.scale(s, s, s);
    }
}
