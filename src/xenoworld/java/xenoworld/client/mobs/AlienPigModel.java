package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Pig;
import xenoworld.Xeno;

/** Low six-legged grub-hog: ribbed back, pulsing bulb, tusk mandibles. */
public class AlienPigModel extends HierarchicalModel<Pig> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_pig"), "main");
    private static final float[] LZ = {-6, 0, 6};
    private final ModelPart root, torso, head, tuskL, tuskR, bulb;
    private final ModelPart[] hips = new ModelPart[6], knees = new ModelPart[6], ribs = new ModelPart[3];

    public AlienPigModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); head = torso.getChild("head"); bulb = torso.getChild("bulb");
        tuskL = head.getChild("tusk_l"); tuskR = head.getChild("tusk_r");
        for (int i = 0; i < 6; i++) { hips[i] = root.getChild("hip" + i); knees[i] = hips[i].getChild("knee"); }
        for (int i = 0; i < 3; i++) ribs[i] = torso.getChild("rib" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -3, -9, 8, 6, 18), PartPose.offset(0, 14, 0));
        for (int i = 0; i < 3; i++)
            t.addOrReplaceChild("rib" + i, CubeListBuilder.create().texOffs(0, 26).addBox(-4.5f, -1, -0.5f, 9, 1, 1), PartPose.offset(0, -3, -6 + 3 * i));
        t.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(96, 0).addBox(-3, -6, -3, 6, 6, 6), PartPose.offset(0, -3, 5));
        PartDefinition h = t.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 0).addBox(-3, -3, -6, 6, 6, 6), PartPose.offset(0, 0, -8));
        h.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(76, 0).addBox(-1.5f, -1, -3, 3, 2, 3), PartPose.offset(0, 1, -6));
        CubeListBuilder tusk = CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -0.5f, -3, 1, 1, 3);
        h.addOrReplaceChild("tusk_l", tusk, PartPose.offsetAndRotation(2.5f, 2.5f, -5, 0, -0.3f, 0));
        h.addOrReplaceChild("tusk_r", tusk, PartPose.offsetAndRotation(-2.5f, 2.5f, -5, 0, 0.3f, 0));
        for (int i = 0; i < 6; i++) {
            float s = (i & 1) == 0 ? 1 : -1;
            PartDefinition hip = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(22, 26).addBox(-1, 0, -1, 2, 4, 2),
                PartPose.offsetAndRotation(4 * s, 15.7f, LZ[i / 2], 0, 0, -0.7f * s));
            hip.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(32, 26).addBox(-0.5f, 0, -0.5f, 1, 5, 1),
                PartPose.offsetAndRotation(0, 4, 0, 0, 0, 0.7f * s));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Pig e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        for (int i = 0; i < 6; i++) {
            float s = (i & 1) == 0 ? 1 : -1, ph = swing * 0.6662f + i * Mth.PI / 3;
            hips[i].xRot += Mth.cos(ph) * 0.6f * amt;
            hips[i].zRot += -s * Mth.sin(ph) * 0.2f * amt + Mth.sin(age * 0.06f + i) * 0.03f;
            knees[i].zRot += s * Math.max(0, Mth.sin(ph)) * 0.5f * amt;
        }
        torso.y += Mth.cos(age * 0.1f) * 0.3f + Mth.cos(swing * 1.3f) * 0.5f * amt;
        torso.zRot = Mth.sin(swing * 0.6662f) * 0.05f * amt;
        head.xRot = pitch * Mth.DEG_TO_RAD; head.yRot = yaw * Mth.DEG_TO_RAD;
        float tw = Mth.sin(age * 0.3f) * 0.08f + Mth.sin(age * 1.7f) * 0.04f;
        tuskL.yRot += tw; tuskR.yRot -= tw;
        bulb.xScale = bulb.yScale = bulb.zScale = 1 + Mth.sin(age * 0.12f) * 0.08f;
        for (int i = 0; i < 3; i++) ribs[i].zRot = Mth.sin(age * 0.2f + i) * 0.04f;
    }
}
