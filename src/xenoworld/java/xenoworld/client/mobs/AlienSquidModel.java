package xenoworld.client.mobs;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Squid;
import xenoworld.Xeno;

/** Translucent bell, glowing core, side fins, 12 thin 2-segment tentacles + 4 long arms. ageInTicks = tentacle angle (renderer getBob). */
public class AlienSquidModel<T extends Squid> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Xeno.id("alien_squid"), "main");
    private static final int RING = 12, ARMS = 4;
    private final ModelPart root, finL, finR;
    private final ModelPart[] tent = new ModelPart[RING + ARMS], seg = new ModelPart[RING + ARMS];

    public AlienSquidModel(ModelPart root) {
        this.root = root;
        ModelPart bell = root.getChild("bell");
        finL = bell.getChild("fin_l"); finR = bell.getChild("fin_r");
        for (int i = 0; i < tent.length; i++) { tent[i] = root.getChild("t" + i); seg[i] = tent[i].getChild("s"); }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition b = r.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -8, -5, 10, 14, 10), PartPose.offset(0, 8, 0));
        b.addOrReplaceChild("core", CubeListBuilder.create().texOffs(44, 0).addBox(-3, -6, -3, 6, 8, 6), PartPose.ZERO);
        b.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(72, 0).addBox(0, -3, -4, 1, 6, 8), PartPose.offset(5, -2, 0));
        b.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(72, 0).addBox(-1, -3, -4, 1, 6, 8), PartPose.offset(-5, -2, 0));
        for (int i = 0; i < RING + ARMS; i++) {
            boolean arm = i >= RING;
            float f = arm ? (i - RING) * Mth.PI * 2 / ARMS + 0.4f : i * Mth.PI * 2 / RING, rad = arm ? 2.5f : 4.2f;
            int len = arm ? 12 : 8, u = arm ? 8 : 0;
            PartDefinition p = r.addOrReplaceChild("t" + i, CubeListBuilder.create().texOffs(u, 24).addBox(-0.5f, 0, -0.5f, 1, len, 1),
                PartPose.offsetAndRotation(Mth.cos(f) * rad, 14, Mth.sin(f) * rad, 0, f, 0));
            p.addOrReplaceChild("s", CubeListBuilder.create().texOffs(u, 24).addBox(-0.5f, 0, -0.5f, 1, len, 1), PartPose.offset(0, len, 0));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(T e, float swing, float amt, float tentacleAngle, float yaw, float pitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        float t = e.tickCount;
        for (int i = 0; i < tent.length; i++) {
            float k = i * 0.9f, arm = i >= RING ? 1.6f : 1f;
            tent[i].xRot += tentacleAngle * arm + Mth.sin(t * 0.12f + k) * 0.08f;
            tent[i].zRot += Mth.cos(t * 0.09f + k * 1.3f) * 0.1f;
            seg[i].xRot += tentacleAngle * 0.8f * arm + Mth.sin(t * 0.17f + k) * 0.22f;
            seg[i].zRot += Mth.cos(t * 0.13f + k) * 0.18f;
        }
        float fl = 0.15f + Mth.sin(t * 0.15f) * 0.12f + tentacleAngle * 0.2f;
        finL.zRot -= fl; finR.zRot += fl;
    }
}
