package com.renzaifei.carpetsdkaddition.rules;

import com.renzaifei.carpetsdkaddition.CarpetSDKAdditionSettings;
//#if MC < 260400
import com.renzaifei.carpetsdkaddition.api.dispenser.MyFallibleItemDispenserBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
//#endif
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class dispenserCollectXp
        //#if MC < 260400
        extends MyFallibleItemDispenserBehavior
        //#endif
{
    //#if MC < 260400
    public dispenserCollectXp(DispenseItemBehavior oldDispenserBehavior) {
        super(oldDispenserBehavior);
    }

    public static void init(){
        DispenserBlock.registerBehavior(Items.GLASS_BOTTLE,
                    new dispenserCollectXp(DispenserBlock.DISPENSER_REGISTRY.get(Items.GLASS_BOTTLE)));
    }

    @Override
    public ItemStack dispenseSilently(BlockSource pointer, ItemStack itemStack) {
        ItemStack bottle = collect(pointer);
        if (bottle.isEmpty()) return itemStack;
        this.setSuccess(true);
        return this.replaceItem(pointer, itemStack, bottle);
    }
    //#endif

    public static ItemStack collect(BlockSource pointer) {
        if (!CarpetSDKAdditionSettings.dispenserCollectXp){
            return ItemStack.EMPTY;
        }
        BlockPos faceBlockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));

        List<ExperienceOrb> xpEntityList = pointer.level().getEntitiesOfClass(ExperienceOrb.class,new AABB(faceBlockPos), Entity::isAlive);

        int currentXp = 0;

        for (ExperienceOrb xpEntity : xpEntityList){
            for (; xpEntity.count> 0 ;--xpEntity.count) {
                currentXp += xpEntity.getValue();

                if (xpEntity.count == 1){
                    xpEntity.discard();
                }
                if (currentXp >= 8){
                    return new ItemStack(Items.EXPERIENCE_BOTTLE);
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
