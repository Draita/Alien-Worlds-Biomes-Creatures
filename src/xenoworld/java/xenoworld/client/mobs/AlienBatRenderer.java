package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ambient.Bat;
import xenoworld.Xeno;

public class AlienBatRenderer extends MobRenderer<Bat, AlienBatModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/alien/bat.png");

    public AlienBatRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AlienBatModel(ctx.bakeLayer(AlienBatModel.LAYER)), 0.25f);
    }

    @Override public ResourceLocation getTextureLocation(Bat e) { return TEX; }

    @Override protected void scale(Bat e, PoseStack pose, float partial) { pose.scale(0.5f, 0.5f, 0.5f); }
}
