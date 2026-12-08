package net.hyper_pigeon.wacky_wheel.register;

import net.hyper_pigeon.wacky_wheel.WheelOfWacky;
import net.hyper_pigeon.wacky_wheel.block.WackyWheelBlock;
import net.hyper_pigeon.wacky_wheel.block.entity.WackyWheelBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class WheelOfWackyBlocks {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, WheelOfWacky.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, WheelOfWacky.MOD_ID);

    public static final RegistryObject<Block> WACKY_WHEEL = BLOCKS.register("wacky_wheel",
            () -> new WackyWheelBlock(BlockBehaviour.Properties.of().strength(1.5F, 1200.0F)));

    public static final RegistryObject<BlockEntityType<WackyWheelBlockEntity>> WACKY_WHEEL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("wacky_wheel_block_entity",
                    () -> BlockEntityType.Builder.of(WackyWheelBlockEntity::new, WACKY_WHEEL.get()).build(null));

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
