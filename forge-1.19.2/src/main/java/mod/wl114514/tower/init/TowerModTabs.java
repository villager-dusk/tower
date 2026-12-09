

package mod.wl114514.tower.init;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class TowerModTabs {
	public static CreativeModeTab TAB_TOWER;

	public static void load() {
		TAB_TOWER = new CreativeModeTab("tab_tower") {
			@Override
			public ItemStack makeIcon() {
				return new ItemStack(TowerModItems.DIAMOND_TOWER_SPAWN_EGG.get());
			}

			@Override
			public boolean hasSearchBar() {
				return true;
			}
		}.setBackgroundSuffix("item_search.png");
	}
}
