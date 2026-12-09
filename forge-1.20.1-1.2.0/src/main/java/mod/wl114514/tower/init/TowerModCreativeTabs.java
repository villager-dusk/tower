package mod.wl114514.tower.init;


import mod.wl114514.tower.main.TowerMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class TowerModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TowerMod.MODID);

    public static final RegistryObject<CreativeModeTab> TUTORIAL_TAB = CREATIVE_MODE_TABS.register("tab_tower",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(TowerModItems.DIAMOND_TOWER_SPAWN_EGG.get()))
                    .title(Component.translatable("itemGroup.tab_tower"))
                    .displayItems((pParameters, pOutput) -> {
                        pOutput.accept(TowerModItems.WOODEN_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.STONE_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.IRON_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.GOLD_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.DIAMOND_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.NETHERITE_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.COPPER_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.FIRE_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.HEAL_TOWER_SPAWN_EGG.get());
                        pOutput.accept(TowerModItems.DIRT_TOWER_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}