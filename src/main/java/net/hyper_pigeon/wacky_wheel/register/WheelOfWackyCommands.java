package net.hyper_pigeon.wacky_wheel.register;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.spell.SpellManager;
import net.hyper_pigeon.wacky_wheel.spell.SpellType;
import net.hyper_pigeon.wacky_wheel.spell.SpellTypeRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

public class WheelOfWackyCommands {

    private static final SuggestionProvider<CommandSourceStack> SPELL_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(SpellTypeRegistry.identifierStream()
                    .filter(identifier -> identifier.getNamespace().equals(WheelOfWacky.MOD_ID))
                    .map(ResourceLocation::getPath)
                    .sorted(), builder);

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wheel")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("spell_type", StringArgumentType.string())
                        .suggests(SPELL_SUGGESTIONS)
                        .executes(context -> {
                            String spellName = StringArgumentType.getString(context, "spell_type");
                            ResourceLocation id = ResourceLocation.tryParse(WheelOfWacky.MOD_ID + ":" + spellName);
                            SpellType spellType = id == null ? null : SpellTypeRegistry.get(id);
                            if (spellType == null) {
                                context.getSource().sendFailure(Component.literal("Unknown spell = %s.".formatted(spellName)));
                                return 0;
                            }

                            ServerPlayer player = context.getSource().getPlayerOrException();
                            SpellManager.addSpell(spellType, player);
                            context.getSource().sendSuccess(() -> Component.literal("Casted spell = %s".formatted(spellName)), false);
                            return 1;
                        })));
    }
}
