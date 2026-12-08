package net.hyper_pigeon.wacky_wheel.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.minecraftforge.fml.loading.FMLPaths;

import java.util.List;

/**
 * config/wacky_wheel.toml, with one entry per spell under [enabledSpells]. ForgeConfigSpec cannot
 * hold keys that are only known once datapacks load, so the file is handled directly.
 */
public class WackyWheelConfig {
    private final CommentedFileConfig file;

    private WackyWheelConfig(CommentedFileConfig file) {
        this.file = file;
    }

    public static WackyWheelConfig load() {
        CommentedFileConfig file = CommentedFileConfig.builder(FMLPaths.CONFIGDIR.get().resolve(WheelOfWacky.MOD_ID + ".toml"))
                .sync()
                .preserveInsertionOrder()
                .build();
        try {
            file.load();
        } catch (Exception e) {
            WheelOfWacky.LOG.error("Could not read the config file; all spells are enabled until it is fixed.", e);
            file.close();
            return new WackyWheelConfig(null);
        }
        return new WackyWheelConfig(file);
    }

    /** Spells not listed yet are added as enabled. */
    public boolean isEnabled(String spellId) {
        if (file == null) {
            return true;
        }
        // A list path keeps dots in a spell id from being read as nesting.
        List<String> path = List.of("enabledSpells", spellId);
        if (!file.contains(path)) {
            file.set(path, true);
        }
        return Boolean.TRUE.equals(file.<Boolean>get(path));
    }

    public void saveAndClose() {
        if (file != null) {
            file.save();
            file.close();
        }
    }
}
