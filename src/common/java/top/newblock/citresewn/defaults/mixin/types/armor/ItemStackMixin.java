package top.newblock.citresewn.defaults.mixin.types.armor;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import top.newblock.citresewn.cit.CITCache;
import top.newblock.citresewn.defaults.cit.types.TypeArmor;

@Mixin(ItemStack.class)
public class ItemStackMixin implements TypeArmor.CITCacheArmor {
    private CITCache.Single<TypeArmor> citresewn$cacheTypeArmor;

    @Override
    public CITCache.Single<TypeArmor> citresewn$getCacheTypeArmor() {
        CITCache.Single<TypeArmor> cache = this.citresewn$cacheTypeArmor;
        if (cache == null) {
            cache = new CITCache.Single<>(TypeArmor.REALTIME_SUPPLIER);
            this.citresewn$cacheTypeArmor = cache;
        }
        return cache;
    }
}
