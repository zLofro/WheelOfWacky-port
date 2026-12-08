package net.hyper_pigeon.wacky_wheel.spell;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.config.WackyWheelConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public class SpellTypeReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public SpellTypeReloadListener() {
        super(GSON, "spell_type");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        SpellTypeRegistry.clear();
        WackyWheelConfig config = WackyWheelConfig.load();
        prepared.forEach((location, element) -> {
            try {
                var dataResult = SpellType.CODEC.parse(JsonOps.INSTANCE,element);
                var spellType = dataResult.resultOrPartial((s -> {}));

                if (dataResult.error().isPresent()) {
                    if (spellType.isPresent())
                        WheelOfWacky.LOG.warn("Error loading Spell Type '{}'. Spell Type will only be partially loaded. {}", location, dataResult.error().get().message());
                    else
                        WheelOfWacky.LOG.warn("Error loading Spell Type '{}'. (Skipping). {}", location, dataResult.error().get().message());
                }


                if (spellType.isEmpty()) return;
                if (SpellTypeRegistry.containsKey(location))
                    SpellTypeRegistry.update(location, spellType.get());
                else {
                    if (config.isEnabled(location.toString())) {
                        SpellTypeRegistry.register(location, spellType.get());
                    }
                }
            }
            catch(Exception e) {
                WheelOfWacky.LOG.error("Could not load spell type at location '{}'. (Skipping). {}", location, e);
            }


        });

        config.saveAndClose();
    }

}
