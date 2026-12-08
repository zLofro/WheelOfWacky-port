package net.hyper_pigeon.wacky_wheel.client.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * A humanoid armor model that draws only the propeller hat. The humanoid parts exist so the armor
 * layer can copy the wearer's pose onto them; they are never rendered.
 */
public class PropellerHatModel extends HumanoidModel<LivingEntity> {
    private final ModelPart propellerHat;

    public PropellerHatModel(ModelPart root) {
        super(LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64).bakeRoot());
        this.propellerHat = root.getChild("hat");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        hat.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(0, 27).addBox(-13.0F, -2.0F, 0.0F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 0.0F, -8.0F));

        PartDefinition crown = hat.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0, 0).addBox(-13.5F, -5.0F, 7.0F, 11.0F, 5.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(0, 16).addBox(-12.5F, -6.0F, 8.0F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 0.0F, -8.0F));

        PartDefinition propeller = crown.addOrReplaceChild("propeller", CubeListBuilder.create().texOffs(0, 4).addBox(-9.0F, -7.8F, 11.5F, 2.0F, 2.8F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition blades = propeller.addOrReplaceChild("blades", CubeListBuilder.create(), PartPose.offset(-8.0F, -7.025F, 12.5F));

        blades.addOrReplaceChild("blade_two_r1", CubeListBuilder.create().texOffs(0, 2).addBox(-5.0F, -0.15F, -1.0F, 4.0F, 0.25F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(1.0F, -0.15F, -1.0F, 4.0F, 0.25F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.025F, 0.0F, 0.0F, 0.7854F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        propellerHat.setRotation(this.hat.xRot, this.hat.yRot, this.hat.zRot);
        propellerHat.setPos(this.hat.x, this.hat.y - 5.0F, this.hat.z);

        poseStack.pushPose();
        poseStack.translate(0.0, -0.20F, -0.25);
        poseStack.scale(0.75F, 0.75F, 0.75F);
        propellerHat.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
