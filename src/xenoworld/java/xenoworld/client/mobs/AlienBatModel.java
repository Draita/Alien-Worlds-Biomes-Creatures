package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ambient.Bat;
import xenoworld.Xeno;

/** Membrane-fan wings with fan-tip segments, finger ribs, long 3-segment dangling tail, hangs upside down when resting. */
public class AlienBatModel extends HierarchicalModel<Bat> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_bat"), "main");
    private final ModelPart root, body, head, earL, earR, t1, t2, t3, footL, footR;
    private final ModelPart[] arm = new ModelPart[2], tip = new ModelPart[2], fa = new ModelPart[2], fb = new ModelPart[2];

    public AlienBatModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body"); head = body.getChild("head");
        earL = head.getChild("ear_l"); earR = head.getChild("ear_r");
        t1 = body.getChild("tail1"); t2 = t1.getChild("tail2"); t3 = t2.getChild("tail3");
        footL = body.getChild("foot_l"); footR = body.getChild("foot_r");
        for (int i = 0; i < 2; i++) {
            arm[i] = body.getChild("arm" + i); tip[i] = arm[i].getChild("fan_tip");
            fa[i] = arm[i].getChild("finger_a"); fb[i] = arm[i].getChild("finger_b");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition b = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, 0, -1, 3, 5, 2), PartPose.ZERO);
        PartDefinition h = b.addOrReplaceChild("head", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5f, -3, -1.5f, 3, 3, 3), PartPose.ZERO);
        CubeListBuilder ear = CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, -3, -0.5f, 1, 3, 1);
        h.addOrReplaceChild("ear_l", ear, PartPose.offsetAndRotation(1, -3, 0, 0, 0, 0.3f));
        h.addOrReplaceChild("ear_r", ear, PartPose.offsetAndRotation(-1, -3, 0, 0, 0, -0.3f));
        PartDefinition t1 = b.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(0, 5, 0.5f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(4, 32).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(0, 5, 0));
        PartDefinition t3 = t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offset(0, 5, 0));
        t3.addOrReplaceChild("barb", CubeListBuilder.create().texOffs(16, 32).addBox(-1.5f, 0, -0.5f, 3, 3, 1), PartPose.offset(0, 6, 0));
        CubeListBuilder foot = CubeListBuilder.create().texOffs(28, 32).addBox(-0.5f, 0, -0.5f, 1, 3, 1);
        b.addOrReplaceChild("foot_l", foot, PartPose.offset(1, 5, 0));
        b.addOrReplaceChild("foot_r", foot, PartPose.offset(-1, 5, 0));
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1; float x0 = i == 0 ? 0 : -1;
            PartDefinition a = b.addOrReplaceChild("arm" + i, CubeListBuilder.create().texOffs(30, 0).addBox(i == 0 ? 0 : -9, -0.5f, -0.5f, 9, 1, 1), PartPose.offset(s * 1.5f, 0.5f, 0));
            a.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(0, 10).addBox(i == 0 ? 0 : -9, -0.5f, 0.5f, 9, 1, 8), PartPose.ZERO);
            CubeListBuilder fin = CubeListBuilder.create().texOffs(36, 8).addBox(-0.5f, -0.5f, 0, 1, 1, 9);
            a.addOrReplaceChild("finger_a", fin, PartPose.offset(s * 2, 0, 0.5f));
            a.addOrReplaceChild("finger_b", fin, PartPose.offset(s * 6, 0, 0.5f));
            PartDefinition tp = a.addOrReplaceChild("fan_tip", CubeListBuilder.create().texOffs(30, 4).addBox(i == 0 ? 0 : -8, -0.5f, -0.5f, 8, 1, 1), PartPose.offset(s * 9, 0, 0));
            tp.addOrReplaceChild("tip_membrane", CubeListBuilder.create().texOffs(0, 22).addBox(i == 0 ? 0 : -8, -0.5f, 0.5f, 8, 1, 6), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Bat e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        boolean rest = e.isResting();
        float f = age * 1.3f;
        if (rest) {
            root.xRot = Mth.PI; root.y = 3.2f;
            head.xRot = -0.3f; head.yRot = yaw * Mth.DEG_TO_RAD * 0.5f; head.zRot = Mth.sin(age * 0.05f) * 0.05f;
            t1.xRot = 1.5f; t2.xRot = 1.6f; t3.xRot = 1.6f;
            footL.xRot = footR.xRot = -0.3f;
            for (int i = 0; i < 2; i++) {
                float s = i == 0 ? 1 : -1;
                arm[i].zRot = s * (1.45f + Mth.sin(age * 0.04f + i) * 0.03f); tip[i].zRot = -s * 2.3f;
                fa[i].yRot = fb[i].yRot = 0;
            }
            float tw = Math.max(0, Mth.sin(age * 0.3f) - 0.9f) * 6;
            earL.zRot += tw * 0.3f; earR.zRot -= tw * 0.3f;
        } else {
            body.y += Mth.cos(f) * 1.2f;
            body.xRot = 0.4f + Mth.cos(f) * 0.1f;
            head.xRot = pitch * Mth.DEG_TO_RAD * 0.5f - 0.3f; head.yRot = yaw * Mth.DEG_TO_RAD * 0.5f;
            t1.xRot += Mth.sin(f * 0.5f) * 0.2f; t2.xRot += Mth.sin(f * 0.5f - 0.8f) * 0.25f; t3.xRot += Mth.sin(f * 0.5f - 1.6f) * 0.3f;
            t1.zRot = Mth.sin(age * 0.11f) * 0.15f; t2.zRot = Mth.sin(age * 0.11f - 0.7f) * 0.2f; t3.zRot = Mth.sin(age * 0.11f - 1.4f) * 0.25f;
            footL.xRot = footR.xRot = 0.4f;
            earL.zRot += Mth.sin(age * 0.7f) * 0.1f; earR.zRot -= Mth.sin(age * 0.7f + 1) * 0.1f;
            for (int i = 0; i < 2; i++) {
                float s = i == 0 ? 1 : -1;
                arm[i].zRot = s * Mth.cos(f) * 0.85f;
                tip[i].zRot = s * Mth.cos(f - 1.0f) * 0.7f;
                fa[i].yRot = s * Mth.sin(f) * 0.15f; fb[i].yRot = s * Mth.sin(f - 0.5f) * 0.12f;
            }
        }
    }
}
