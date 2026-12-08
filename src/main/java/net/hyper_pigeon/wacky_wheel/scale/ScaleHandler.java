package net.hyper_pigeon.wacky_wheel.scale;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Applies the scale attribute to hitboxes and eye height on both sides. */
@Mod.EventBusSubscriber(modid = WheelOfWacky.MOD_ID)
public class ScaleHandler {

    // Keyed by attribute instance: Entity.equals compares network ids, which collide between client and server.
    private static final Map<AttributeInstance, Float> APPLIED = Collections.synchronizedMap(new WeakHashMap<>());

    public static float getScale(LivingEntity entity) {
        // getAttributes() is still null while the Entity constructor is running.
        if (entity.getAttributes() == null) {
            return 1.0F;
        }
        AttributeInstance instance = entity.getAttribute(WheelOfWackyAttributes.SCALE.get());
        return instance == null ? 1.0F : (float) instance.getValue();
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        float scale = getScale(entity);
        if (scale != 1.0F) {
            event.setNewSize(event.getNewSize().scale(scale), false);
            event.setNewEyeHeight(event.getNewEyeHeight() * scale);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        AttributeInstance instance = entity.getAttribute(WheelOfWackyAttributes.SCALE.get());
        if (instance == null) {
            return;
        }
        float scale = (float) instance.getValue();
        if (APPLIED.getOrDefault(instance, 1.0F) != scale) {
            APPLIED.put(instance, scale);
            entity.refreshDimensions();
        }
    }
}
