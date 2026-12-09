package mod.wl114514.tower.init;

import mod.wl114514.tower.main.TowerMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TowerModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, TowerMod.MODID);
    public static final RegistryObject<Item> WOODEN_TOWER_SPAWN_EGG = REGISTRY.register("wooden_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.WOODEN_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> STONE_TOWER_SPAWN_EGG = REGISTRY.register("stone_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.STONE_TOWER,
                    -1,
                    -14,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> IRON_TOWER_SPAWN_EGG = REGISTRY.register("iron_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.IRON_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> GOLD_TOWER_SPAWN_EGG = REGISTRY.register("gold_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.GOLD_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> DIAMOND_TOWER_SPAWN_EGG = REGISTRY.register("diamond_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.DIAMOND_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> NETHERITE_TOWER_SPAWN_EGG = REGISTRY.register("netherite_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.NETHERITE_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> COPPER_TOWER_SPAWN_EGG = REGISTRY.register("copper_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.COPPER_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> FIRE_TOWER_SPAWN_EGG = REGISTRY.register("fire_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.FIRE_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> HEAL_TOWER_SPAWN_EGG = REGISTRY.register("heal_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.HEAL_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> DIRT_TOWER_SPAWN_EGG = REGISTRY.register("dirt_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.DIRT_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> MORTAR_SPAWN_EGG = REGISTRY.register("mortar_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.MORTAR,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> BOOMERANG_TOWER_SPAWN_EGG = REGISTRY.register("boomerang_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.BOOMERANG_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    public static final RegistryObject<Item> VULCAN_TOWER_SPAWN_EGG = REGISTRY.register("vulcan_tower_spawn_egg",
            () -> new ForgeSpawnEggItem(TowerModEntities.VULCAN_TOWER,
                    -1,
                    -1,
                    new Item.Properties().tab(TowerModTabs.TAB_TOWER)
            )
    );

    private static RegistryObject<Item> block (RegistryObject<Block> block, CreativeModeTab tab) {
        return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().tab(tab)));
    }
}
