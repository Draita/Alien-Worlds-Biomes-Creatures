package xenoworld.client.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.Items;
import xenoworld.Xeno;

/** Spindly stilt-walker: 4 thin arms, long jointed legs, hollow skull showing a glowing core. */
public class AlienSkeletonModel<T extends AbstractSkeleton> extends HierarchicalModel<T> implements ArmedModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_skeleton"), "main");
    private final ModelPart root, torso, head, core, armR, armL, arm2R, arm2L;
    private final ModelPart[] hips = new ModelPart[2], shins = new ModelPart[2];

    public AlienSkeletonModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso"); head = torso.getChild("head"); core = head.getChild("core");
        armR = torso.getChild("arm_r"); armL = torso.getChild("arm_l");
        arm2R = torso.getChild("arm2_r"); arm2L = torso.getChild("arm2_l");
        hips[0] = root.getChild("hip_r"); hips[1] = root.getChild("hip_l");
        for (int i = 0; i < 2; i++) shins[i] = hips[i].getChild("shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition t = r.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0, 12).addBox(-2, -9, -1.5f, 4, 9, 3)
            .texOffs(16, 12).addBox(-2.5f, -8, -2.5f, 5, 1, 1)
            .texOffs(16, 12).addBox(-2.5f, -6, -2.5f, 5, 1, 1)
            .texOffs(16, 12).addBox(-2.5f, -4, -2.5f, 5, 1, 1)
            .texOffs(30, 12).addBox(-0.5f, -9, 1.5f, 1, 9, 1)
            .texOffs(36, 12).addBox(-2.5f, -1, -1.5f, 5, 2, 3), PartPose.offsetAndRotation(0, 18, 0, 0.08f, 0, 0));
        PartDefinition h = t.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -6, -3, 6, 6, 6), PartPose.offset(0, -9, 0));
        h.addOrReplaceChild("core", CubeListBuilder.create().texOffs(24, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3), PartPose.offset(0, -3, 0));
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1; String n = i == 0 ? "r" : "l";
            t.addOrReplaceChild("arm_" + n, CubeListBuilder.create().texOffs(0, 26).addBox(-0.5f, 0, -0.5f, 1, 12, 1), PartPose.offsetAndRotation(3 * s, -8, 0, 0, 0, 0.1f * s));
            t.addOrReplaceChild("arm2_" + n, CubeListBuilder.create().texOffs(6, 26).addBox(-0.5f, 0, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(2.5f * s, -4.5f, 0.5f, 0, 0, 0.3f * s));
            PartDefinition hip = r.addOrReplaceChild("hip_" + n, CubeListBuilder.create().texOffs(12, 26).addBox(-0.5f, 0, -0.5f, 1, 9, 1), PartPose.offset(-2 * s, 18, 0));
            PartDefinition sh = hip.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(18, 26).addBox(-0.5f, 0, -0.5f, 1, 9, 1), PartPose.offset(0, 9, 0));
            sh.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(24, 26).addBox(-1.5f, -1, -2.5f, 3, 1, 3), PartPose.offset(0, 9, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void translateToHand(HumanoidArm arm, PoseStack pose) {
        (arm == HumanoidArm.RIGHT ? armR : armL).translateAndRotate(pose);
    }

    @Override public void setupAnim(T e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        torso.y += Mth.cos(swing * 1.3f) * 0.9f * amt + Mth.cos(age * 0.07f) * 0.3f;
        torso.zRot = Mth.sin(age * 0.05f) * 0.04f + Mth.sin(swing * 0.6662f) * 0.08f * amt;
        head.xRot = pitch * Mth.DEG_TO_RAD; head.yRot = yaw * Mth.DEG_TO_RAD;
        head.zRot = Mth.sin(age * 0.8f) * 0.02f + (Mth.sin(age * 1.3f) > 0.985f ? 0.3f : 0);
        core.yScale = core.xScale = core.zScale = 1f + Mth.sin(age * 0.15f) * 0.12f;
        for (int i = 0; i < 2; i++) {
            float ph = swing * 0.6662f + i * Mth.PI, s = i == 0 ? 1 : -1;
            hips[i].xRot += Mth.cos(ph) * 0.6f * amt;
            shins[i].xRot += Math.max(0, -Mth.cos(ph + 1.0f)) * 1.1f * amt + 0.1f * amt;
            ModelPart a2 = i == 0 ? arm2R : arm2L;
            a2.xRot += Mth.cos(ph) * 0.5f * amt + Mth.sin(age * 0.09f + i * 2) * 0.06f;
            a2.zRot += s * Mth.sin(age * 0.11f + i) * 0.08f;
        }
        boolean bow = e.isAggressive() && e.getMainHandItem().is(Items.BOW);
        if (bow) {
            armR.xRot = -Mth.HALF_PI + head.xRot; armR.yRot = -0.1f + head.yRot; armR.zRot = 0;
            armL.xRot = -Mth.HALF_PI + head.xRot; armL.yRot = 0.1f + head.yRot + 0.4f; armL.zRot = 0;
        } else {
            armR.xRot += Mth.cos(swing * 0.6662f + Mth.PI) * 0.5f * amt + Mth.sin(age * 0.067f) * 0.05f;
            armL.xRot += Mth.cos(swing * 0.6662f) * 0.5f * amt - Mth.sin(age * 0.067f) * 0.05f;
            armR.zRot += Mth.cos(age * 0.09f) * 0.05f + 0.05f; armL.zRot -= Mth.cos(age * 0.09f) * 0.05f + 0.05f;
            if (attackTime > 0) { float a = Mth.sin(attackTime * Mth.PI) * 1.4f; armR.xRot -= a; armL.xRot -= a; }
        }
    }
}
