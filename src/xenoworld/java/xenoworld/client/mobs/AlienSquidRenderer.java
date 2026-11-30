package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Squid;
import xenoworld.Xeno;

/** Register for SQUID (ctx ctor) and GLOW_SQUID (ctx, glow_squid.png, scale): glow when texture path contains "glow". */
public class AlienSquidRenderer<T extends Squid> extends MobRenderer<T, AlienSquidModel<T>> {
    private final ResourceLocation tex;
    private final float scale;
    private final boolean glow;

    public AlienSquidRenderer(EntityRendererProvider.Context ctx) { this(ctx, Xeno.id("textures/entity/alien/squid.png"), 1f); }

    public AlienSquidRenderer(EntityRendererProvider.Context ctx, ResourceLocation tex, float scale) {
        super(ctx, new AlienSquidModel<>(ctx.bakeLayer(AlienSquidModel.LAYER)), 0.7f * scale);
        this.tex = tex; this.scale = scale; this.glow = tex.getPath().contains("glow");
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }

    @Override protected RenderType getRenderType(T e, boolean bodyVisible, boolean translucent, boolean glowing) {
        return bodyVisible ? RenderType.entityTranslucent(getTextureLocation(e)) : super.getRenderType(e, bodyVisible, translucent, glowing);
    }

    @Override protected void scale(T e, PoseStack ps, float partial) { ps.scale(scale, scale, scale); }

    @Override protected void setupRotations(T e, PoseStack ps, float bob, float yBodyRot, float partial, float s) {
        float x = Mth.lerp(partial, e.xBodyRotO, e.xBodyRot), z = Mth.lerp(partial, e.zBodyRotO, e.zBodyRot);
        ps.translate(0f, 0.5f, 0f);
        ps.mulPose(Axis.YP.rotationDegrees(180f - yBodyRot));
        ps.mulPose(Axis.XP.rotationDegrees(x));
        ps.mulPose(Axis.YP.rotationDegrees(z));
        ps.translate(0f, -1.2f, 0f);
    }

    /** tentacle angle drives the model like vanilla SquidRenderer */
    @Override protected float getBob(T e, float partial) { return Mth.lerp(partial, e.oldTentacleAngle, e.tentacleAngle); }

    @Override protected int getBlockLightLevel(T e, BlockPos pos) { return glow ? 15 : super.getBlockLightLevel(e, pos); }
}
