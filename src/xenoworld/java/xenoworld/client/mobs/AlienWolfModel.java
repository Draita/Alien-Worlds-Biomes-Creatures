package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Wolf;
import xenoworld.Xeno;

/** Gaunt six-legged stalker: spine fans (raised when angry), split head, whip tail. Sitting pose folds mid/rear legs. */
public class AlienWolfModel extends HierarchicalModel<Wolf> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_wolf"), "main");
    private static final float[] LZ = {-5, 0, 5};
    private final ModelPart root, torso, neck, headL, headR, jawL, jawR, tail, tail2;
    private final ModelPart[] hip = new ModelPart[6], shin = new ModelPart[6], fan = new ModelPart[5];

    public AlienWolfModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso");
        for (int i = 0; i < 5; i++) fan[i] = torso.getChild("fan" + i);
        neck = torso.getChild("neck");
        headL = neck.getChild("head_l"); headR = neck.getChild("head_r");
        jawL = headL.getChild("jaw"); jawR = headR.getChild("jaw");
        tail = torso.getChild("tail"); tail2 = tail.getChild("tail2");
        for (int i = 0; i < 6; i++) { hip[i] = root.getChild("hip" + i); shin[i] = hip[i].getChild("shin"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -3, -6, 6, 6, 12), PartPose.offset(0, 13, 0));
        for (int i = 0; i < 5; i++)
            t.addOrReplaceChild("fan" + i, CubeListBuilder.create().texOffs(44, 6).addBox(-0.5f, -5, -1.5f, 1, 5, 3), PartPose.offsetAndRotation(0, -3, -4 + i * 2.5f, -1.2f, 0, 0));
        PartDefinition n = t.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 40).addBox(-1.5f, -1.5f, -4, 3, 3, 4), PartPose.offset(0, -1.5f, -6));
        CubeListBuilder head = CubeListBuilder.create().texOffs(0, 20).addBox(-1.5f, -2, -5, 3, 4, 5);
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1;
            PartDefinition h = n.addOrReplaceChild(i == 0 ? "head_l" : "head_r", head, PartPose.offsetAndRotation(1.7f * s, 0, -4, 0, -0.15f * s, 0));
            h.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(18, 20).addBox(-0.5f, 0, -5, 1, 1, 4), PartPose.offset(0, 1.5f, 0));
            h.addOrReplaceChild("ear", CubeListBuilder.create().texOffs(30, 20).addBox(-0.5f, -3, -1, 1, 3, 2), PartPose.offsetAndRotation(0, -2, -1, 0, 0, 0.3f * s));
        }
        PartDefinition tl = t.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(28, 30).addBox(-0.5f, -0.5f, 0, 1, 1, 6), PartPose.offsetAndRotation(0, -2, 6, 0.5f, 0, 0));
        tl.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(28, 30).addBox(-0.5f, -0.5f, 0, 1, 1, 6), PartPose.offset(0, 0, 6));
        for (int i = 0; i < 6; i++) {
            float s = (i & 1) == 0 ? 1 : -1;
            PartDefinition h = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(0, 30).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(3 * s, 14, LZ[i / 2]));
            PartDefinition sh = h.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(10, 30).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(0, 5, 0));
            sh.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(16, 30).addBox(-1, -1, -3, 2, 1, 3), PartPose.offset(0, 5, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Wolf e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        float t = e.tickCount;
        boolean sit = e.isInSittingPose(), angry = e.isAngry();
        for (int i = 0; i < 6; i++) {
            float ph = swing * 0.6662f + i * 2.1f;
            if (sit && i >= 2) { hip[i].xRot = -1.2f; shin[i].xRot = 2.3f; continue; }
            hip[i].xRot += (sit ? 0 : Mth.cos(ph) * 0.7f * amt);
            shin[i].xRot += Math.max(0, Mth.sin(ph)) * 0.9f * amt;
            hip[i].zRot += Mth.sin(t * 0.03f + i) * 0.02f;
        }
        torso.y += -Math.abs(Mth.cos(swing * 0.6662f)) * 0.8f * amt;
        torso.zRot += Mth.sin(swing * 0.6662f) * 0.06f * amt;
        if (sit) { torso.y += 3; torso.xRot = -0.5f; } else torso.xRot += angry ? 0.12f : 0;
        for (int i = 0; i < 5; i++) {
            if (angry) fan[i].xRot = -0.1f + Mth.sin(t * 0.8f + i * 1.3f) * 0.12f;
            else fan[i].xRot += Mth.sin(t * 0.1f + i * 0.7f) * 0.05f;
        }
        neck.xRot += pitch * Mth.DEG_TO_RAD * 0.7f + (sit ? 0.5f : 0.15f) + Mth.sin(t * 0.05f) * 0.04f;
        neck.yRot += yaw * Mth.DEG_TO_RAD * 0.7f;
        float spread = angry ? 0.45f : 0.1f, jaw = angry ? 0.5f + Mth.sin(t * 1.5f) * 0.1f : 0.05f + Mth.sin(t * 0.07f) * 0.03f;
        headL.yRot += -spread + Mth.sin(t * 0.09f) * 0.05f; headR.yRot += spread - Mth.sin(t * 0.09f + 1) * 0.05f;
        jawL.xRot += jaw; jawR.xRot += jaw;
        float wag = angry ? 0.1f : 0.35f;
        tail.xRot += sit ? -0.4f : Mth.sin(swing * 0.6662f) * 0.15f * amt;
        tail.yRot += Mth.sin(t * 0.12f) * wag;
        tail2.yRot += Mth.sin(t * 0.12f - 1.2f) * wag * 1.6f;
    }
}
