package top.newblock.citresewn.cit;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * Holds momentary information to be used for CITs' condition matching and type effects.
 */
public class CITContext {
    /**
     * The main item stack to check for the CIT.
     */
    public final ItemStack stack;

    /**
     * The item's containing world(defaults to {@link Minecraft#level} if null)
     */
    public final Level world;

    /**
     * The item's associated living entity if present. (null if not relevant)
     */
    public final LivingEntity entity;

    /**
     * Cached enchantment map from {@link #stack}.
     * @see #enchantments()
     */
    private Map<Identifier, Integer> enchantments = null;

    /**
     * Lazy per-context cache of serialized component NBT tags to avoid re-encoding the same
     * component across multiple CIT rules tested for the same stack.
     */
    private Map<DataComponentType<?>, Tag> componentNbtCache = null;

    public CITContext(ItemStack stack, Level world, LivingEntity entity) {
        this.stack = stack;
        this.world = world == null ? Minecraft.getInstance().level : world;
        this.entity = entity;
    }

    @SuppressWarnings("unchecked")
    public Tag getComponentNbt(DataComponentType<?> componentType, Object componentValue) {
        if (this.componentNbtCache != null && this.componentNbtCache.containsKey(componentType)) {
            return this.componentNbtCache.get(componentType);
        }

        Tag tag;
        if (componentValue instanceof CustomData customData) {
            tag = customData.copyTag();
        } else if (this.world != null) {
            tag = ((DataComponentType<Object>) componentType).codec()
                    .encodeStart(this.world.registryAccess().createSerializationContext(NbtOps.INSTANCE), componentValue)
                    .getOrThrow();
        } else {
            tag = null;
        }

        if (this.componentNbtCache == null) {
            this.componentNbtCache = new IdentityHashMap<>(4);
        }
        this.componentNbtCache.put(componentType, tag);
        return tag;
    }

    /**
     * @see #enchantments
     * @return a map of this context item's enchantments
     */
    public Map<Identifier, Integer> enchantments() {
        if (this.enchantments == null) {
            this.enchantments = new LinkedHashMap<>();
            for (Map.Entry<Holder<Enchantment>, Integer> entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet())
                this.enchantments.put(entry.getKey().unwrapKey().map(ResourceKey::identifier).orElseGet(() -> Identifier.parse("unregistered")), entry.getValue());

        }
        return this.enchantments;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof CITContext that &&
                Objects.equals(this.stack, that.stack) &&
                Objects.equals(this.world, that.world) &&
                Objects.equals(this.entity, that.entity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stack, world, entity);
    }
}
