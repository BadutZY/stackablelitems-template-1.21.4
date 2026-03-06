package com.example.stackable.mixin;

import com.example.stackable.duck.FurnaceBucketDropper;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Mixin ke AbstractFurnaceBlockEntity.
 * Hanya menyimpan state dan mengimplementasi FurnaceBucketDropper.
 * Tidak ada @Inject di sini — deteksi dilakukan via ServerTickEvents di StackableTotem.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class LavaBucketFurnaceMixin implements FurnaceBucketDropper {

    @Shadow
    protected DefaultedList<ItemStack> inventory;

    /** Snapshot count lava bucket di slot fuel dari awal tick sebelumnya */
    @Unique
    private int stackable$lavaCountSnapshot = 0;

    /** Flag: perlu drop bucket kosong sekarang */
    @Unique
    private boolean stackable$shouldDropBucket = false;

    @Override
    public boolean stackable$shouldDropBucket() {
        return this.stackable$shouldDropBucket;
    }

    @Override
    public void stackable$setShouldDropBucket(boolean value) {
        this.stackable$shouldDropBucket = value;
    }

    @Override
    public int stackable$getLavaCountSnapshot() {
        return this.stackable$lavaCountSnapshot;
    }

    /**
     * Ambil snapshot count lava bucket saat ini di slot fuel.
     * Dipanggil di awal setiap tick oleh ServerTickEvents.
     */
    @Override
    public void stackable$takeLavaCountSnapshot() {
        ItemStack fuelSlot = this.inventory.get(1);
        if (!fuelSlot.isEmpty() && fuelSlot.getItem() == Items.LAVA_BUCKET) {
            this.stackable$lavaCountSnapshot = fuelSlot.getCount();
        } else {
            this.stackable$lavaCountSnapshot = 0;
        }
    }
}