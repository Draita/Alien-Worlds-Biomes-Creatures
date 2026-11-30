package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import xenoworld.Xeno;

/** Bulbous pulsing sac on 4 jointed insect legs, small head perched on the front. */
public class AlienCreeperModel extends HierarchicalModel<Creeper> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_creeper"), "main");
    private final ModelPart root, sac, head;
    private final ModelPart[] hips = new ModelPart[4], shins = new ModelPart[4];
    private float swell;

    public AlienCreeperModel(ModelPart root) {
        this.root = root; sac = root.getChild("sac"); head = sac.getChild("head");
        for (int i = 0; i < 4; i++) { hips[i] = root.getChild("hip" + i); shins[i] = hips[i].getChild("shin"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition s = r.addOrReplaceChild("sac", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5, -10, -5, 10, 12, 10)
            .texOffs(40, 24).addBox(-6.5f, -7, -1, 2, 2, 2)
            .texOffs(40, 24).addBox(4.5f, -4, 2, 2, 2, 2)
            .texOffs(40, 24).addBox(-1, -11.5f, 1, 2, 2, 2)
            .texOffs(40, 24).addBox(-3, -5, 4.5f, 2, 2, 2), PartPose.offset(0, 13, 0));
        s.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 24).addBox(-3, -6, -3, 6, 6, 6), PartPose.offsetAndRotation(0, -9, -3, 0.2f, 0, 0));
        for (int i = 0; i < 4; i++) {
            float sx = (i & 1) == 0 ? 1 : -1, sz = i < 2 ? -1 : 1;
            PartDefinition hip = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(26, 24).addBox(-0.5f, 0, -0.5f, 1, 5, 1),
                PartPose.offsetAndRotation(3.5f * sx, 14, 3.5f * sz, 0, 0, -1.1f * sx));
            hip.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(32, 24).addBox(-0.5f, 0, -0.5f, 1, 8, 1), PartPose.offsetAndRotation(0, 5, 0, 0, 0, 1.4f * sx));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void prepareMobModel(Creeper e, float swing, float amt, float partial) { swell = e.getSwelling(partial); }

    @Override public void setupAnim(Creeper e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        float pulse = Mth.sin(age * (0.12f + swell * 0.5f)) * (0.04f + swell * 0.05f);
        sac.xScale = sac.zScale = 1f + pulse; sac.yScale = 1f - pulse * 0.8f;
        sac.y += Mth.cos(swing * 1.2f) * 0.8f * amt;
        sac.zRot = Mth.sin(swing * 0.6f) * 0.06f * amt + Mth.sin(age * 2.3f) * swell * 0.04f;
        sac.xRot = Mth.sin(age * 0.07f) * 0.02f;
        head.xRot += pitch * Mth.DEG_TO_RAD * 0.7f + Mth.sin(age * 0.1f) * 0.05f;
        head.yRot = yaw * Mth.DEG_TO_RAD;
        for (int i = 0; i < 4; i++) {
            float sx = (i & 1) == 0 ? 1 : -1;
            // diagonal pairs in antiphase: 0&3 vs 1&2
            float ph = swing * 0.9f + (i == 0 || i == 3 ? 0 : Mth.PI);
            float lift = Math.max(0, Mth.sin(ph)) * amt;
            hips[i].zRot += sx * lift * 0.35f;
            hips[i].xRot += Mth.cos(ph) * 0.5f * amt + Mth.sin(age * 1.9f + i * 1.5f) * 0.03f * (1 - amt);
            hips[i].yRot += (i < 2 ? -1 : 1) * Mth.cos(ph) * 0.3f * amt;
            shins[i].zRot += sx * lift * 0.5f;
            if (swell > 0) hips[i].xRot += Mth.sin(age * 3 + i * 2) * 0.06f * swell;
        }
    }
}
