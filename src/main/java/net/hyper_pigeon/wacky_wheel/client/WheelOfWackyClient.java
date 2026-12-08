package net.hyper_pigeon.wacky_wheel.client;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.client.model.armor.PropellerHatModel;
import net.hyper_pigeon.wacky_wheel.client.renderer.block.WackyWheelBlockEntityRenderer;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyBlocks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WheelOfWacky.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class WheelOfWackyClient {

    public static final ModelLayerLocation PROPELLER_HAT_MODEL_LAYER =
            new ModelLayerLocation(new ResourceLocation(WheelOfWacky.MOD_ID, "propeller_hat"), "main");
    public static final ModelLayerLocation WACKY_WHEEL_MODEL_LAYER =
            new ModelLayerLocation(new ResourceLocation(WheelOfWacky.MOD_ID, "wacky_wheel"), "main");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PROPELLER_HAT_MODEL_LAYER, PropellerHatModel::createLayer);
        event.registerLayerDefinition(WACKY_WHEEL_MODEL_LAYER, WackyWheelBlockEntityRenderer::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(WheelOfWackyBlocks.WACKY_WHEEL_BLOCK_ENTITY.get(), WackyWheelBlockEntityRenderer::new);
    }
}
