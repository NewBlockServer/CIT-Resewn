package top.newblock.citresewn.cit;

import top.newblock.citresewn.config.CITResewnConfig;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Runtime cache for a CIT type to be stored in type implementation specific locations. (usually ducked onto {@link ItemStack}s)
 * @see Single
 * @see MultiList
 */
public abstract class CITCache<T extends CITType> {
    /**
     * Cache refresh staggering offset
     */
    private static byte offset = 0;

    /**
     * Shared empty reference returned when no CIT matches, avoiding per-miss WeakReference allocations.
     */
    private static final WeakReference<?> EMPTY_REF = new WeakReference<>(null);

    @SuppressWarnings("unchecked")
    protected static <T extends CITType> WeakReference<CIT<T>> emptyRef() {
        return (WeakReference<CIT<T>>) EMPTY_REF;
    }

    /**
     * The last time in epoch milliseconds that this cache invalidated its stored CIT.
     */
    public long lastCachedStamp = 0;

    /**
     * The {@link ActiveCITs#getReloadGeneration()} captured when this entry was computed.
     */
    protected int cachedGeneration = -1;

    /**
     * Common implementation of a single CIT per holder({@link ItemStack}) caching.
     */
    public static class Single<T extends CITType> extends CITCache<T> {
        /**
         * A reload-safe reference to the CIT that was last selected for this holder.
         */
        protected WeakReference<CIT<T>> cit = null;

        /**
         * Real time Context -> CIT supplier for this cache for invalidated holders.
         */
        protected final Function<CITContext, CIT<T>> realtime;

        public Single(Function<CITContext, CIT<T>> realtime) {
            this.realtime = realtime;
        }

        /**
         * Retrieves the CIT reference associated with this cache and invalidates it every config-defined interval.
         *
         * @see CITResewnConfig#cache_ms
         * @param context context to check
         * @return reference to the CIT or reference to null if no CIT applied
         */
        public WeakReference<CIT<T>> get(CITContext context) {
            long now = System.currentTimeMillis();
            int cacheMs = CITResewnConfig.INSTANCE.cache_ms;
            int gen = ActiveCITs.getReloadGeneration();

            if (this.cit == null) {
                this.lastCachedStamp = now + cacheMs + (offset += 4);
            } else if (this.cachedGeneration == gen && cacheMs > 0 && now - this.lastCachedStamp < cacheMs) {
                return this.cit;
            }

            CIT<T> result = this.realtime.apply(context);
            this.cit = result == null ? emptyRef() : new WeakReference<>(result);
            this.cachedGeneration = gen;
            this.lastCachedStamp = now;
            return this.cit;
        }

        /**
         * Zero-allocation fast path: avoids constructing {@link CITContext} on cache hits.
         */
        public WeakReference<CIT<T>> get(ItemStack stack, Level world, LivingEntity entity) {
            long now = System.currentTimeMillis();
            int cacheMs = CITResewnConfig.INSTANCE.cache_ms;
            int gen = ActiveCITs.getReloadGeneration();

            if (this.cit != null && this.cachedGeneration == gen && cacheMs > 0 && now - this.lastCachedStamp < cacheMs) {
                return this.cit;
            }

            CIT<T> result = this.realtime.apply(new CITContext(stack, world, entity));
            this.cit = result == null ? emptyRef() : new WeakReference<>(result);
            this.cachedGeneration = gen;
            this.lastCachedStamp = now;
            return this.cit;
        }
    }

    /**
     * Common implementation of multiple CITs per holder({@link ItemStack}) caching.
     */
    public static class MultiList<T extends CITType> extends CITCache<T> {
        /**
         * List of reload-safe references to CITs that were last selected for this holder.
         */
        protected List<WeakReference<CIT<T>>> cit = null;

        /**
         * Real time Context -> CIT list supplier for this cache for invalidated holders.
         */
        protected final Function<CITContext, List<CIT<T>>> realtime;

        public MultiList(Function<CITContext, List<CIT<T>>> realtime) {
            this.realtime = realtime;
        }

        /**
         * Retrieves the CIT references associated with this cache and invalidates them every config-defined interval.
         *
         * @see CITResewnConfig#cache_ms
         * @param context context to check
         * @return list of references to CITs or empty list no CIT applied
         */
        public List<WeakReference<CIT<T>>> get(CITContext context) {
            long now = System.currentTimeMillis();
            int cacheMs = CITResewnConfig.INSTANCE.cache_ms;
            int gen = ActiveCITs.getReloadGeneration();

            if (this.cit == null) {
                this.lastCachedStamp = now + cacheMs + (offset += 4);
            } else if (this.cachedGeneration == gen && cacheMs > 0 && now - this.lastCachedStamp < cacheMs) {
                return this.cit;
            }

            List<CIT<T>> matched = this.realtime.apply(context);
            if (matched.isEmpty()) {
                this.cit = List.of();
            } else {
                List<WeakReference<CIT<T>>> refs = new ArrayList<>(matched.size());
                for (CIT<T> realtimeCIT : matched)
                    refs.add(new WeakReference<>(realtimeCIT));
                this.cit = refs;
            }
            this.cachedGeneration = gen;
            this.lastCachedStamp = now;
            return this.cit;
        }

        /**
         * Zero-allocation fast path: avoids constructing {@link CITContext} on cache hits.
         */
        public List<WeakReference<CIT<T>>> get(ItemStack stack, Level world, LivingEntity entity) {
            long now = System.currentTimeMillis();
            int cacheMs = CITResewnConfig.INSTANCE.cache_ms;
            int gen = ActiveCITs.getReloadGeneration();

            if (this.cit != null && this.cachedGeneration == gen && cacheMs > 0 && now - this.lastCachedStamp < cacheMs) {
                return this.cit;
            }

            List<CIT<T>> matched = this.realtime.apply(new CITContext(stack, world, entity));
            if (matched.isEmpty()) {
                this.cit = List.of();
            } else {
                List<WeakReference<CIT<T>>> refs = new ArrayList<>(matched.size());
                for (CIT<T> realtimeCIT : matched)
                    refs.add(new WeakReference<>(realtimeCIT));
                this.cit = refs;
            }
            this.cachedGeneration = gen;
            this.lastCachedStamp = now;
            return this.cit;
        }
    }
}
