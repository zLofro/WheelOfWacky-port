package net.hyper_pigeon.wacky_wheel.register;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.item.PropellerHat;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WheelOfWackyItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WheelOfWacky.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WheelOfWacky.MOD_ID);

    public static final RegistryObject<Item> PROPELLER_HAT = ITEMS.register("propeller_hat",
            () -> new PropellerHat(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WACKY_WHEEL = ITEMS.register("wacky_wheel",
            () -> new BlockItem(WheelOfWackyBlocks.WACKY_WHEEL.get(), new Item.Properties()));
    public static final RegistryObject<CreativeModeTab> TAB = CREATIVE_TABS.register("wacky_wheel_group",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(WACKY_WHEEL.get()))
                    .title(Component.translatable("itemGroup.wacky_wheel.wheel_of_wacky"))
                    .displayItems((parameters, output) -> output.accept(WACKY_WHEEL.get()))
                    .build());

    public static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);
    }
}
