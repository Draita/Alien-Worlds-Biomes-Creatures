package xenoworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import xenoworld.Fleecebeast;
import xenoworld.Xeno;

public class FleecebeastRenderer extends MobRenderer<Fleecebeast, FleecebeastModel> {
    private static final ResourceLocation TEX = Xeno.id("textures/entity/fleecebeast.png");

    public FleecebeastRenderer(EntityRendererProvider.Context ctx) { super(ctx, new FleecebeastModel(ctx.bakeLayer(FleecebeastModel.LAYER)), 0.7f); }

    @Override public ResourceLocation getTextureLocation(Fleecebeast e) { return TEX; }

    @Override protected void scale(Fleecebeast e, PoseStack pose, float partial) { if (e.isBaby()) pose.scale(0.5f, 0.5f, 0.5f); }
}
