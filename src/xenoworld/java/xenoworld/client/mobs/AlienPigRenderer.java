package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;
import xenoworld.Xeno;

/** Register for EntityType.PIG. Saddle layer skipped. */
public class AlienPigRenderer extends MobRenderer<Pig, AlienPigModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/alien/pig.png");
    private static final ResourceLocation GLOW = Xeno.id("textures/entity/alien/pig_glow.png");

    public AlienPigRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AlienPigModel(ctx.bakeLayer(AlienPigModel.LAYER)), 0.7f);
        addLayer(new EyesLayer<Pig, AlienPigModel>(this) { @Override public RenderType renderType() { return RenderType.eyes(GLOW); } });
    }

    @Override public ResourceLocation getTextureLocation(Pig e) { return TEX; }

    @Override protected void scale(Pig e, PoseStack ps, float pt) { if (e.isBaby()) ps.scale(0.5f, 0.5f, 0.5f); }
}
