package net.hyper_pigeon.wacky_wheel.client;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.scale.ScaleHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WheelOfWacky.MOD_ID, value = Dist.CLIENT)
public class ScaleRenderHandler {

    // Lowest priority so nothing can cancel the render after the pose has been pushed.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeRender(RenderLivingEvent.Pre<?, ?> event) {
        float scale = ScaleHandler.getScale(event.getEntity());
        if (scale != 1.0F) {
            event.getPoseStack().pushPose();
            event.getPoseStack().scale(scale, scale, scale);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void afterRender(RenderLivingEvent.Post<?, ?> event) {
        if (ScaleHandler.getScale(event.getEntity()) != 1.0F) {
            event.getPoseStack().popPose();
        }
    }
}
