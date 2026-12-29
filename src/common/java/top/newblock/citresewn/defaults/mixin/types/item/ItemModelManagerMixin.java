package top.newblock.citresewn.defaults.mixin.types.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.newblock.citresewn.cit.CIT;
import top.newblock.citresewn.defaults.cit.types.TypeEnchantment;
import top.newblock.citresewn.defaults.cit.types.TypeItem;

import java.lang.reflect.Method;
import java.util.List;

import static top.newblock.citresewn.defaults.cit.types.TypeItem.CONTAINER;

@Mixin(value = ItemModelResolver.class, priority = 900)
public abstract class ItemModelManagerMixin {
    private static boolean citresewn$checkedCatharsisFallthrough;
    private static Method citresewn$catharsisCanFallthrough;

    @Inject(method = "appendItemLayers", at = @At("HEAD"))
    private void citresewn$update(ItemStackRenderState renderState, ItemStack stack, ItemDisplayContext displayContext, Level world, ItemOwner heldItemContext, int seed, CallbackInfo ci) {
        TypeEnchantment.CITEnchantmentRenderState enchantmentState = (TypeEnchantment.CITEnchantmentRenderState) renderState;
        if (TypeEnchantment.CONTAINER.active()) {
            LivingEntity entity = heldItemContext == null ? null : heldItemContext.asLivingEntity();
            enchantmentState.citresewn$setTypeEnchantments(TypeEnchantment.CONTAINER.getCITs(stack, world, entity));
        } else if (!enchantmentState.citresewn$getTypeEnchantments().isEmpty()) {
            enchantmentState.citresewn$setTypeEnchantments(List.of());
        }
    }

    @ModifyExpressionValue(
            method = "appendItemLayers",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
    )
    private Object citresewn$useCITItemModel(Object original, @Local(argsOnly = true) ItemStackRenderState renderState, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) Level world, @Local(argsOnly = true) ItemOwner heldItemContext) {
        if (!CONTAINER.active() || !citresewn$canFallthrough(renderState))
            return original;

        return citresewn$getItemModelId(original, stack, world, heldItemContext);
    }

    @ModifyExpressionValue(
            method = "shouldPlaySwapAnimation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
    )
    private Object citresewn$useCITItemModelForHandAnimation(Object original, @Local(argsOnly = true) ItemStack stack) {
        return citresewn$getItemModelId(original, stack, null, null);
    }

    @ModifyExpressionValue(
            method = "swapAnimationScale",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
    )
    private Object citresewn$useCITItemModelForSwapAnimationScale(Object original, @Local(argsOnly = true) ItemStack stack) {
        return citresewn$getItemModelId(original, stack, null, null);
    }

    private Object citresewn$getItemModelId(Object original, ItemStack stack, Level world, ItemOwner heldItemContext) {
        if (!CONTAINER.active() || !(original instanceof Identifier originalId) || !CONTAINER.hasItem(stack.getItem()) || !citresewn$canReplaceItemModel(originalId, stack))
            return original;

        LivingEntity entity = heldItemContext == null ? null : heldItemContext.asLivingEntity();
        CIT<TypeItem> cit = CONTAINER.getCIT(stack, world, entity);
        if (cit != null) {
            Identifier generatedId = cit.type.getGeneratedItemModelId(stack, entity);
            if (generatedId != null)
                return generatedId;
        }

        return original;
    }

    private static boolean citresewn$canReplaceItemModel(Identifier originalId, ItemStack stack) {
        Identifier stackModelId = stack.get(DataComponents.ITEM_MODEL);
        if (!originalId.equals(stackModelId))
            return false;

        Identifier defaultModelId = stack.getItem().components().get(DataComponents.ITEM_MODEL);
        return originalId.equals(defaultModelId);
    }

    private static boolean citresewn$canFallthrough(Object renderState) {
        if (renderState == null)
            return true;

        try {
            Method method = citresewn$catharsisFallthroughMethod(renderState);
            if (method == null)
                return true;

            Object result = method.invoke(renderState);
            return !(result instanceof Boolean value) || value;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return true;
        }
    }

    private static Method citresewn$catharsisFallthroughMethod(Object renderState) {
        if (!citresewn$checkedCatharsisFallthrough) {
            citresewn$checkedCatharsisFallthrough = true;
            try {
                citresewn$catharsisCanFallthrough = renderState.getClass().getMethod("catharsis$canFallthrough");
            } catch (ReflectiveOperationException | LinkageError ignored) {
                citresewn$catharsisCanFallthrough = null;
            }
        }

        return citresewn$catharsisCanFallthrough;
    }
}
