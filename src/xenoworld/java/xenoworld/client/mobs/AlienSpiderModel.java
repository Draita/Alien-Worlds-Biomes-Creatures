package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Spider;
import xenoworld.Xeno;

/** Tiny high-slung body on 8 needle legs of 3 segments, twitching fangs, pinprick eye cluster. */
public class AlienSpiderModel<T extends Spider> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_spider"), "main");
    private final ModelPart root, body, head, abd, fangL, fangR;
    private final ModelPart[] hip = new ModelPart[8], knee = new ModelPart[8], foot = new ModelPart[8];

    public AlienSpiderModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body"); head = body.getChild("head"); abd = body.getChild("abdomen");
        fangL = head.getChild("fang_l"); fangR = head.getChild("fang_r");
        for (int i = 0; i < 8; i++) { hip[i] = body.getChild("hip" + i); knee[i] = hip[i].getChild("knee"); foot[i] = knee[i].getChild("foot"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition b = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2, -2, 4, 4, 4), PartPose.offset(0, 6, 0));
        PartDefinition h = b.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 0).addBox(-2, -2, -3, 4, 4, 3), PartPose.offset(0, 0, -2));
        CubeListBuilder fang = CubeListBuilder.create().texOffs(0, 16).addBox(-0.5f, 0, -0.5f, 1, 3, 1);
        h.addOrReplaceChild("fang_l", fang, PartPose.offsetAndRotation(1, 1.5f, -2.5f, 0.3f, 0, 0));
        h.addOrReplaceChild("fang_r", fang, PartPose.offsetAndRotation(-1, 1.5f, -2.5f, 0.3f, 0, 0));
        b.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5f, -2.5f, 0, 5, 5, 7).texOffs(0, 20).addBox(-2, -3.5f, 0.5f, 4, 1, 6),
            PartPose.offsetAndRotation(0, 1, 2, -0.4f, 0, 0));
        for (int i = 0; i < 8; i++) {
            float s = (i & 1) == 0 ? 1 : -1; int j = i >> 1;
            PartDefinition hp = b.addOrReplaceChild("hip" + i, CubeListBuilder.create().texOffs(0, 32).addBox(-0.5f, 0, -0.5f, 1, 9, 1),
                PartPose.offsetAndRotation(s * 1.5f, 0, (j - 1.5f) * 1.3f, 0, s * (1.5f - j) * 0.45f, -s * 2.0f));
            PartDefinition k = hp.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(4, 32).addBox(-0.5f, 0, -0.5f, 1, 12, 1),
                PartPose.offsetAndRotation(0, 9, 0, 0, 0, s * 1.1f));
            k.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(8, 32).addBox(-0.5f, 0, -0.5f, 1, 14, 1),
                PartPose.offsetAndRotation(0, 12, 0, 0, 0, s * 0.8f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(T e, float swing, float amt, float age, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        for (int i = 0; i < 8; i++) {
            float s = (i & 1) == 0 ? 1 : -1, ph = swing * 0.6662f * 1.3f + (i >> 1) * Mth.HALF_PI + (i & 1) * Mth.PI;
            float lift = Math.max(0, Mth.sin(ph));
            float tw = Math.max(0, Mth.sin(age * 0.37f + i * 5.1f) - 0.92f) * 8;
            hip[i].yRot += s * Mth.cos(ph) * 0.5f * amt;
            hip[i].zRot -= s * (lift * 0.6f * amt + tw * 0.15f);
            knee[i].zRot += s * (lift * 0.5f * amt + tw * 0.4f + Mth.sin(age * 0.05f + i) * 0.03f);
            foot[i].zRot += s * lift * 0.3f * amt;
        }
        body.y += Mth.cos(age * 0.09f) * 0.5f + Math.abs(Mth.cos(swing * 1.3f)) * 0.8f * amt;
        body.zRot = Mth.sin(age * 0.07f) * 0.04f + Mth.sin(swing * 0.6662f) * 0.06f * amt;
        abd.xRot += Mth.sin(age * 0.11f) * 0.08f;
        abd.yRot = Mth.sin(swing * 0.6662f) * 0.15f * amt;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.6f; head.xRot = pitch * Mth.DEG_TO_RAD * 0.6f;
        float f = Mth.sin(age * 0.9f) * 0.2f + (e.getTarget() != null ? Mth.sin(age * 2.2f) * 0.3f : 0);
        fangL.yRot = f; fangR.yRot = -f;
        fangL.xRot += Math.abs(f); fangR.xRot += Math.abs(f);
    }
}
