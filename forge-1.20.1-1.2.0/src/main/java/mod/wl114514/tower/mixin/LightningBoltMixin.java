package mod.wl114514.tower.mixin;

import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningBolt.class)
public class LightningBoltMixin {
    @Inject(
            method = "spawnFire",
            at = @At("HEAD"),
            cancellable = true
    )
    public void c(int p_20871_, CallbackInfo ci){
        ci.cancel();
    }
}
