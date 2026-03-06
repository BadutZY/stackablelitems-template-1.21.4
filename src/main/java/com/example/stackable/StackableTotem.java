package com.example.stackable;

import com.example.stackable.duck.FurnaceBucketDropper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class StackableTotem implements ModInitializer {
    public static final String MOD_ID = "stackable-totem";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final Map<Item, Integer> STACKABLE_ITEMS = new HashMap<>();

    /**
     * Set berisi semua furnace/smoker/blast furnace yang sedang loaded di server.
     * Diisi oleh ServerBlockEntityEvents.BLOCK_ENTITY_LOAD dan
     * dikosongkan oleh BLOCK_ENTITY_UNLOAD.
     * Menggunakan ConcurrentHashMap karena bisa diakses dari berbagai thread.
     */
    private static final Set<AbstractFurnaceBlockEntity> LOADED_FURNACES =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    static {
        // RANDOM
        STACKABLE_ITEMS.put(Items.TOTEM_OF_UNDYING, 64);
        STACKABLE_ITEMS.put(Items.ENDER_PEARL, 64);
        STACKABLE_ITEMS.put(Items.EGG, 64);
        STACKABLE_ITEMS.put(Items.BLUE_EGG, 64);
        STACKABLE_ITEMS.put(Items.BROWN_EGG, 64);
        STACKABLE_ITEMS.put(Items.SNOWBALL, 64);
        STACKABLE_ITEMS.put(Items.ELYTRA, 16);
        STACKABLE_ITEMS.put(Items.CAKE, 16);

        // MINECART
        STACKABLE_ITEMS.put(Items.MINECART, 16);
        STACKABLE_ITEMS.put(Items.CHEST_MINECART, 16);
        STACKABLE_ITEMS.put(Items.FURNACE_MINECART, 16);
        STACKABLE_ITEMS.put(Items.HOPPER_MINECART, 16);
        STACKABLE_ITEMS.put(Items.TNT_MINECART, 16);
        STACKABLE_ITEMS.put(Items.COMMAND_BLOCK_MINECART, 16);

        // BUCKET
        STACKABLE_ITEMS.put(Items.BUCKET, 64);
        STACKABLE_ITEMS.put(Items.PUFFERFISH_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.AXOLOTL_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.COD_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.SALMON_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.TADPOLE_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.TROPICAL_FISH_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.MILK_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.LAVA_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.WATER_BUCKET, 64);
        STACKABLE_ITEMS.put(Items.POWDER_SNOW_BUCKET, 64);

        //NAUTILUS ARMOR
        STACKABLE_ITEMS.put(Items.IRON_NAUTILUS_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.GOLDEN_NAUTILUS_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.DIAMOND_NAUTILUS_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.COPPER_NAUTILUS_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.NETHERITE_NAUTILUS_ARMOR, 16);

        //HORSE ARMOR
        STACKABLE_ITEMS.put(Items.SADDLE, 16);
        STACKABLE_ITEMS.put(Items.LEATHER_HORSE_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.IRON_HORSE_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.GOLDEN_HORSE_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.DIAMOND_HORSE_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.COPPER_HORSE_ARMOR, 16);
        STACKABLE_ITEMS.put(Items.NETHERITE_HORSE_ARMOR, 16);

        //HARNESS
        STACKABLE_ITEMS.put(Items.WHITE_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.GRAY_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.LIGHT_GRAY_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.BLACK_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.BROWN_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.RED_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.ORANGE_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.YELLOW_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.GREEN_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.LIME_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.CYAN_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.BLUE_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.LIGHT_BLUE_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.MAGENTA_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.PINK_HARNESS, 16);
        STACKABLE_ITEMS.put(Items.PURPLE_HARNESS, 16);

        //BED
        STACKABLE_ITEMS.put(Items.WHITE_BED, 64);
        STACKABLE_ITEMS.put(Items.GRAY_BED, 64);
        STACKABLE_ITEMS.put(Items.LIGHT_GRAY_BED, 64);
        STACKABLE_ITEMS.put(Items.BLACK_BED, 64);
        STACKABLE_ITEMS.put(Items.BROWN_BED, 64);
        STACKABLE_ITEMS.put(Items.RED_BED, 64);
        STACKABLE_ITEMS.put(Items.ORANGE_BED, 64);
        STACKABLE_ITEMS.put(Items.YELLOW_BED, 64);
        STACKABLE_ITEMS.put(Items.GREEN_BED, 64);
        STACKABLE_ITEMS.put(Items.LIME_BED, 64);
        STACKABLE_ITEMS.put(Items.CYAN_BED, 64);
        STACKABLE_ITEMS.put(Items.BLUE_BED, 64);
        STACKABLE_ITEMS.put(Items.LIGHT_BLUE_BED, 64);
        STACKABLE_ITEMS.put(Items.MAGENTA_BED, 64);
        STACKABLE_ITEMS.put(Items.PINK_BED, 64);
        STACKABLE_ITEMS.put(Items.PURPLE_BED, 64);

        //BANNER
        STACKABLE_ITEMS.put(Items.WHITE_BANNER, 64);
        STACKABLE_ITEMS.put(Items.GRAY_BANNER, 64);
        STACKABLE_ITEMS.put(Items.LIGHT_GRAY_BANNER, 64);
        STACKABLE_ITEMS.put(Items.BLACK_BANNER, 64);
        STACKABLE_ITEMS.put(Items.BROWN_BANNER, 64);
        STACKABLE_ITEMS.put(Items.RED_BANNER, 64);
        STACKABLE_ITEMS.put(Items.ORANGE_BANNER, 64);
        STACKABLE_ITEMS.put(Items.YELLOW_BANNER, 64);
        STACKABLE_ITEMS.put(Items.GREEN_BANNER, 64);
        STACKABLE_ITEMS.put(Items.LIME_BANNER, 64);
        STACKABLE_ITEMS.put(Items.CYAN_BANNER, 64);
        STACKABLE_ITEMS.put(Items.BLUE_BANNER, 64);
        STACKABLE_ITEMS.put(Items.LIGHT_BLUE_BANNER, 64);
        STACKABLE_ITEMS.put(Items.MAGENTA_BANNER, 64);
        STACKABLE_ITEMS.put(Items.PINK_BANNER, 64);
        STACKABLE_ITEMS.put(Items.PURPLE_BANNER, 64);

        //BOAT
        STACKABLE_ITEMS.put(Items.OAK_BOAT, 16);
        STACKABLE_ITEMS.put(Items.SPRUCE_BOAT, 16);
        STACKABLE_ITEMS.put(Items.BIRCH_BOAT, 16);
        STACKABLE_ITEMS.put(Items.JUNGLE_BOAT, 16);
        STACKABLE_ITEMS.put(Items.ACACIA_BOAT, 16);
        STACKABLE_ITEMS.put(Items.DARK_OAK_BOAT, 16);
        STACKABLE_ITEMS.put(Items.MANGROVE_BOAT, 16);
        STACKABLE_ITEMS.put(Items.CHERRY_BOAT, 16);
        STACKABLE_ITEMS.put(Items.PALE_OAK_BOAT, 16);
        STACKABLE_ITEMS.put(Items.BAMBOO_RAFT, 16);

        STACKABLE_ITEMS.put(Items.OAK_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.SPRUCE_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.BIRCH_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.JUNGLE_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.ACACIA_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.DARK_OAK_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.MANGROVE_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.CHERRY_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.PALE_OAK_CHEST_BOAT, 16);
        STACKABLE_ITEMS.put(Items.BAMBOO_CHEST_RAFT, 16);

        //POTION
        STACKABLE_ITEMS.put(Items.POTION, 64);
        STACKABLE_ITEMS.put(Items.LINGERING_POTION, 64);
        STACKABLE_ITEMS.put(Items.SPLASH_POTION, 64);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Stackable Items mod...");

        modifyItemsMaxCount();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            modifyItemsMaxCount();
        });

        // ── Track furnace load/unload ──────────────────────────────────────
        // Fabric API memanggil event ini saat chunk dimuat/diunload,
        // sehingga LOADED_FURNACES selalu berisi furnace yang aktif saja.
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, world) -> {
            if (be instanceof AbstractFurnaceBlockEntity furnace) {
                LOADED_FURNACES.add(furnace);
            }
        });

        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, world) -> {
            if (be instanceof AbstractFurnaceBlockEntity) {
                LOADED_FURNACES.remove(be);
            }
        });

        // ── Lava bucket fix ────────────────────────────────────────────────
        // START_WORLD_TICK: snapshot count SEBELUM vanilla tick furnace
        ServerTickEvents.START_WORLD_TICK.register(world -> {
            for (AbstractFurnaceBlockEntity furnace : LOADED_FURNACES) {
                // Pastikan furnace ada di world yang sedang di-tick
                if (furnace.getWorld() != world) continue;
                ((FurnaceBucketDropper) furnace).stackable$takeLavaCountSnapshot();
            }
        });

        // END_WORLD_TICK: bandingkan count SETELAH vanilla tick furnace
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (AbstractFurnaceBlockEntity furnace : LOADED_FURNACES) {
                if (furnace.getWorld() != world) continue;

                FurnaceBucketDropper dropper = (FurnaceBucketDropper) furnace;
                int snapshotCount = dropper.stackable$getLavaCountSnapshot();

                // Tidak ada lava bucket sebelumnya — skip
                if (snapshotCount == 0) continue;

                // Count lava bucket sekarang di slot fuel
                ItemStack fuelSlot = furnace.getStack(1);
                int currentCount = (!fuelSlot.isEmpty() && fuelSlot.getItem() == Items.LAVA_BUCKET)
                        ? fuelSlot.getCount()
                        : 0;

                // Drop bucket kosong jika:
                // - snapshotCount > 1: jika = 1, vanilla sudah handle remainder sendiri
                // - currentCount < snapshotCount: count berkurang = fuel dikonsumsi tick ini
                if (snapshotCount > 1 && currentCount < snapshotCount) {
                    BlockPos pos = furnace.getPos();
                    double x = pos.getX() + 0.5;
                    double y = pos.getY() + 0.2;
                    double z = pos.getZ() + 0.5;

                    ItemStack emptyBucket = new ItemStack(Items.BUCKET, 1);
                    ItemEntity itemEntity = new ItemEntity(world, x, y, z, emptyBucket);
                    itemEntity.setVelocity(0, 0, 0);
                    itemEntity.setPickupDelay(10);
                    world.spawnEntity(itemEntity);
                }
            }
        });

        LOGGER.info("Stackable Items mod initialized! Modified {} items.", STACKABLE_ITEMS.size());
    }

    public static Map<Item, Integer> getStackableItems() {
        return STACKABLE_ITEMS;
    }

    public static void addStackableItem(Item item, int maxCount) {
        STACKABLE_ITEMS.put(item, maxCount);
        modifyItemMaxCount(item, maxCount);
    }

    private void modifyItemsMaxCount() {
        for (Map.Entry<Item, Integer> entry : STACKABLE_ITEMS.entrySet()) {
            modifyItemMaxCount(entry.getKey(), entry.getValue());
        }
    }

    private static void modifyItemMaxCount(Item item, int newMaxCount) {
        try {
            Field maxCountField = Item.class.getDeclaredField("maxCount");
            maxCountField.setAccessible(true);
            maxCountField.setInt(item, newMaxCount);
            LOGGER.info("Successfully modified {} max count to {} via reflection",
                    item.toString(), newMaxCount);
        } catch (NoSuchFieldException e) {
            try {
                Field[] fields = Item.class.getDeclaredFields();
                for (Field field : fields) {
                    if (field.getType() == int.class) {
                        field.setAccessible(true);
                        int value = field.getInt(item);
                        if (value == 1 || value == 16 || value == 64) {
                            field.setInt(item, newMaxCount);
                            LOGGER.info("Successfully modified {} max count to {} via field: {}",
                                    item.toString(), newMaxCount, field.getName());
                            break;
                        }
                    }
                }
            } catch (Exception e2) {
                LOGGER.error("Failed to modify {} max count", item.toString(), e2);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to modify {} max count", item.toString(), e);
        }
    }
}