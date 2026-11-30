package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import xenoworld.Xeno;

/** Register for EntityType.SHEEP. Dye tint skipped. */
public class AlienSheepRenderer extends MobRenderer<Sheep, AlienSheepModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/alien/sheep.png");
    private static final ResourceLocation GLOW = Xeno.id("textures/entity/alien/sheep_glow.png");

    public AlienSheepRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AlienSheepModel(ctx.bakeLayer(AlienSheepModel.LAYER)), 0.6f);
        addLayer(new EyesLayer<Sheep, AlienSheepModel>(this) { @Override public RenderType renderType() { return RenderType.eyes(GLOW); } });
    }

    @Override public ResourceLocation getTextureLocation(Sheep e) { return TEX; }

    @Override protected void scale(Sheep e, PoseStack ps, float pt) { if (e.isBaby()) ps.scale(0.5f, 0.5f, 0.5f); }
}
