package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import xenoworld.Xeno;

/** Tall swaying fleece column on four thin legs, frill head on a drooping neck. Fleece hidden when sheared. */
public class AlienSheepModel extends HierarchicalModel<Sheep> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_sheep"), "main");
    private final ModelPart root, torso, fleece, cap, neck, head, fc, fl, fr;
    private final ModelPart[] hips = new ModelPart[4], knees = new ModelPart[4];

    public AlienSheepModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); fleece = torso.getChild("fleece"); cap = fleece.getChild("cap");
        neck = torso.getChild("neck"); head = neck.getChild("head");
        fc = head.getChild("frill_c"); fl = head.getChild("frill_l"); fr = head.getChild("frill_r");
        for (int i = 0; i < 4; i++) { hips[i] = root.getChild("hip" + i); knees[i] = hips[i].getChild("knee"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -1, -6, 5, 4, 12), PartPose.offset(0, 7, 0));
        PartDefinition f = t.addOrReplaceChild("fleece", CubeListBuilder.create().texOffs(34, 0).addBox(-4, -16, -4, 8, 16, 8), PartPose.offset(0, -1, 0));
        f.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(66, 0).addBox(-3, -4, -3, 6, 4, 6), PartPose.offset(0, -16, 0));
        PartDefinition n = t.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(90, 0).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(0, 0, -5, 0.6f, 0, 0));
        PartDefinition h = n.addOrReplaceChild("head", CubeListBuilder.create().texOffs(98, 0).addBox(-2, -2, -4, 4, 4, 5), PartPose.offsetAndRotation(0, -6, 0, -0.6f, 0, 0));
        h.addOrReplaceChild("frill_c", CubeListBuilder.create().texOffs(0, 24).addBox(-4, -5, 0, 8, 6, 1), PartPose.offset(0, 0, 1));
        h.addOrReplaceChild("frill_l", CubeListBuilder.create().texOffs(18, 24).addBox(0, -4, 0, 3, 5, 1), PartPose.offsetAndRotation(3.5f, 0, 0.5f, 0, -0.6f, 0));
        h.addOrReplaceChild("frill_r", CubeListBuilder.create().texOffs(18, 24).addBox(-3, -4, 0, 3, 5, 1), PartPose.offsetAndRotation(-3.5f, 0, 0.5f, 0, 0.6f, 0));
        for (int i = 0; i < 4; i++) {
            float s = (i & 1) == 0 ? 1 : -1;
            PartDefinition hip = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(26, 24).addBox(-0.5f, 0, -0.5f, 1, 8, 1),
                PartPose.offsetAndRotation(2.5f * s, 8.3f, i < 2 ? -4 : 4, -0.2f, 0, -0.08f * s));
            hip.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(30, 24).addBox(-0.5f, 0, -0.5f, 1, 8, 1),
                PartPose.offsetAndRotation(0, 8, 0, 0.4f, 0, 0.08f * s));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Sheep e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        fleece.visible = !e.isSheared();
        for (int i = 0; i < 4; i++) {
            float ph = swing * 0.6662f + (((i ^ (i >> 1)) & 1) * Mth.PI);
            hips[i].xRot += Mth.cos(ph) * 0.6f * amt;
            hips[i].zRot += Mth.sin(age * 0.05f + i) * 0.03f;
            knees[i].xRot += Math.max(0, Mth.sin(ph)) * 0.8f * amt;
        }
        torso.y += Mth.cos(age * 0.09f) * 0.4f + Mth.cos(swing * 1.3f) * 0.6f * amt;
        fleece.zRot = Mth.sin(age * 0.06f) * 0.06f + Mth.sin(swing * 0.6662f) * 0.08f * amt;
        fleece.xRot = Mth.cos(age * 0.05f) * 0.03f;
        cap.zRot = Mth.sin(age * 0.06f + 1) * 0.1f; cap.xRot = Mth.cos(age * 0.07f) * 0.06f;
        float eatPos = e.getHeadEatPositionScale(0), eatAng = e.getHeadEatAngleScale(0);
        neck.y += eatPos * 3;
        neck.xRot += eatPos * 0.5f;
        neck.yRot = yaw * Mth.DEG_TO_RAD * 0.4f + Mth.sin(age * 0.04f) * 0.1f;
        head.xRot += pitch * Mth.DEG_TO_RAD * 0.5f + eatAng * 0.5f;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.5f;
        float w = Mth.sin(age * 0.3f) * 0.12f;
        fl.yRot += w; fr.yRot -= w; fc.xRot = Mth.sin(age * 0.25f) * 0.08f;
    }
}
