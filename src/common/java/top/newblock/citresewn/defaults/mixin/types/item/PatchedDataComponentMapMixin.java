package top.newblock.citresewn.defaults.mixin.types.item;

import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.newblock.citresewn.defaults.common.CITComponentVersion;

@Mixin(PatchedDataComponentMap.class)
public class PatchedDataComponentMapMixin implements CITComponentVersion {
    @Unique
    private int citresewn$version;

    @Inject(method = "ensureMapOwnership", at = @At("HEAD"))
    private void citresewn$bumpVersion(CallbackInfo ci) {
        this.citresewn$version++;
    }

    @Override
    public int citresewn$getVersion() {
        return this.citresewn$version;
    }
}
