package xenoworld.client.mobs;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.EnderMan;
import xenoworld.Xeno;

/** Carried-block layer skipped. */
public class AlienEndermanRenderer extends MobRenderer<EnderMan, AlienEndermanModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/alien/enderman.png");
    private static final RenderType GLOW = RenderType.eyes(Xeno.id("textures/entity/alien/enderman_glow.png"));

    public AlienEndermanRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AlienEndermanModel(ctx.bakeLayer(AlienEndermanModel.LAYER)), 0.5f);
        addLayer(new EyesLayer<EnderMan, AlienEndermanModel>(this) { @Override public RenderType renderType() { return GLOW; } });
    }

    @Override public ResourceLocation getTextureLocation(EnderMan e) { return TEX; }
}
