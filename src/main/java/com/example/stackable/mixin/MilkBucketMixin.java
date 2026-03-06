package com.example.stackable.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MilkBucketItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MilkBucketItem.class)
public class MilkBucketMixin {

    @Inject(method = "finishUsing", at = @At("HEAD"), cancellable = true)
    private void fixStackedMilkBucketUsage(ItemStack stack, World world, LivingEntity user,
                                           CallbackInfoReturnable<ItemStack> cir) {
        // Hanya proses jika user adalah player dan item adalah milk bucket
        if (user instanceof PlayerEntity player && stack.getItem() == Items.MILK_BUCKET) {

            // Hapus semua status effect (vanilla behavior)
            if (!world.isClient) {
                player.clearStatusEffects();
            }

            // Jika player dalam mode creative, return stack yang sama tanpa perubahan
            if (player.getAbilities().creativeMode) {
                cir.setReturnValue(stack);
                return;
            }

            // Jika dalam mode survival
            if (stack.getCount() > 1) {
                // Kurangi stack sebanyak 1
                stack.decrement(1);

                // Berikan bucket kosong ke player
                ItemStack emptyBucket = new ItemStack(Items.BUCKET);
                if (!player.getInventory().insertStack(emptyBucket)) {
                    player.dropItem(emptyBucket, false);
                }

                // Return stack yang sudah dikurangi
                cir.setReturnValue(stack);
            } else {
                // Jika hanya 1 item, return bucket kosong (vanilla behavior)
                cir.setReturnValue(new ItemStack(Items.BUCKET));
            }
        }
    }
}