package net.hyper_pigeon.wacky_wheel.spell;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.List;

public class SpellManager {

    private static List<Spell> inProgressSpells = new ArrayList<>();

    public static void addSpell(SpellType spellType, ServerPlayer serverPlayerEntity) {
        inProgressSpells.add(new Spell(spellType,serverPlayerEntity));
        if(spellType.flavorText().isPresent()) {
            String flavorTextColor = spellType.flavorTextColor().isPresent() ? spellType.flavorTextColor().get().serialize() : "gray";
            String parsedCommand = String.format("execute as %s run title @s subtitle {\"text\":\"%s\",\"color\":\"%s\",\"italic\":true}", serverPlayerEntity.getStringUUID(), spellType.flavorText().get(), flavorTextColor);
            runCommand(serverPlayerEntity, parsedCommand);
        }
        String titleColor = spellType.titleColor().isPresent() ? spellType.titleColor().get().serialize() : "gray";
        String parsedCommand = String.format("execute as %s run title @s title {\"text\":\"%s\",\"bold\":true,\"color\":\"%s\"}", serverPlayerEntity.getStringUUID(), spellType.name(), titleColor);
        runCommand(serverPlayerEntity, parsedCommand);
    }

    public static void castSpell(SpellType spellType, ServerPlayer serverPlayerEntity){
        String executeModifier = spellType.executeOnCastFunctionAtPlayer().isPresent() && spellType.executeOnCastFunctionAtPlayer().get() ? "at" : "as";
        String targetSelector = spellType.onCastTargetSelector().isPresent() ? spellType.onCastTargetSelector().get() : serverPlayerEntity.getStringUUID();

        String parsedCommand = "execute " + executeModifier  + " " + targetSelector + " run function " + "wacky_wheel:" + spellType.onCastFunction();
        runCommand(serverPlayerEntity, parsedCommand);
    }

    public static void onSpellTick(SpellType spellType, ServerPlayer serverPlayerEntity) {
        if(spellType.onTickFunction().isPresent()) {
            String executeModifier = spellType.executeOnTickFunctionAtPlayer().isPresent() && spellType.executeOnTickFunctionAtPlayer().get() ? "at" : "as";
            String targetSelector = spellType.onTickTargetSelector().isPresent() ? spellType.onTickTargetSelector().get() : serverPlayerEntity.getStringUUID();

            String parsedCommand = "execute " + executeModifier  + " " + targetSelector + " run function " + "wacky_wheel:" + spellType.onTickFunction().get();
            runCommand(serverPlayerEntity, parsedCommand);
        }
    }

    public static void onSpellEnd(SpellType spellType, ServerPlayer serverPlayerEntity){
        if(spellType.onEndFunction().isPresent()) {
            String executeModifier = spellType.executeOnEndFunctionAtPlayer().isPresent() && spellType.executeOnEndFunctionAtPlayer().get() ? "at" : "as";
            String targetSelector = spellType.onEndTargetSelector().isPresent() ? spellType.onEndTargetSelector().get() : serverPlayerEntity.getStringUUID();

            String parsedCommand = "execute " + executeModifier  + " " + targetSelector + " run function " + "wacky_wheel:" + spellType.onEndFunction().get();
            runCommand(serverPlayerEntity, parsedCommand);
        }
    }

    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverWorld)) {
            return;
        }
        // This event fires once per dimension; only process spells once per game tick.
        if (serverWorld.dimension() != Level.OVERWORLD) {
            return;
        }
        for(Spell spell : inProgressSpells) {
            if (serverWorld.getGameTime() >= spell.getStartTime() && !spell.hasBeenCasted()) {
                castSpell(spell.getSpellType(), spell.getPlayer());
                spell.setHasBeenCasted(true);
            }
            else if (serverWorld.getGameTime() >= spell.getEndTime()) {
                onSpellEnd(spell.getSpellType(), spell.getPlayer());
            }
            else {
                onSpellTick(spell.getSpellType(), spell.getPlayer());
            }
        }
        inProgressSpells.removeIf(spell -> serverWorld.getGameTime() >= spell.getEndTime());
    }

    private static void runCommand(ServerPlayer player, String command) {
        CommandSourceStack source = player.getServer().createCommandSourceStack().withSuppressedOutput().withMaximumPermission(2);
        player.getServer().getCommands().performPrefixedCommand(source, command);
    }
}
