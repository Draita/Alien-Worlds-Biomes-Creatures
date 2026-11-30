package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Chicken;
import xenoworld.Xeno;

/** Skittering 2-legged runner: whip neck (3 segments), frill crest, vestigial membrane fans. ageInTicks = flap bob (see renderer). */
public class AlienChickenModel extends HierarchicalModel<Chicken> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_chicken"), "main");
    private final ModelPart root, body, tail, head, crest, wl, wr;
    private final ModelPart[] neck = new ModelPart[3], hip = new ModelPart[2], shin = new ModelPart[2];

    public AlienChickenModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body"); tail = body.getChild("tail"); wl = body.getChild("wl"); wr = body.getChild("wr");
        neck[0] = body.getChild("n0"); neck[1] = neck[0].getChild("n1"); neck[2] = neck[1].getChild("n2");
        head = neck[2].getChild("head"); crest = head.getChild("crest");
        for (int i = 0; i < 2; i++) { hip[i] = root.getChild("hip" + i); shin[i] = hip[i].getChild("shin"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition b = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2.5f, -4, 4, 5, 8), PartPose.offset(0, 11, 0));
        b.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 24).addBox(-0.5f, -0.5f, 0, 1, 1, 6), PartPose.offsetAndRotation(0, -0.5f, 4, 0.3f, 0, 0));
        b.addOrReplaceChild("wl", CubeListBuilder.create().texOffs(0, 24).addBox(0, 0, -3, 1, 5, 7), PartPose.offset(2, -1.5f, 0));
        b.addOrReplaceChild("wr", CubeListBuilder.create().texOffs(0, 24).addBox(-1, 0, -3, 1, 5, 7), PartPose.offset(-2, -1.5f, 0));
        PartDefinition n0 = b.addOrReplaceChild("n0", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, -1.5f, -3.5f, 0.7f, 0, 0));
        PartDefinition n1 = n0.addOrReplaceChild("n1", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5f, -6, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, -6, 0, -1.0f, 0, 0));
        PartDefinition n2 = n1.addOrReplaceChild("n2", CubeListBuilder.create().texOffs(38, 0).addBox(-0.5f, -5, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0, -6, 0, 0.9f, 0, 0));
        PartDefinition h = n2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(44, 0).addBox(-1.5f, -3, -2, 3, 3, 4)
            .texOffs(12, 14).addBox(-0.5f, -2, -5, 1, 1, 3), PartPose.offset(0, -5, 0));
        h.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(0, 14).addBox(-0.5f, -8, -2, 1, 5, 4), PartPose.ZERO);
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1;
            PartDefinition p = r.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(22, 14).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offset(1.5f * s, 13, 0.5f));
            PartDefinition sh = p.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(28, 14).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offset(0, 5, 0));
            sh.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(34, 14).addBox(-1.5f, -1, -2, 3, 1, 2), PartPose.offset(0, 6, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Chicken e, float swing, float amt, float flap, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        float t = e.tickCount;
        for (int i = 0; i < 2; i++) {
            float ph = swing * 0.9f + i * Mth.PI;
            hip[i].xRot += Mth.cos(ph) * 1.1f * amt;
            shin[i].xRot += (Math.max(0, -Mth.sin(ph)) * 1.3f + 0.15f) * amt;
        }
        body.y += -Math.abs(Mth.cos(swing * 0.9f)) * 1.2f * amt;
        body.xRot += 0.12f * amt + Mth.sin(t * 0.07f) * 0.03f;
        // whip neck: each segment lags behind the previous; head snaps (twitch) every ~1.6s
        float twitch = (e.tickCount % 33) < 3 ? Mth.sin(t * 3.1f) * 0.4f : 0;
        for (int i = 0; i < 3; i++) {
            neck[i].xRot += Mth.sin(t * 0.18f - i * 0.9f) * 0.12f + Mth.sin(swing * 0.9f - i * 0.8f) * 0.25f * amt;
            neck[i].yRot += Mth.sin(t * 0.13f - i * 1.1f) * 0.15f + yaw * Mth.DEG_TO_RAD * 0.25f;
        }
        head.xRot += pitch * Mth.DEG_TO_RAD * 0.5f - 0.3f;
        head.yRot += twitch;
        crest.xRot += Mth.sin(t * 0.3f) * 0.12f + amt * 0.4f;
        tail.yRot += Mth.sin(t * 0.2f) * 0.35f; tail.xRot += Mth.cos(swing * 0.9f) * 0.2f * amt;
        float a = e.onGround() ? 0.1f + Mth.sin(t * 0.45f) * 0.04f : 0.5f + Math.min(1.6f, flap);
        wl.zRot -= a; wr.zRot += a;
    }
}
