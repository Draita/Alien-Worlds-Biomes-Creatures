package xenoworld.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import xenoworld.Fleecebeast;
import xenoworld.Xeno;

/** Hexapod grazer: 6 stilt legs in a wave gait, floating wool hump over a ribbed bone body, drooping neck. */
public class FleecebeastModel extends HierarchicalModel<Fleecebeast> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("fleecebeast"), "main");
    private static final float[] LZ = {-5, 0, 5};
    private final ModelPart root, torso, wool, woolTop, ruff, neck, head, fL, fR, mL, mR;
    private final ModelPart[] hips = new ModelPart[6], knees = new ModelPart[6];

    public FleecebeastModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso");
        wool = torso.getChild("wool"); woolTop = torso.getChild("wool_top"); ruff = torso.getChild("ruff");
        neck = torso.getChild("neck"); head = neck.getChild("head");
        fL = head.getChild("feeler_l"); fR = head.getChild("feeler_r");
        mL = head.getChild("mandible_l"); mR = head.getChild("mandible_r");
        for (int i = 0; i < 6; i++) { hips[i] = root.getChild("hip" + i); knees[i] = hips[i].getChild("knee"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.ZERO);
        t.addOrReplaceChild("wool", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -8, -8, 10, 9, 16), PartPose.offset(0, 2, 0));
        t.addOrReplaceChild("wool_top", CubeListBuilder.create().texOffs(0, 26).addBox(-4, -3, -6, 8, 3, 12), PartPose.offset(0, -6, 0));
        t.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(54, 0).addBox(-2.5f, -2.5f, -3, 5, 5, 3), PartPose.offset(0, 2, -7));
        t.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(54, 10).addBox(-3, -2, -7, 6, 4, 14), PartPose.offset(0, 4, 0));
        PartDefinition n = t.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(96, 0).addBox(-1, 0, -1, 2, 10, 2), PartPose.offsetAndRotation(0, 2, -7, -0.9f, 0, 0));
        PartDefinition h = n.addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 14).addBox(-1.5f, 0, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(0, 10, 0, 0.9f, 0, 0));
        CubeListBuilder feeler = CubeListBuilder.create().texOffs(96, 26).addBox(-0.5f, -0.5f, -8, 1, 1, 8);
        h.addOrReplaceChild("feeler_l", feeler, PartPose.offsetAndRotation(1, 0.5f, 0, -0.5f, -0.5f, 0));
        h.addOrReplaceChild("feeler_r", feeler, PartPose.offsetAndRotation(-1, 0.5f, 0, -0.5f, 0.5f, 0));
        CubeListBuilder mand = CubeListBuilder.create().texOffs(96, 36).addBox(-0.5f, 0, -1.5f, 1, 1, 3);
        h.addOrReplaceChild("mandible_l", mand, PartPose.offset(1, 6.5f, -1));
        h.addOrReplaceChild("mandible_r", mand, PartPose.offset(-1, 6.5f, -1));
        for (int i = 0; i < 6; i++) {
            float s = (i & 1) == 0 ? 1 : -1;
            PartDefinition hip = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(0, 44).addBox(-0.5f, 0, -0.5f, 1, 10, 1),
                PartPose.offsetAndRotation(3 * s, 5.4f, LZ[i / 2], 0, 0, -1.0f * s));
            hip.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(8, 44).addBox(-0.5f, 0, -0.5f, 1, 14, 1),
                PartPose.offsetAndRotation(0, 10, 0, 0, 0, 1.35f * s));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Fleecebeast e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        wool.visible = woolTop.visible = ruff.visible = !e.isSheared();
        for (int i = 0; i < 6; i++) {
            float s = (i & 1) == 0 ? 1 : -1, ph = swing * 0.6662f + i * Mth.PI / 3;
            hips[i].xRot += Mth.cos(ph) * 0.6f * amt;
            hips[i].zRot += -s * Mth.sin(ph) * 0.25f * amt + Mth.sin(age * 0.05f + i) * 0.03f;
            knees[i].zRot += s * Math.max(0, Mth.sin(ph)) * 0.6f * amt;
        }
        torso.y += Mth.cos(age * 0.09f) * 0.6f + Mth.cos(swing * 1.3f) * 0.8f * amt;
        torso.zRot = Mth.sin(age * 0.07f) * 0.04f + Mth.sin(swing * 0.6662f) * 0.05f * amt;
        torso.xRot = Mth.cos(age * 0.06f + 1) * 0.02f;
        float eatPos = e.getHeadEatPositionScale(0), eatAng = e.getHeadEatAngleScale(0);
        neck.y += eatPos * 4;
        neck.xRot += eatPos * -0.4f + pitch * Mth.DEG_TO_RAD * 0.2f;
        neck.yRot = yaw * Mth.DEG_TO_RAD * 0.5f + Mth.sin(age * 0.04f) * 0.1f;
        head.xRot += eatAng * 0.5f;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.5f;
        fL.yRot += Mth.sin(age * 0.2f) * 0.25f; fL.xRot += Mth.cos(age * 0.17f) * 0.15f;
        fR.yRot += Mth.sin(age * 0.2f + 2) * 0.25f; fR.xRot += Mth.cos(age * 0.17f + 2) * 0.15f;
        float tw = eatPos > 0 ? Mth.sin(age * 1.4f) * 0.5f : Mth.sin(age * 0.3f) * 0.08f;
        mL.yRot = -tw; mR.yRot = tw;
    }
}
