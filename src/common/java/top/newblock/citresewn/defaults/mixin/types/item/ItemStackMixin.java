package top.newblock.citresewn.defaults.mixin.types.item;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import top.newblock.citresewn.cit.CITCache;
import top.newblock.citresewn.defaults.cit.types.TypeItem;

@Mixin(ItemStack.class)
public class ItemStackMixin implements TypeItem.CITCacheItem {
    private CITCache.Single<TypeItem> citresewn$cacheTypeItem;

    @Override
    public CITCache.Single<TypeItem> citresewn$getCacheTypeItem() {
        CITCache.Single<TypeItem> cache = this.citresewn$cacheTypeItem;
        if (cache == null) {
            cache = new TypeItem.ItemCITCache();
            this.citresewn$cacheTypeItem = cache;
        }
        return cache;
    }
}
