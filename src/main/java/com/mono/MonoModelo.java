package com.mono;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MonoModelo extends HierarchicalModel<Mono> {
    private final ModelPart raiz;

    public MonoModelo(ModelPart raiz) {
        this.raiz = raiz;
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition r = malla.getRoot();
        r.addOrReplaceChild("cuerpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, 0, -2, 6, 7, 4), PartPose.offset(0, 12, 0));
        PartDefinition cabeza = r.addOrReplaceChild("cabeza", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.5f, -6, -3, 7, 6, 6), PartPose.offset(0, 12, 0));
        cabeza.addOrReplaceChild("hocico", CubeListBuilder.create()
                .texOffs(28, 12).addBox(-2.5f, -3, -4, 5, 3, 1), PartPose.ZERO);
        cabeza.addOrReplaceChild("orejas", CubeListBuilder.create()
                .texOffs(42, 12).addBox(-5.5f, -5, -0.5f, 2, 3, 1)
                .texOffs(42, 12).addBox(3.5f, -5, -0.5f, 2, 3, 1), PartPose.ZERO);
        for (int i = 0; i < 2; i++) {
            float lado = i == 0 ? -1 : 1;
            r.addOrReplaceChild("brazo" + i, CubeListBuilder.create()
                    .texOffs(0, 26).addBox(-1, 0, -1, 2, 8, 2), PartPose.offset(lado * 4, 12.5f, 0));
            r.addOrReplaceChild("pierna" + i, CubeListBuilder.create()
                    .texOffs(10, 26).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(lado * 1.8f, 19, 0));
        }
        PartDefinition cola = r.addOrReplaceChild("cola", CubeListBuilder.create()
                .texOffs(20, 26).addBox(-0.5f, -0.5f, 0, 1, 1, 6), PartPose.offset(0, 18, 2));
        cola.addOrReplaceChild("punta", CubeListBuilder.create()
                .texOffs(36, 26).addBox(-0.5f, -4.5f, -0.5f, 1, 5, 1), PartPose.offset(0, 0, 6));
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(Mono mono, float paso, float fuerza, float edad, float giro, float inclinacion) {
        boolean sentado = mono.isPassenger() || mono.isInSittingPose();
        raiz.y = sentado ? 4 : 0;

        ModelPart cabeza = raiz.getChild("cabeza");
        cabeza.yRot = Mth.clamp(giro, -60, 60) * Mth.DEG_TO_RAD;
        cabeza.xRot = inclinacion * Mth.DEG_TO_RAD;

        for (int i = 0; i < 2; i++) {
            float fase = i == 0 ? 0 : Mth.PI;
            float mover = Mth.cos(paso * 0.66f + fase) * 1.4f * fuerza;
            raiz.getChild("brazo" + i).xRot = sentado ? -0.6f : -mover;
            raiz.getChild("pierna" + i).xRot = sentado ? -1.5f : mover;
        }
        raiz.getChild("cola").yRot = Mth.sin(edad * 0.12f) * 0.5f;
        raiz.getChild("cola").xRot = sentado ? 0.3f : -0.2f;
    }
}
