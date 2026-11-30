package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import xenoworld.Xeno;

public class AlienCreeperRenderer extends MobRenderer<Creeper, AlienCreeperModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/alien/creeper.png");
    private static final RenderType GLOW = RenderType.eyes(Xeno.id("textures/entity/alien/creeper_glow.png"));

    public AlienCreeperRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AlienCreeperModel(ctx.bakeLayer(AlienCreeperModel.LAYER)), 0.5f);
        addLayer(new EyesLayer<Creeper, AlienCreeperModel>(this) { @Override public RenderType renderType() { return GLOW; } });
    }

    @Override public ResourceLocation getTextureLocation(Creeper e) { return TEX; }

    @Override protected void scale(Creeper e, PoseStack pose, float partial) {
        float f = e.getSwelling(partial);
        float g = 1f + Mth.sin(f * 100f) * f * 0.01f;
        f = Mth.clamp(f, 0f, 1f); f *= f; f *= f;
        pose.scale((1f + f * 0.4f) * g, (1f + f * 0.1f) / g, (1f + f * 0.4f) * g);
    }

    @Override protected float getWhiteOverlayProgress(Creeper e, float partial) {
        float f = e.getSwelling(partial);
        return (int) (f * 10f) % 2 == 0 ? 0f : Mth.clamp(f, 0.5f, 1f);
    }
}
