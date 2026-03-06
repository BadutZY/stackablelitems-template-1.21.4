package com.example.stackable.mixin;

import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class LavaBucketFurnaceMixin {

    @Shadow
    protected DefaultedList<ItemStack> inventory;

    @Unique
    private boolean stackable$consumingLavaBucket = false;

    /**
     * Inject sebelum fuel dikonsumsi untuk cek apakah itu lava bucket
     */
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;decrement(I)V",
                    ordinal = 0
            )
    )
    private static void beforeConsumeFuel(
            net.minecraft.world.World world,
            net.minecraft.util.math.BlockPos pos,
            net.minecraft.block.BlockState state,
            AbstractFurnaceBlockEntity blockEntity,
            CallbackInfo ci
    ) {
        // Dapatkan fuel stack dari inventory
        LavaBucketFurnaceMixin mixin = (LavaBucketFurnaceMixin)(Object)blockEntity;
        ItemStack fuelStack = mixin.inventory.get(1); // Slot 1 = fuel slot

        // Cek apakah fuel adalah lava bucket
        if (!fuelStack.isEmpty() && fuelStack.getItem() == Items.LAVA_BUCKET) {
            // Set flag
            mixin.stackable$consumingLavaBucket = true;
        }
    }

    /**
     * Inject setelah fuel dikonsumsi untuk drop empty bucket ke dunia
     */
    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;decrement(I)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            )
    )
    private static void afterConsumeFuel(
            net.minecraft.world.World world,
            net.minecraft.util.math.BlockPos pos,
            net.minecraft.block.BlockState state,
            AbstractFurnaceBlockEntity blockEntity,
            CallbackInfo ci
    ) {
        LavaBucketFurnaceMixin mixin = (LavaBucketFurnaceMixin)(Object)blockEntity;

        // Cek flag
        if (mixin.stackable$consumingLavaBucket) {
            // Drop empty bucket ke dunia (tidak masuk ke slot furnace)
            if (!world.isClient) {
                stackable$dropEmptyBucket(world, pos);
            }

            // Reset flag
            mixin.stackable$consumingLavaBucket = false;
        }
    }

    /**
     * Helper method untuk drop empty bucket tepat di depan/samping furnace
     */
    @Unique
    private static void stackable$dropEmptyBucket(World world, BlockPos pos) {
        // Buat ItemStack empty bucket
        ItemStack emptyBucket = new ItemStack(Items.BUCKET, 1);

        // Posisi drop: tepat di tengah block furnace, sedikit di atas
        // Ini akan membuat bucket jatuh tepat di posisi furnace
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.2; // Sedikit di atas bottom untuk smooth drop
        double z = pos.getZ() + 0.5;

        // Buat ItemEntity untuk drop bucket
        ItemEntity itemEntity = new ItemEntity(world, x, y, z, emptyBucket);

        // Set velocity SANGAT KECIL atau 0 agar tidak terpental jauh
        // Bucket akan jatuh langsung ke bawah tanpa bergerak horizontal
        itemEntity.setVelocity(0, 0, 0);

        // Set default pickup delay (10 ticks = 0.5 detik)
        itemEntity.setPickupDelay(10);

        // Spawn item entity ke dunia
        world.spawnEntity(itemEntity);
    }
}