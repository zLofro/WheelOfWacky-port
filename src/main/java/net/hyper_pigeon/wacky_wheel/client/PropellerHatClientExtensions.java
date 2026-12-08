package net.hyper_pigeon.wacky_wheel.client;

import net.hyper_pigeon.wacky_wheel.client.model.armor.PropellerHatModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public class PropellerHatClientExtensions implements IClientItemExtensions {
    private PropellerHatModel model;

    @Override
    public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (slot != EquipmentSlot.HEAD) {
            return original;
        }
        if (model == null) {
            model = new PropellerHatModel(Minecraft.getInstance().getEntityModels().bakeLayer(WheelOfWackyClient.PROPELLER_HAT_MODEL_LAYER));
        }
        return model;
    }
}
