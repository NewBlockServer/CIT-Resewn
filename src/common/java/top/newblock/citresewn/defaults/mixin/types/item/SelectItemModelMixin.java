package top.newblock.citresewn.defaults.mixin.types.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(SelectItemModel.class)
public class SelectItemModelMixin {
    private static final Pattern TOOL_MATERIAL_PREFIX =
            Pattern.compile("^(?i)(Wooden|Stone|Iron|Golden|Gold|Diamond|Netherite|Copper)\\s+");

    private static final ClassValue<Optional<Field>> CASES_FIELD = new ClassValue<>() {
        @Override
        protected Optional<Field> computeValue(Class<?> type) {
            for (Field field : type.getDeclaredFields()) {
                if (!Object2ObjectMap.class.isAssignableFrom(field.getType()))
                    continue;
                field.setAccessible(true);
                return Optional.of(field);
            }
            return Optional.empty();
        }
    };

    @WrapOperation(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/SelectItemModel$ModelSelector;get(Ljava/lang/Object;Lnet/minecraft/client/multiplayer/ClientLevel;)Lnet/minecraft/client/renderer/item/ItemModel;"
            )
    )
    private ItemModel citresewn$fallbackToMaterialStrippedName(SelectItemModel.ModelSelector<Object> selector, Object value, ClientLevel world, Operation<ItemModel> original) {
        ItemModel model = original.call(selector, value, world);
        if (!(value instanceof Component text))
            return model;

        Object2ObjectMap<?, ?> cases = citresewn$getSelectorCases(selector);
        if (cases != null && cases.containsKey(value))
            return model;

        String name = text.getString();
        String stripped = stripToolMaterialPrefix(name);
        if (stripped == null)
            return model;

        Component strippedText = Component.literal(stripped).withStyle(text.getStyle());

        if (cases != null) {
            if (cases.containsKey(strippedText))
                return original.call(selector, strippedText, world);
            return model;
        }

        ItemModel strippedModel = original.call(selector, strippedText, world);
        return strippedModel != null && strippedModel != model ? strippedModel : model;
    }

    private static Object2ObjectMap<?, ?> citresewn$getSelectorCases(Object selector) {
        Optional<Field> field = CASES_FIELD.get(selector.getClass());
        if (field.isEmpty())
            return null;
        try {
            return (Object2ObjectMap<?, ?>) field.get().get(selector);
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    private static String stripToolMaterialPrefix(String name) {
        if (name.isEmpty())
            return null;
        char c = name.charAt(0);
        if (c != 'W' && c != 'w' && c != 'S' && c != 's' && c != 'I' && c != 'i'
                && c != 'G' && c != 'g' && c != 'D' && c != 'd' && c != 'N' && c != 'n'
                && c != 'C' && c != 'c') {
            return null;
        }
        Matcher matcher = TOOL_MATERIAL_PREFIX.matcher(name);
        if (!matcher.find())
            return null;
        return name.substring(matcher.end());
    }
}
