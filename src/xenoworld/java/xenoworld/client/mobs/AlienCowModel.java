package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cow;
import xenoworld.Xeno;

/** Stilt grazer: 4 very long double-jointed legs, long neck, bone horn crown, glowing udder sacs, fungal caps on back. */
public class AlienCowModel<T extends Cow> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_cow"), "main");
    private final ModelPart root, torso, neck, head, hornL, hornR, sacL, sacR;
    private final ModelPart[] hips = new ModelPart[4], knees = new ModelPart[4], stalks = new ModelPart[3];

    public AlienCowModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); neck = torso.getChild("neck"); head = neck.getChild("head");
        hornL = head.getChild("horn_l"); hornR = head.getChild("horn_r");
        sacL = torso.getChild("sac_l"); sacR = torso.getChild("sac_r");
        for (int i = 0; i < 4; i++) { hips[i] = root.getChild("hip" + i); knees[i] = hips[i].getChild("knee"); }
        for (int i = 0; i < 3; i++) stalks[i] = torso.getChild("stalk" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -5, -8, 8, 7, 16), PartPose.ZERO);
        t.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5f, -3, -6, 1, 3, 12), PartPose.offset(0, -5, 0));
        PartDefinition n = t.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(48, 0).addBox(-1, -12, -1, 2, 12, 2), PartPose.offsetAndRotation(0, -3, -7, 0.35f, 0, 0));
        PartDefinition h = n.addOrReplaceChild("head", CubeListBuilder.create().texOffs(56, 0).addBox(-2.5f, -2, -5, 5, 4, 6), PartPose.offsetAndRotation(0, -12, 0, -0.35f, 0, 0));
        CubeListBuilder horn = CubeListBuilder.create().texOffs(78, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1);
        h.addOrReplaceChild("horn_l", horn, PartPose.offsetAndRotation(2, -2, 0.5f, 0, 0, 0.5f));
        h.addOrReplaceChild("horn_r", horn, PartPose.offsetAndRotation(-2, -2, 0.5f, 0, 0, -0.5f));
        CubeListBuilder spike = CubeListBuilder.create().texOffs(82, 0).addBox(-0.5f, -3, -0.5f, 1, 3, 1);
        h.addOrReplaceChild("spike_l", spike, PartPose.offsetAndRotation(1, -2, 1.5f, -0.5f, 0, 0.2f));
        h.addOrReplaceChild("spike_r", spike, PartPose.offsetAndRotation(-1, -2, 1.5f, -0.5f, 0, -0.2f));
        CubeListBuilder sac = CubeListBuilder.create().texOffs(86, 0).addBox(-1.5f, 0, -1.5f, 3, 4, 3);
        t.addOrReplaceChild("sac_l", sac, PartPose.offset(2, 2, 4));
        t.addOrReplaceChild("sac_r", sac, PartPose.offset(-2, 2, 3));
        float[][] sp = {{-3, -4}, {3, 1}, {-3, 5.5f}};
        for (int i = 0; i < 3; i++) {
            PartDefinition s = t.addOrReplaceChild("stalk" + i, CubeListBuilder.create().texOffs(32, 24).addBox(-0.5f, -3, -0.5f, 1, 3, 1), PartPose.offset(sp[i][0], -5, sp[i][1]));
            s.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(8, 24).addBox(-3, -2, -3, 6, 2, 6), PartPose.offset(0, -3, 0));
        }
        for (int i = 0; i < 4; i++) {
            float s = (i & 1) == 0 ? 1 : -1;
            PartDefinition hip = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(0, 24).addBox(-0.5f, 0, -0.5f, 1, 11, 1),
                PartPose.offsetAndRotation(3.5f * s, 2.4f, i < 2 ? -6 : 6, -0.2f, 0, -0.12f * s));
            hip.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(4, 24).addBox(-0.5f, 0, -0.5f, 1, 11, 1),
                PartPose.offsetAndRotation(0, 11, 0, 0.4f, 0, 0.12f * s));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(T e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        for (int i = 0; i < 4; i++) {
            float ph = swing * 0.6662f + (((i ^ (i >> 1)) & 1) * Mth.PI);
            hips[i].xRot += Mth.cos(ph) * 0.7f * amt;
            hips[i].zRot += Mth.sin(age * 0.05f + i) * 0.03f;
            knees[i].xRot += Math.max(0, Mth.sin(ph)) * 0.9f * amt;
        }
        torso.y += Mth.cos(age * 0.09f) * 0.5f + Mth.cos(swing * 1.3f) * 0.8f * amt;
        torso.zRot = Mth.sin(age * 0.07f) * 0.03f + Mth.sin(swing * 0.6662f) * 0.05f * amt;
        neck.xRot += pitch * Mth.DEG_TO_RAD * 0.3f;
        neck.yRot = yaw * Mth.DEG_TO_RAD * 0.3f + Mth.sin(age * 0.04f) * 0.1f;
        neck.zRot = Mth.sin(age * 0.05f) * 0.08f;
        head.xRot += pitch * Mth.DEG_TO_RAD * 0.7f;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.7f;
        hornL.zRot += Mth.sin(age * 0.15f) * 0.05f; hornR.zRot -= Mth.sin(age * 0.15f + 1) * 0.05f;
        sacL.xRot = Mth.sin(age * 0.1f) * 0.12f + Mth.sin(swing * 0.6662f) * 0.2f * amt;
        sacR.xRot = Mth.sin(age * 0.1f + 2) * 0.12f - Mth.sin(swing * 0.6662f) * 0.2f * amt;
        for (int i = 0; i < 3; i++) stalks[i].zRot = Mth.sin(age * 0.08f + i) * 0.06f;
    }
}
