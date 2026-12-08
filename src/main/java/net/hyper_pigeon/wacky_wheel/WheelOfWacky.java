package net.hyper_pigeon.wacky_wheel;

import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyAttributes;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyBlocks;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyCommands;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyItems;
import net.hyper_pigeon.wacky_wheel.spell.SpellManager;
import net.hyper_pigeon.wacky_wheel.spell.SpellTypeReloadListener;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(WheelOfWacky.MOD_ID)
public class WheelOfWacky {

    public static final String MOD_ID = "wacky_wheel";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    public WheelOfWacky() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        WheelOfWackyBlocks.init(modBus);
        WheelOfWackyItems.init(modBus);
        WheelOfWackyAttributes.init(modBus);

        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(new SpellTypeReloadListener()));
        MinecraftForge.EVENT_BUS.addListener(WheelOfWackyCommands::register);
        MinecraftForge.EVENT_BUS.addListener(SpellManager::onLevelTick);
    }
}
