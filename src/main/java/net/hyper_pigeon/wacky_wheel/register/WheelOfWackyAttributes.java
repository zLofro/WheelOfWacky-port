package net.hyper_pigeon.wacky_wheel.register;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WheelOfWackyAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, WheelOfWacky.MOD_ID);

    /** Stand-in for the vanilla generic.scale attribute, which does not exist in 1.20.1. */
    public static final RegistryObject<Attribute> SCALE = ATTRIBUTES.register("scale",
            () -> new RangedAttribute("attribute.name.wacky_wheel.scale", 1.0D, 0.0625D, 16.0D).setSyncable(true));

    public static void init(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        modBus.addListener(WheelOfWackyAttributes::addToLivingEntities);
    }

    private static void addToLivingEntities(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            event.add(type, SCALE.get());
        }
    }
}
