package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import xenoworld.Xeno;

public class AlienSkeletonRenderer<T extends AbstractSkeleton> extends MobRenderer<T, AlienSkeletonModel<T>> {
    private static final ResourceLocation SKELETON = Xeno.id("textures/entity/alien/skeleton.png");
    private static final RenderType GLOW = RenderType.eyes(Xeno.id("textures/entity/alien/skeleton_glow.png"));
    private final ResourceLocation tex;
    private final float scale;

    public AlienSkeletonRenderer(EntityRendererProvider.Context ctx) { this(ctx, SKELETON, 1f); }

    public AlienSkeletonRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienSkeletonModel<>(ctx.bakeLayer(AlienSkeletonModel.LAYER)), 0.4f * scale);
        this.tex = tex; this.scale = scale;
        addLayer(new EyesLayer<T, AlienSkeletonModel<T>>(this) { @Override public RenderType renderType() { return GLOW; } });
        addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }

    @Override protected void scale(T e, PoseStack pose, float partial) { pose.scale(scale, scale, scale); }
}
