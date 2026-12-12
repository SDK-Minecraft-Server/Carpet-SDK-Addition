package com.renzaifei.carpetsdkaddition.rules;

import com.renzaifei.carpetsdkaddition.CarpetSDKAdditionSettings;
//#if MC < 260400
import com.renzaifei.carpetsdkaddition.api.dispenser.MyFallibleItemDispenserBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
//#endif
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;


public class dispenserCollectCauldron
        //#if MC < 260400
        extends MyFallibleItemDispenserBehavior
        //#endif
{
    private static final Map<Block, Item> FLUID_BUCKETS = Map.of(
            Blocks.WATER_CAULDRON, Items.WATER_BUCKET,
            Blocks.LAVA_CAULDRON, Items.LAVA_BUCKET,
            Blocks.POWDER_SNOW_CAULDRON, Items.POWDER_SNOW_BUCKET
    );

    //#if MC < 260400
    public dispenserCollectCauldron(DispenseItemBehavior oldDispenserBehavior) {
        super(oldDispenserBehavior);
    }

    public static void init(){
        DispenserBlock.registerBehavior(Items.BUCKET,
                new dispenserCollectCauldron(DispenserBlock.DISPENSER_REGISTRY.get(Items.BUCKET)));
    }

    @Override
    public ItemStack dispenseSilently(BlockSource pointer, ItemStack stack) {
        ItemStack bucket = collect(pointer);
        if (bucket.isEmpty()) return stack;
        this.setSuccess(true);
        return this.replaceItem(pointer, stack, bucket);
    }
    //#endif

    public static ItemStack collect(BlockSource pointer) {
        if (!CarpetSDKAdditionSettings.dispenserCollectCauldron) return ItemStack.EMPTY;
        ServerLevel serverLevel = pointer.level();
        BlockPos faceBlockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
        BlockState faceBlockState = serverLevel.getBlockState(faceBlockPos);
        Block faceBlock = faceBlockState.getBlock();
        Item bucket = FLUID_BUCKETS.get(faceBlock);
        if (bucket == null || !faceBlockState.is(BlockTags.CAULDRONS)
                || !((AbstractCauldronBlock) faceBlock).isFull(faceBlockState)) return ItemStack.EMPTY;
        serverLevel.setBlock(faceBlockPos, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
        return new ItemStack(bucket);
    }
}
