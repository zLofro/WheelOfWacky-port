package net.hyper_pigeon.wacky_wheel.block.entity;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.block.WackyWheelBlock;
import net.hyper_pigeon.wacky_wheel.register.WheelOfWackyBlocks;
import net.hyper_pigeon.wacky_wheel.spell.SpellManager;
import net.hyper_pigeon.wacky_wheel.spell.SpellType;
import net.hyper_pigeon.wacky_wheel.spell.SpellTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WackyWheelBlockEntity extends BlockEntity {

    private static final Random random = new Random();
    private final List<SpellType> wedgeSpells = new ArrayList<>();
    private ServerPlayer spinningPlayer;
    private float speed = 0.0F;
    private float roll = 0.0F;

    private float previousRoll = 0.0F;

    private boolean spellFlag = false;

    private int previousIndex = 0;

    public WackyWheelBlockEntity(BlockPos pos, BlockState state) {
        super(WheelOfWackyBlocks.WACKY_WHEEL_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        getWedgeSpells().clear();
        if(nbt.contains("wedgeSpells")) {
            nbt.getList("wedgeSpells",10).forEach(nbtElement -> {
                SpellType.CODEC.parse(NbtOps.INSTANCE, nbtElement)
                        .resultOrPartial(string -> WheelOfWacky.LOG.error("Failed to parse wedge spells: '{}'", string))
                        .ifPresent(wedgeSpells::add);
            });
        }
        this.roll = nbt.getFloat("roll");
        this.previousRoll = nbt.getFloat("previousRoll");
        this.speed = nbt.getFloat("speed");
        this.spellFlag = nbt.getBoolean("spellFlag");

    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        ListTag nbtList = new ListTag();
        getWedgeSpells().forEach(spellType -> SpellType.CODEC.encodeStart(NbtOps.INSTANCE, spellType)
                .resultOrPartial(string -> WheelOfWacky.LOG.error("Failed to save wedge spell: '{}'", string))
                .ifPresent(nbtList::add));
        nbt.put("wedgeSpells",nbtList);
        nbt.putFloat("roll",roll);
        nbt.putFloat("previousRoll", previousRoll);
        nbt.putFloat("speed", speed);
        nbt.putBoolean("spellFlag",spellFlag);
    }

    public float getSpeed(){
        return speed;
    }

    public void setSpeed(float speed){
        this.speed = speed;
    }

    public float getRoll(){
        return roll;
    }

    public void setRoll(float roll){
        roll = roll % 360;
        if (roll < 0) {
            roll += 360;
        }
        this.roll = roll;
    }

    public float getFriction(){
        float friction = 0.05F;
        return friction;
    }

    public boolean isSpinning(){
        return speed > 0.01F;
    }

    public void initWedgeSpells(){
        for (int i = 0; i < 16; i++) {
            wedgeSpells.add((SpellType) SpellTypeRegistry.valueStream().toArray()[random.nextInt(SpellTypeRegistry.size())]);
        }
    }

    public List<SpellType> getWedgeSpells() {
        return wedgeSpells;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if(level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // The wheel is much larger than its block; without this it is culled when the block leaves the screen.
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(3.0D);
    }

    public static void clientTick(Level world, BlockPos blockPos, BlockState blockState, WackyWheelBlockEntity wackyWheelBlockEntity) {
        if(wackyWheelBlockEntity.isSpinning() && wackyWheelBlockEntity.getSpellFlag()) {
            Direction direction = blockState.getValue(WackyWheelBlock.FACING);

            int particleNum = random.nextInt(2) + 2;

            for(int i = 0; i <= particleNum; i++) {
                double x = (double)blockPos.getX() + 0.55 - (double)((random.nextFloat() * 2 - 1) *  3.5F);
                double y = (double)blockPos.getY() + 0.55 - (double)((random.nextFloat() * 2 - 1) *  3.5F);
                double z = (double)blockPos.getZ() + 0.55 - (double)((random.nextFloat() * 2 - 1) *  3.5F);
                double g = 0.4F - (random.nextFloat() + random.nextFloat()) * 0.4F;

            Vec3 vec3d = new Vec3(blockPos.getX() - x ,blockPos.getY() - y ,  blockPos.getZ() - z).normalize();
            double magnitude = 0.005F;

                world.addParticle(
                        new DustParticleOptions(new Vector3f(160,32,240), 1.2F),
                        x + direction.getStepX()*g,
                        y + direction.getStepY()*g,
                        z + direction.getStepZ()*g,
                        vec3d.x * magnitude,
                        vec3d.y * magnitude,
                        vec3d.z * magnitude);
            }

            int index = wackyWheelBlockEntity.getWedgeIndexFromRoll(wackyWheelBlockEntity.getRoll());

            if(wackyWheelBlockEntity.previousIndex != index) {
                world.playLocalSound(blockPos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.RECORDS, 1F, 1F, true);
                wackyWheelBlockEntity.previousIndex = index;
            }
        }
    }

    public static void serverTick(Level world, BlockPos blockPos, BlockState blockState, WackyWheelBlockEntity wackyWheelBlockEntity) {
        if(wackyWheelBlockEntity.getWedgeSpells().isEmpty()) {
            wackyWheelBlockEntity.initWedgeSpells();
            wackyWheelBlockEntity.setChanged();
        }

        if(wackyWheelBlockEntity.getSpinningPlayer() != null) {
            if(wackyWheelBlockEntity.isSpinning()) {
                wackyWheelBlockEntity.setPreviousRoll(wackyWheelBlockEntity.getRoll());
                wackyWheelBlockEntity.setRoll(wackyWheelBlockEntity.getRoll() + wackyWheelBlockEntity.getSpeed());
                wackyWheelBlockEntity.setSpeed(wackyWheelBlockEntity.getSpeed() - wackyWheelBlockEntity.getFriction());
                wackyWheelBlockEntity.setChanged();
            }
            else if(!wackyWheelBlockEntity.isSpinning() && wackyWheelBlockEntity.getSpellFlag()) {
                wackyWheelBlockEntity.setSpeed(0F);
                wackyWheelBlockEntity.setSpellFlag(false);
                int wedgeIndex = wackyWheelBlockEntity.getWedgeIndexFromRoll(wackyWheelBlockEntity.getRoll());
                SpellManager.addSpell(wackyWheelBlockEntity.getWedgeSpells().get(wedgeIndex),wackyWheelBlockEntity.getSpinningPlayer());
                wackyWheelBlockEntity.setSpinningPlayer(null);
                wackyWheelBlockEntity.removeAndReplaceSpell(wedgeIndex,blockPos);
                wackyWheelBlockEntity.setChanged();
            }
        }
        else if(wackyWheelBlockEntity.isSpinning()) {
            wackyWheelBlockEntity.setSpeed(0);
            wackyWheelBlockEntity.spellFlag = false;
            wackyWheelBlockEntity.setChanged();
        }

    }

    public InteractionResult spin(ServerPlayer serverPlayerEntity){
        if(!isSpinning() && !spellFlag) {
            setSpinningPlayer(serverPlayerEntity);
            float startSpeed = random.nextFloat(10F) + 10F;
            setSpeed(startSpeed);
            spellFlag = true;
            setChanged();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public ServerPlayer getSpinningPlayer() {
        return spinningPlayer;
    }

    public void setSpinningPlayer(ServerPlayer spinningPlayer) {
        this.spinningPlayer = spinningPlayer;
    }

    public int getWedgeIndexFromRoll(float roll){
        int index = Math.round(roll/22.5F);
        return Math.floorMod(index, 16);
    }

    public String getCurrentWedgeName(){
        int index = getWedgeIndexFromRoll(this.getRoll());
        SpellType spellType = getWedgeSpells().get(index);
        return spellType.name();
    }

    public SpellType getCurrentWedgeSpell(){
        int index = getWedgeIndexFromRoll(this.getRoll());
        SpellType spellType = getWedgeSpells().get(index);
        return spellType;
    }

    public void setSpellFlag(boolean bl) {
        this.spellFlag = bl;
    }

    public boolean getSpellFlag() {
        return this.spellFlag;
    }

    public float getPreviousRoll(){
        return this.previousRoll;
    }

    public void setPreviousRoll(float previousRoll) {
        this.previousRoll = previousRoll;
    }

    public void removeAndReplaceSpell(int index, BlockPos blockPos){
        getWedgeSpells().set(index, (SpellType) SpellTypeRegistry.valueStream().toArray()[random.nextInt(SpellTypeRegistry.size())]);
        level.playSound(null, blockPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1F, 1);
    }

}
