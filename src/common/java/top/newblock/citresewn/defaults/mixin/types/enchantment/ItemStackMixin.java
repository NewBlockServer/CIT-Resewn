package top.newblock.citresewn.defaults.mixin.types.enchantment;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import top.newblock.citresewn.cit.CITCache;
import top.newblock.citresewn.defaults.cit.types.TypeEnchantment;

@Mixin(ItemStack.class)
public class ItemStackMixin implements TypeEnchantment.CITCacheEnchantment {
    private CITCache.MultiList<TypeEnchantment> citresewn$cacheTypeEnchantment;

    @Override
    public CITCache.MultiList<TypeEnchantment> citresewn$getCacheTypeEnchantment() {
        CITCache.MultiList<TypeEnchantment> cache = this.citresewn$cacheTypeEnchantment;
        if (cache == null) {
            cache = new CITCache.MultiList<>(TypeEnchantment.REALTIME_SUPPLIER);
            this.citresewn$cacheTypeEnchantment = cache;
        }
        return cache;
    }
}
