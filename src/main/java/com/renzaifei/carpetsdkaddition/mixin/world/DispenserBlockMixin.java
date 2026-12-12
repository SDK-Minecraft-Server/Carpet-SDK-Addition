package com.renzaifei.carpetsdkaddition.mixin.world;

//#if MC >= 260400
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//$$ import com.renzaifei.carpetsdkaddition.rules.dispenserCollectCauldron;
//$$ import com.renzaifei.carpetsdkaddition.rules.dispenserCollectXp;
//$$ import net.minecraft.core.dispenser.BlockSource;
//$$ import net.minecraft.core.dispenser.DispenseBehavior;
//$$ import net.minecraft.core.dispenser.DropItemDispenseBehavior;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$ import net.minecraft.world.level.block.DispenserBlock;
//$$ import net.minecraft.world.level.block.DropperBlock;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$
//$$ @Mixin(DispenserBlock.class)
//$$ public abstract class DispenserBlockMixin {
//$$     @WrapOperation(method = "dispenseFrom", at = @At(value = "INVOKE",
//$$             target = "Lnet/minecraft/core/dispenser/DispenseBehavior;dispense(Ljava/lang/Iterable;Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
//$$     private ItemStack csdk$collect(Iterable<DispenseBehavior> behaviors, BlockSource source, ItemStack stack,
//$$                                   Operation<ItemStack> original) {
//$$         if (source.state().getBlock() instanceof DropperBlock || !stack.isItemEnabled(source.level().enabledFeatures())) {
//$$             return original.call(behaviors, source, stack);
//$$         }
//$$
//$$         ItemStack collected = ItemStack.EMPTY;
//$$         if (stack.is(Items.BUCKET)) {
//$$             collected = dispenserCollectCauldron.collect(source);
//$$         } else if (stack.is(Items.GLASS_BOTTLE)) {
//$$             collected = dispenserCollectXp.collect(source);
//$$         }
//$$         if (collected.isEmpty()) {
//$$             return original.call(behaviors, source, stack);
//$$         }
//$$
//$$         // Vanilla's consumeWithRemainder always returns Success.
//$$         var result = (DispenseBehavior.DispenseResult.Success) DispenseBehavior.consumeWithRemainder(source, stack, collected);
//$$         DropItemDispenseBehavior.INSTANCE.playSuccessSound(source);
//$$         DispenseBehavior.playDefaultAnimation(source, source.state().getValue(DispenserBlock.FACING));
//$$         return result.remaining();
//$$     }
//$$ }
//#endif
