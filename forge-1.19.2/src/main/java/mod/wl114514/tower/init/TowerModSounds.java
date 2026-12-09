package mod.wl114514.tower.init;

import mod.wl114514.tower.main.TowerMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TowerModSounds {
    public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TowerMod.MODID);
    public static final RegistryObject<SoundEvent> MORTAR_FIRE = REGISTRY.register("mortar_fire", () -> new SoundEvent(new ResourceLocation("tower", "mortar_fire")));
    public static final RegistryObject<SoundEvent> VULCAN = REGISTRY.register("vulcan", () -> new SoundEvent(new ResourceLocation("tower", "vulcan")));
}
