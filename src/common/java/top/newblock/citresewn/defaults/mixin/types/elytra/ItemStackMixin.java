package top.newblock.citresewn.defaults.mixin.types.elytra;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import top.newblock.citresewn.cit.CITCache;
import top.newblock.citresewn.defaults.cit.types.TypeElytra;

@Mixin(ItemStack.class)
public class ItemStackMixin implements TypeElytra.CITCacheElytra {
    private CITCache.Single<TypeElytra> citresewn$cacheTypeElytra;

    @Override
    public CITCache.Single<TypeElytra> citresewn$getCacheTypeElytra() {
        CITCache.Single<TypeElytra> cache = this.citresewn$cacheTypeElytra;
        if (cache == null) {
            cache = new TypeElytra.ElytraCITCache();
            this.citresewn$cacheTypeElytra = cache;
        }
        return cache;
    }
}
