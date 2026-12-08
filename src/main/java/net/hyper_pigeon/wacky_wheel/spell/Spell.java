package net.hyper_pigeon.wacky_wheel.spell;

import net.minecraft.server.level.ServerPlayer;

public class Spell {
    private SpellType spellType;
    private ServerPlayer player;
    private long startTime;
    private long endTime;

    private boolean hasBeenCasted;

    public Spell(SpellType spellType, ServerPlayer player){
        this.spellType = spellType;
        this.player = player;
        this.startTime = player.serverLevel().getGameTime() + spellType.castingTime();
        this.endTime = spellType.duration().isPresent() ? player.serverLevel().getGameTime() + spellType.castingTime() +  spellType.duration().get() : startTime;
        this.hasBeenCasted = false;
    }

    public long getStartTime(){
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public SpellType getSpellType() {
        return spellType;
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public boolean hasBeenCasted() {
        return hasBeenCasted;
    }

    public void setHasBeenCasted(boolean hasBeenCasted) {
        this.hasBeenCasted = hasBeenCasted;
    }


}
