package net.hyper_pigeon.wacky_wheel.client.renderer.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.block.WackyWheelBlock;
import net.hyper_pigeon.wacky_wheel.block.entity.WackyWheelBlockEntity;
import net.hyper_pigeon.wacky_wheel.client.WheelOfWackyClient;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;

import java.time.LocalDate;
import java.time.temporal.ChronoField;

public class WackyWheelBlockEntityRenderer implements BlockEntityRenderer<WackyWheelBlockEntity> {

    public static final Material JUNE_WHEEL_TEXTURE = new Material(
            TextureAtlas.LOCATION_BLOCKS, new ResourceLocation(WheelOfWacky.MOD_ID, "block/wheel_pride"));

    public static final Material WHEEL_TEXTURE = new Material(
            TextureAtlas.LOCATION_BLOCKS, new ResourceLocation(WheelOfWacky.MOD_ID, "block/wheel"));

    private final ModelPart wheel;
    private final ModelPart main_wheel;
    private final ModelPart eye;

    private final Font font;
    private final ItemRenderer itemRenderer;

    public WackyWheelBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        ModelPart root = ctx.bakeLayer(WheelOfWackyClient.WACKY_WHEEL_MODEL_LAYER);
        this.wheel = root.getChild("wheel");
        this.main_wheel = wheel.getChild("main_wheel");
        this.eye = wheel.getChild("eye");
        this.font = ctx.getFont();
        this.itemRenderer = ctx.getItemRenderer();
    }
    @Override
    public void render(WackyWheelBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
        VertexConsumer vertexConsumer = getTexture().buffer(vertexConsumers, RenderType::entityCutout);
        int lightAbove = LevelRenderer.getLightColor(entity.getLevel(), entity.getBlockPos().above());
        Direction blockDirection = entity.getBlockState().getValue(WackyWheelBlock.FACING);
        float degreeOffset = (blockDirection.equals(Direction.WEST) || blockDirection.equals(Direction.EAST)) ? -90F : 90F;

        matrices.pushPose();
        matrices.translate(0.5,-0.5,0.5);
        matrices.mulPose(Axis.YP.rotationDegrees(degreeOffset  + blockDirection.toYRot()));

        if(!entity.getWedgeSpells().isEmpty()) {
            Component text = Component.literal(entity.getCurrentWedgeName());
            int textColor = entity.getCurrentWedgeSpell().titleColor().isPresent() ? entity.getCurrentWedgeSpell().titleColor().get().getValue(): 553648127;
            if (entity.isSpinning()) {
                renderText(text, matrices, vertexConsumers, lightAbove, textColor);
            }
            this.main_wheel.xRot = (float) ((Math.PI/180F) * clerp(tickDelta,entity.getPreviousRoll(), entity.getRoll()));

            for(int i = 0; i < entity.getWedgeSpells().size(); i++) {
                float pitch = 360 - i*22.5F;
                Item item = entity.getWedgeSpells().get(i).item();

                matrices.pushPose();
                matrices.translate(0,1.0,0);
                matrices.mulPose(Axis.XP.rotationDegrees(clerp(tickDelta,entity.getPreviousRoll(), entity.getRoll())));
                matrices.mulPose(Axis.XP.rotationDegrees(pitch));
                matrices.mulPose(Axis.YP.rotationDegrees(90F));
                matrices.translate(0F, 1.1F, -0.10F);
                matrices.scale(0.3F, 0.3F, 0.3F);
                this.itemRenderer.renderStatic(item.getDefaultInstance(), ItemDisplayContext.NONE, lightAbove, overlay, matrices, vertexConsumers, entity.getLevel(), 0);
                matrices.popPose();
            }
        }

        this.wheel.render(matrices,vertexConsumer,lightAbove,overlay);
        matrices.popPose();
    }

    void renderText(Component text, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int color) {
        matrices.pushPose();
        RenderSystem.disableCull();
        matrices.mulPose(Axis.YP.rotationDegrees(270F));
        matrices.scale(0.035F, -0.035F, 0.035F);

        float x = (float)(-this.font.width(text) / 2);

        this.font.drawInBatch(
                text,
                x,
                -85.0F,
                color,
                false,
                matrices.last().pose(),
                vertexConsumers,
                Font.DisplayMode.POLYGON_OFFSET,
               0,
                light
        );
        RenderSystem.enableCull();
        matrices.popPose();
    }

    public static LayerDefinition createLayer() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        PartDefinition wheel = modelPartData.addOrReplaceChild("wheel", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition main_wheel = wheel.addOrReplaceChild("main_wheel", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-0.5F, -23.5F, -24.0F, 6.0F, 48.0F, 48.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.5F, -0.5F, 0.0F));

        PartDefinition frame = main_wheel.addOrReplaceChild("frame", CubeListBuilder.create().texOffs(74, 0).mirror().addBox(-1.5F, -4.8734F, -24.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(78, 0).mirror().addBox(-1.5F, -4.8734F, 22.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(66, 0).mirror().addBox(-1.5F, -24.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(69, 0).mirror().addBox(-1.5F, 22.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.5F, 0.0F));

        PartDefinition hexadecagon_r1 = frame.addOrReplaceChild("hexadecagon_r1", CubeListBuilder.create().texOffs(67, 0).mirror().addBox(-2.0F, 22.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(70, 0).mirror().addBox(-2.0F, -24.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(78, 0).mirror().addBox(-2.0F, -4.8734F, 22.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(66, 0).mirror().addBox(-2.0F, -4.8734F, -24.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.3927F, 0.0F, 0.0F));

        PartDefinition hexadecagon_r2 = frame.addOrReplaceChild("hexadecagon_r2", CubeListBuilder.create().texOffs(69, 0).mirror().addBox(-2.0F, 22.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(68, 0).mirror().addBox(-2.0F, -24.5F, -4.8734F, 8.0F, 2.0F, 9.7467F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(75, 0).mirror().addBox(-2.0F, -4.8734F, 22.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(73, 0).mirror().addBox(-2.0F, -4.8734F, -24.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, -0.3927F, 0.0F, 0.0F));

        PartDefinition hexadecagon_r3 = frame.addOrReplaceChild("hexadecagon_r3", CubeListBuilder.create().texOffs(76, 0).mirror().addBox(-2.0F, -4.8734F, 22.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(68, 0).mirror().addBox(-2.0F, -4.8734F, -24.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));

        PartDefinition hexadecagon_r4 = frame.addOrReplaceChild("hexadecagon_r4", CubeListBuilder.create().texOffs(78, 0).mirror().addBox(-2.0F, -4.8734F, 22.5F, 8.0F, 9.7467F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(71, 0).mirror().addBox(-2.0F, -4.8734F, -24.5F, 8.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition eye = wheel.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.5F, -4.5F, -4.5F, 11.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(98, 14).mirror().addBox(-4.5F, 3.0F, -2.0F, 2.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.5F, 0.5F, 0.5F));

        PartDefinition cube_r1 = eye.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(73, 3).mirror().addBox(8.5F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-13.0F, 9.0F, 2.0F, -0.48F, 0.0F, 0.0F));

        PartDefinition cube_r2 = eye.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(73, 3).mirror().addBox(8.5F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-13.0F, 9.0F, -3.0F, 0.48F, 0.0F, 0.0F));
        return LayerDefinition.create(modelData, 128, 128);
    }

    private static boolean isJune() {
        LocalDate localDate = LocalDate.now();
        int m = localDate.get(ChronoField.MONTH_OF_YEAR);
        return m == 6;
    }

    public Material getTexture() {
        return isJune() ? JUNE_WHEEL_TEXTURE : WHEEL_TEXTURE;
    }

    public float clerp(float delta, float startingAngle, float endAngle) {
        if (endAngle < startingAngle) {
            endAngle += 360;
        }
        float interpolatedAngle = startingAngle + delta * (endAngle - startingAngle);


        interpolatedAngle %= 360;
        return interpolatedAngle;
    }
}
