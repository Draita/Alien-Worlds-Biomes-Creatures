package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Zombie;
import xenoworld.Xeno;

/** Hunched shambler: 3-segment dangling arms reaching forward, split jaw, exposed ribs, dorsal spine. */
public class AlienZombieModel<T extends Zombie> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_zombie"), "main");
    private final ModelPart root, torso, head, jawL, jawR;
    private final ModelPart[] arms = new ModelPart[2], fores = new ModelPart[2], hands = new ModelPart[2];
    private final ModelPart[] hips = new ModelPart[2], shins = new ModelPart[2], feet = new ModelPart[2];

    public AlienZombieModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); head = torso.getChild("head");
        jawL = head.getChild("jaw_l"); jawR = head.getChild("jaw_r");
        String[] n = {"r", "l"};
        for (int i = 0; i < 2; i++) {
            arms[i] = torso.getChild("arm_" + n[i]); fores[i] = arms[i].getChild("fore"); hands[i] = fores[i].getChild("hand");
            hips[i] = root.getChild("hip_" + n[i]); shins[i] = hips[i].getChild("shin"); feet[i] = shins[i].getChild("foot");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3, -11, -2, 6, 11, 4)
            .texOffs(0, 16).addBox(-3.5f, -9, -3, 7, 5, 1)
            .texOffs(36, 24).addBox(-0.5f, -11, 2, 1, 9, 1), PartPose.offsetAndRotation(0, 12, 0, 0.45f, 0, 0));
        PartDefinition h = t.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-3, -6, -3, 6, 6, 6), PartPose.offset(0, -11, -1));
        CubeListBuilder jaw = CubeListBuilder.create().texOffs(48, 0).addBox(-0.5f, 0, -1, 1, 4, 1);
        h.addOrReplaceChild("jaw_l", jaw, PartPose.offset(1.5f, -1, -3));
        h.addOrReplaceChild("jaw_r", jaw, PartPose.offset(-1.5f, -1, -3));
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1; String n = i == 0 ? "r" : "l";
            PartDefinition a = t.addOrReplaceChild("arm_" + n, CubeListBuilder.create().texOffs(0, 24).addBox(-1, 0, -1, 2, 6, 2), PartPose.offsetAndRotation(4.5f * s, -10, 0, -1.2f, 0, 0));
            PartDefinition f = a.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(10, 24).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, 6, 0, 0.5f, 0, 0));
            f.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(16, 24).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, 6, 0, 0.6f, 0, 0));
            PartDefinition hip = r.addOrReplaceChild("hip_" + n, CubeListBuilder.create().texOffs(0, 34).addBox(-1, 0, -1, 2, 6, 2), PartPose.offset(-2 * s, 12, 0));
            PartDefinition sh = hip.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(10, 34).addBox(-1, 0, -1, 2, 6, 2), PartPose.offsetAndRotation(0, 6, 0, 0.3f, 0, 0));
            sh.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(20, 34).addBox(-1.5f, -1, -3, 3, 1, 4), PartPose.offset(0, 6, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(T e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        float aggr = e.isAggressive() ? 0.35f : 0;
        float atk = attackTime > 0 ? Mth.sin(attackTime * Mth.PI) : 0;
        torso.y += Mth.cos(age * 0.08f) * 0.4f + Mth.cos(swing * 1.3f) * 0.6f * amt;
        torso.zRot = Mth.sin(age * 0.06f) * 0.05f + Mth.sin(swing * 0.6662f) * 0.12f * amt;
        torso.xRot += Mth.cos(age * 0.05f) * 0.03f + aggr * 0.3f - atk * 0.4f;
        head.xRot = pitch * Mth.DEG_TO_RAD - torso.xRot + 0.25f + Mth.sin(age * 0.11f) * 0.04f;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.8f;
        head.zRot = Mth.sin(age * 0.09f) * 0.08f + (Mth.sin(age * 1.7f) > 0.97f ? 0.25f : 0);
        float open = 0.25f + Mth.sin(age * 0.13f) * 0.12f + (e.isAggressive() ? 0.35f : 0);
        jawL.zRot = -open; jawR.zRot = open;
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1, ph = swing * 0.6662f + i * Mth.PI;
            float w = age * 0.07f + i * 1.7f;
            // shamble: drag-swing legs, shin lags
            hips[i].xRot = Mth.cos(ph) * 0.9f * amt - 0.1f;
            shins[i].xRot += Math.max(0, -Mth.cos(ph + 0.8f)) * 0.9f * amt;
            feet[i].xRot = -shins[i].xRot * 0.5f;
            // arms: reach forward, dangling segments follow with phase lag, twitching
            arms[i].xRot += -aggr * 0.5f - atk * 1.0f + Mth.sin(w) * 0.08f + Mth.cos(ph) * 0.15f * amt;
            arms[i].zRot = -s * 0.1f + Mth.sin(w * 0.7f) * 0.06f;
            fores[i].xRot += Mth.sin(w - 0.8f) * 0.18f + Mth.sin(ph - 0.7f) * 0.25f * amt + Mth.sin(age * 0.9f + i * 3) * 0.04f;
            hands[i].xRot += Mth.sin(w - 1.6f) * 0.25f + Mth.sin(ph - 1.4f) * 0.3f * amt;
            hands[i].zRot = Mth.sin(age * 0.5f + i * 2) * 0.1f;
        }
    }
}
