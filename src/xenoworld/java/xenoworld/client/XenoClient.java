package xenoworld.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.*;
import xenoworld.Xeno;
import xenoworld.XenoMobs;
import xenoworld.client.mobs.*;

public final class XenoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        XenoTint.init();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), Xeno.GLOWROOT, Xeno.LILAC_FERN, Xeno.LANTERN_BLOOM,
                Xeno.GLOW_LILY, Xeno.WHITE_REED, Xeno.CHIME_CLUSTER, Xeno.LUMEN_VINE, Xeno.LUMEN_VINE_PLANT, Xeno.ORB_STALK, Xeno.STAR_BLOOM, Xeno.SPIRAL_FERN, Xeno.DUSKWOOD_SAPLING, Xeno.CRYSTAL_SAPLING, Xeno.PALE_SAPLING);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutoutMipped(), Xeno.CRYSTAL_LEAVES, Xeno.PRISM_LEAVES, Xeno.BULB_LEAVES);
        BlockRenderLayerMap.INSTANCE.putBlock(Xeno.DUSKWOOD_LEAVES, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(Xeno.BLOOM_LEAVES, RenderType.cutoutMipped());
        EntityModelLayerRegistry.registerModelLayer(FleecebeastModel.LAYER, FleecebeastModel::createBodyLayer);
        EntityRendererRegistry.register(Xeno.FLEECEBEAST, FleecebeastRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(AlienZombieModel.LAYER, AlienZombieModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienSkeletonModel.LAYER, AlienSkeletonModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienCreeperModel.LAYER, AlienCreeperModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienSpiderModel.LAYER, AlienSpiderModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienEndermanModel.LAYER, AlienEndermanModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienBatModel.LAYER, AlienBatModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienCowModel.LAYER, AlienCowModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienPigModel.LAYER, AlienPigModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienSheepModel.LAYER, AlienSheepModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienChickenModel.LAYER, AlienChickenModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienWolfModel.LAYER, AlienWolfModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AlienSquidModel.LAYER, AlienSquidModel::createBodyLayer);
        EntityRendererRegistry.register(XenoMobs.ZOMBIE, ctx -> new AlienZombieRenderer<Zombie>(ctx));
        EntityRendererRegistry.register(XenoMobs.HUSK, ctx -> new AlienZombieRenderer<Husk>(ctx, Xeno.id("textures/entity/alien/husk.png"), 1.0625f));
        EntityRendererRegistry.register(XenoMobs.DROWNED, ctx -> new AlienZombieRenderer<Drowned>(ctx, Xeno.id("textures/entity/alien/drowned.png"), 1f));
        EntityRendererRegistry.register(XenoMobs.SKELETON, ctx -> new AlienSkeletonRenderer<Skeleton>(ctx));
        EntityRendererRegistry.register(XenoMobs.STRAY, ctx -> new AlienSkeletonRenderer<Stray>(ctx, Xeno.id("textures/entity/alien/stray.png"), 1f));
        EntityRendererRegistry.register(XenoMobs.WITHER_SKELETON, ctx -> new AlienSkeletonRenderer<WitherSkeleton>(ctx, Xeno.id("textures/entity/alien/wither_skeleton.png"), 1.2f));
        EntityRendererRegistry.register(XenoMobs.CREEPER, AlienCreeperRenderer::new);
        EntityRendererRegistry.register(XenoMobs.SPIDER, ctx -> new AlienSpiderRenderer<Spider>(ctx));
        EntityRendererRegistry.register(XenoMobs.CAVE_SPIDER, ctx -> new AlienSpiderRenderer<CaveSpider>(ctx, Xeno.id("textures/entity/alien/cave_spider.png"), 0.7f));
        EntityRendererRegistry.register(XenoMobs.ENDERMAN, AlienEndermanRenderer::new);
        EntityRendererRegistry.register(XenoMobs.BAT, AlienBatRenderer::new);
        EntityRendererRegistry.register(XenoMobs.COW, ctx -> new AlienCowRenderer<Cow>(ctx));
        EntityRendererRegistry.register(XenoMobs.MOOSHROOM, ctx -> new AlienCowRenderer<MushroomCow>(ctx, Xeno.id("textures/entity/alien/mooshroom.png"), 1f));
        EntityRendererRegistry.register(XenoMobs.PIG, AlienPigRenderer::new);
        EntityRendererRegistry.register(XenoMobs.SHEEP, AlienSheepRenderer::new);
        EntityRendererRegistry.register(XenoMobs.CHICKEN, AlienChickenRenderer::new);
        EntityRendererRegistry.register(XenoMobs.WOLF, AlienWolfRenderer::new);
        EntityRendererRegistry.register(XenoMobs.SQUID, ctx -> new AlienSquidRenderer<Squid>(ctx));
        EntityRendererRegistry.register(XenoMobs.GLOW_SQUID, ctx -> new AlienSquidRenderer<net.minecraft.world.entity.GlowSquid>(ctx, Xeno.id("textures/entity/alien/glow_squid.png"), 1f));
    }
}
