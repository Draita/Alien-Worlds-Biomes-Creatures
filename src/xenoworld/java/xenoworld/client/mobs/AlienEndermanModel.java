package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.EnderMan;
import xenoworld.Xeno;

/** Needle-tall faceless stalker: spindly 2-segment limbs, ribbed torso, membrane fans on the back, hinged jaw. */
public class AlienEndermanModel extends HierarchicalModel<EnderMan> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_enderman"), "main");
    private final ModelPart root, torso, neck, head, jaw, crest;
    private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], fan = new ModelPart[2];

    public AlienEndermanModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); neck = torso.getChild("neck"); head = neck.getChild("head");
        jaw = head.getChild("jaw"); crest = head.getChild("crest");
        for (int i = 0; i < 2; i++) {
            leg[i] = root.getChild("leg" + i); shin[i] = leg[i].getChild("shin");
            arm[i] = torso.getChild("arm" + i); fore[i] = arm[i].getChild("fore");
            fan[i] = torso.getChild("fan" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(16, 0).addBox(-3, -12, -1.5f, 6, 12, 3), PartPose.offset(0, 2, 0));
        t.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(40, 0).addBox(-3.5f, -10, -2, 7, 1, 4), PartPose.ZERO);
        t.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(40, 0).addBox(-3.5f, -7, -2, 7, 1, 4), PartPose.ZERO);
        t.addOrReplaceChild("rib2", CubeListBuilder.create().texOffs(40, 0).addBox(-3.5f, -4, -2, 7, 1, 4), PartPose.ZERO);
        PartDefinition n = t.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, 0).addBox(-1, -4, -1, 2, 4, 2), PartPose.offset(0, -12, 0));
        PartDefinition h = n.addOrReplaceChild("head", CubeListBuilder.create().texOffs(72, 0).addBox(-3, -6, -3, 6, 5, 6), PartPose.offset(0, -4, 0));
        h.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(96, 0).addBox(-2.5f, 0, -5.5f, 5, 2, 5), PartPose.offset(0, -1, 2.5f));
        h.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(96, 8).addBox(-0.5f, -4, -1, 1, 4, 5), PartPose.offsetAndRotation(0, -6, 0, 0.3f, 0, 0));
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1;
            PartDefinition lg = r.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-1, 0, -1, 2, 11, 2), PartPose.offset(s * 1.5f, 2, 0));
            lg.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(8, 0).addBox(-1, 0, -1, 2, 11, 2), PartPose.offset(0, 11, 0));
            PartDefinition a = t.addOrReplaceChild("arm" + i, CubeListBuilder.create().texOffs(0, 20).addBox(-0.5f, 0, -0.5f, 1, 13, 1), PartPose.offset(s * 4, -11, 0));
            PartDefinition f = a.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(4, 20).addBox(-0.5f, 0, -0.5f, 1, 15, 1), PartPose.offset(0, 13, 0));
            f.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(8, 20).addBox(-1, 0, -0.5f, 2, 4, 1), PartPose.offset(0, 15, 0));
            PartDefinition fn = t.addOrReplaceChild("fan" + i, CubeListBuilder.create().texOffs(32, 20)
                .addBox(i == 0 ? 0 : -10, -16, -0.5f, 10, 16, 1), PartPose.offset(s * 2, -10, 2));
            float[] th = {2.9f, 2.4f, 1.9f};
            int[] u = {16, 20, 24}, len = {18, 20, 14};
            for (int k = 0; k < 3; k++)
                fn.addOrReplaceChild("spar" + k, CubeListBuilder.create().texOffs(u[k], 20).addBox(-0.5f, 0, -0.5f, 1, len[k], 1),
                    PartPose.offsetAndRotation(0, 0, 0.5f, -0.35f, 0, -s * th[k]));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(EnderMan e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        boolean c = e.isCreepy();
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1, ph = swing * 0.6662f + i * Mth.PI;
            leg[i].xRot += Mth.cos(ph) * 1.1f * amt;
            shin[i].xRot += Math.max(0, Mth.sin(ph)) * 1.2f * amt + 0.08f;
            arm[i].xRot += -Mth.cos(ph) * 0.7f * amt + (c ? -1.3f : 0);
            arm[i].zRot += -s * (0.08f + Mth.sin(age * 0.05f + i * 2) * 0.05f + (c ? 0.25f : 0));
            fore[i].xRot += -0.25f - (c ? 0.6f : 0) + Mth.sin(age * 0.07f + i) * 0.05f;
            fan[i].zRot += s * (Mth.sin(age * 0.08f + i) * 0.06f + amt * Mth.sin(swing * 0.6662f + i) * 0.1f + (c ? 0.5f : 0));
            fan[i].xRot += Mth.sin(age * 0.06f + i * 1.7f) * 0.05f;
        }
        torso.y += Mth.cos(swing * 1.3f) * 0.8f * amt + Mth.cos(age * 0.07f) * 0.3f;
        torso.xRot += 0.1f * amt + 0.03f * Mth.cos(age * 0.05f);
        torso.zRot += Mth.sin(age * 0.06f) * 0.03f + Mth.sin(swing * 0.6662f) * 0.04f * amt;
        neck.xRot += 0.15f; neck.yRot = yaw * Mth.DEG_TO_RAD * 0.4f;
        head.xRot += pitch * Mth.DEG_TO_RAD * 0.8f - 0.15f; head.yRot = yaw * Mth.DEG_TO_RAD * 0.6f + (c ? Mth.sin(age * 4.1f) * 0.08f : 0);
        head.zRot = Mth.sin(age * 0.045f) * 0.06f;
        jaw.xRot += c ? 0.9f + Mth.sin(age * 1.7f) * 0.12f : 0.05f + Mth.sin(age * 0.1f) * 0.03f;
        crest.xRot += Mth.sin(age * 0.2f) * 0.1f;
    }
}
