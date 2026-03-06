package com.example.stackable.duck;

/**
 * Duck typing interface untuk AbstractFurnaceBlockEntity.
 * Dipasang oleh LavaBucketFurnaceMixin.
 * Berada di package duck (bukan mixin.*) agar tidak di-claim Mixin processor.
 */
public interface FurnaceBucketDropper {
    boolean stackable$shouldDropBucket();
    void stackable$setShouldDropBucket(boolean value);
    int stackable$getLavaCountSnapshot();
    void stackable$takeLavaCountSnapshot();
}