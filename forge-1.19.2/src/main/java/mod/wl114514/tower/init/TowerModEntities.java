package mod.wl114514.tower.init;

import mod.wl114514.tower.entity.arrow.*;
import mod.wl114514.tower.entity.bomb.MortarBombEntity;
import mod.wl114514.tower.entity.boomerang.BoomerangEntity;
import mod.wl114514.tower.entity.tower.bufftower.HealTowerEntity;
import mod.wl114514.tower.entity.tower.mortar.MortarEntity;
import mod.wl114514.tower.entity.tower.tower.*;
import mod.wl114514.tower.entity.tower.vulcan.VulcanTowerEntity;
import mod.wl114514.tower.entity.vulcan_ammo.VulcanAmmoEntity;
import mod.wl114514.tower.main.TowerMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class TowerModEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TowerMod.MODID);
	public static final RegistryObject<EntityType<StoneTowerEntity>> STONE_TOWER = register("stone_tower", EntityType.Builder.<StoneTowerEntity>of(StoneTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(StoneTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<WoodenTowerEntity>> WOODEN_TOWER = register("wooden_tower", EntityType.Builder.<WoodenTowerEntity>of(WoodenTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(WoodenTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<IronTowerEntity>> IRON_TOWER = register("iron_tower", EntityType.Builder.<IronTowerEntity>of(IronTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(IronTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<GoldTowerEntity>> GOLD_TOWER = register("gold_tower", EntityType.Builder.<GoldTowerEntity>of(GoldTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(GoldTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<DiamondTowerEntity>> DIAMOND_TOWER = register("diamond_tower", EntityType.Builder.<DiamondTowerEntity>of(DiamondTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(DiamondTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<NetheriteTowerEntity>> NETHERITE_TOWER = register("netherite_tower", EntityType.Builder.<NetheriteTowerEntity>of(NetheriteTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(NetheriteTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType< CopperTowerEntity>> COPPER_TOWER = register("copper_tower", EntityType.Builder.<CopperTowerEntity>of(CopperTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(CopperTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<FireTowerEntity>> FIRE_TOWER = register("fire_tower", EntityType.Builder.<FireTowerEntity>of(FireTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(FireTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<HealTowerEntity>> HEAL_TOWER = register("heal_tower", EntityType.Builder.<HealTowerEntity>of(HealTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(HealTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<DirtTowerEntity>> DIRT_TOWER = register("dirt_tower", EntityType.Builder.<DirtTowerEntity>of(DirtTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(DirtTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<MortarEntity>> MORTAR = register("mortar", EntityType.Builder.<MortarEntity>of(MortarEntity::new, MobCategory.CREATURE).setCustomClientFactory(MortarEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(1.0f, 2.6f));

	public static final RegistryObject<EntityType<BoomerangTowerEntity>> BOOMERANG_TOWER = register("boomerang_tower", EntityType.Builder.<BoomerangTowerEntity>of(BoomerangTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(BoomerangTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.85f, 2.4f));

	public static final RegistryObject<EntityType<VulcanTowerEntity>> VULCAN_TOWER = register("vulcan_tower", EntityType.Builder.<VulcanTowerEntity>of(VulcanTowerEntity::new, MobCategory.CREATURE).setCustomClientFactory(VulcanTowerEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(2.5f, 2.4f));

	/*-----------------*/

	public static final RegistryObject<EntityType<StoneArrowEntity>> STONE_ARROW = register("stone_arrow", EntityType.Builder.<StoneArrowEntity>of(StoneArrowEntity::new, MobCategory.MISC).setCustomClientFactory(StoneArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<IronArrowEntity>> IRON_ARROW = register("iron_arrow", EntityType.Builder.<IronArrowEntity>of(IronArrowEntity::new, MobCategory.MISC).setCustomClientFactory(IronArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<GoldArrowEntity>> GOLD_ARROW = register("gold_arrow", EntityType.Builder.<GoldArrowEntity>of(GoldArrowEntity::new, MobCategory.MISC).setCustomClientFactory(GoldArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<DiamondArrowEntity>> DIAMOND_ARROW = register("diamond_arrow", EntityType.Builder.<DiamondArrowEntity>of(DiamondArrowEntity::new, MobCategory.MISC).setCustomClientFactory(DiamondArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<NetheriteArrowEntity>> NETHERITE_ARROW = register("netherite_arrow", EntityType.Builder.<NetheriteArrowEntity>of(NetheriteArrowEntity::new, MobCategory.MISC).setCustomClientFactory(NetheriteArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<CopperArrowEntity>> COPPER_ARROW = register("copper_arrow", EntityType.Builder.<CopperArrowEntity>of(CopperArrowEntity::new, MobCategory.MISC).setCustomClientFactory(CopperArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<DirtArrowEntity>> DIRT_ARROW = register("dirt_arrow", EntityType.Builder.<DirtArrowEntity>of(DirtArrowEntity::new, MobCategory.MISC).setCustomClientFactory(DirtArrowEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	public static final RegistryObject<EntityType<MortarBombEntity>> MORTAR_BOMB = REGISTRY.register("mortar_bomb", () -> EntityType.Builder.<MortarBombEntity>of(MortarBombEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(20).updateInterval(10).build("mortar_bomb"));

	public static final RegistryObject<EntityType<BoomerangEntity>> BOOMERANG = REGISTRY.register("boomerang_entity", () -> EntityType.Builder.<BoomerangEntity>of(BoomerangEntity::new, MobCategory.MISC).sized(1F, 0.5F).clientTrackingRange(4).updateInterval(10).build("boomerang_entity"));

	public static final RegistryObject<EntityType<VulcanAmmoEntity>> VULCAN_AMMO = register("vulcan_ammo", EntityType.Builder.<VulcanAmmoEntity>of(VulcanAmmoEntity::new, MobCategory.MISC).setCustomClientFactory(VulcanAmmoEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(20).setUpdateInterval(10).sized(0.5f, 0.5f));

	/*-----------------*/

	private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			//JshamanEntity.init();
		});
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(STONE_TOWER.get(), StoneTowerEntity.createAttributes().build());
		event.put(WOODEN_TOWER.get(), WoodenTowerEntity.createAttributes().build());
		event.put(IRON_TOWER.get(), IronTowerEntity.createAttributes().build());
		event.put(GOLD_TOWER.get(), GoldTowerEntity.createAttributes().build());
		event.put(DIAMOND_TOWER.get(), DiamondTowerEntity.createAttributes().build());
		event.put(NETHERITE_TOWER.get(), NetheriteTowerEntity.createAttributes().build());
		event.put(COPPER_TOWER.get(), CopperTowerEntity.createAttributes().build());
		event.put(FIRE_TOWER.get(), FireTowerEntity.createAttributes().build());
		event.put(HEAL_TOWER.get(), HealTowerEntity.createAttributes().build());
		event.put(DIRT_TOWER.get(), DirtTowerEntity.createAttributes().build());
		event.put(MORTAR.get(), MortarEntity.createAttributes().build());
		event.put(BOOMERANG_TOWER.get(), BoomerangTowerEntity.createAttributes().build());
		event.put(VULCAN_TOWER.get(), VulcanTowerEntity.createAttributes().build());
	}
}
