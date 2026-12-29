package top.newblock.citresewn.defaults.cit.types;

import top.newblock.citresewn.fletchingtable.api.Entrypoint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import top.newblock.citresewn.api.CITGlobalProperties;
import top.newblock.citresewn.api.CITTypeContainer;
import top.newblock.citresewn.cit.CIT;
import top.newblock.citresewn.cit.CITCache;
import top.newblock.citresewn.cit.CITCondition;
import top.newblock.citresewn.cit.CITParsingException;
import top.newblock.citresewn.cit.CITContext;
import top.newblock.citresewn.cit.CITType;
import top.newblock.citresewn.config.CITResewnConfig;
import top.newblock.citresewn.defaults.mixin.types.enchantment.RenderLayerInvoker;
import top.newblock.citresewn.pack.format.PropertyGroup;
import top.newblock.citresewn.pack.format.PropertyKey;
import top.newblock.citresewn.pack.format.PropertyValue;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class TypeEnchantment extends CITType {
    @Entrypoint(CITGlobalProperties.ENTRYPOINT)
    @Entrypoint(CITTypeContainer.ENTRYPOINT)
    public static final Container CONTAINER = new Container();

    public static final Function<CITContext, List<CIT<TypeEnchantment>>> REALTIME_SUPPLIER = CONTAINER::getRealTimeCITs;

    public Identifier texture;
    public int layer = 0;
    public boolean useGlint = false;
    public float speed = 1.0f;
    public float rotation = 10.0f;
    public float duration = 1.0f;

    private RenderType itemGlintLayer;
    private RenderType itemGlintTranslucentLayer;
    private RenderType armorGlintLayer;
    private TextureTransform itemTextureTransform;
    private TextureTransform armorTextureTransform;

    @Override
    public Set<PropertyKey> typeProperties() {
        return Set.of(
                PropertyKey.of("texture"),
                PropertyKey.of("layer"),
                PropertyKey.of("speed"),
                PropertyKey.of("rotation"),
                PropertyKey.of("duration"),
                PropertyKey.of("r"),
                PropertyKey.of("g"),
                PropertyKey.of("b"),
                PropertyKey.of("a"),
                PropertyKey.of("useGlint"),
                PropertyKey.of("blur"),
                PropertyKey.of("blend"));
    }

    @Override
    public void load(List<CITCondition> conditions, PropertyGroup properties, ResourceManager resourceManager) throws CITParsingException {
        PropertyValue texture = properties.getLastWithoutMetadata("citresewn", "texture");
        this.texture = resolveAsset(properties.identifier, texture, "textures", ".png", resourceManager);
        if (this.texture == null)
            throw texture == null ? new CITParsingException("No texture specified", properties, -1) : new CITParsingException("Could not resolve texture", properties, texture.position());

        PropertyValue layer = properties.getLastWithoutMetadata("citresewn", "layer");
        if (layer != null)
            try {
                this.layer = Integer.parseInt(layer.value());
            } catch (NumberFormatException e) {
                throw new CITParsingException("Could not parse layer", properties, layer.position());
            }

        PropertyValue useGlint = properties.getLastWithoutMetadata("citresewn", "useGlint");
        if (useGlint != null)
            this.useGlint = Boolean.parseBoolean(useGlint.value());

        PropertyValue speed = properties.getLastWithoutMetadata("citresewn", "speed");
        if (speed != null)
            try {
                this.speed = Float.parseFloat(speed.value());
            } catch (NumberFormatException e) {
                throw new CITParsingException("Could not parse speed", properties, speed.position());
            }

        PropertyValue rotation = properties.getLastWithoutMetadata("citresewn", "rotation");
        if (rotation != null)
            try {
                this.rotation = Float.parseFloat(rotation.value());
            } catch (NumberFormatException e) {
                throw new CITParsingException("Could not parse rotation", properties, rotation.position());
            }

        PropertyValue duration = properties.getLastWithoutMetadata("citresewn", "duration");
        if (duration != null)
            try {
                this.duration = Float.parseFloat(duration.value());
            } catch (NumberFormatException e) {
                throw new CITParsingException("Could not parse duration", properties, duration.position());
            }
        if (this.duration <= 0.0f)
            throw new CITParsingException("Duration must be greater than 0", properties, duration == null ? -1 : duration.position());

        warnIfPresent(properties, "blur", "blur is not ported to 1.21.11 yet");
        warnIfPresent(properties, "blend", "blend is not ported to 1.21.11 yet");
        warnIfPresent(properties, "r", "custom glint colors are not ported to 1.21.11 yet");
        warnIfPresent(properties, "g", "custom glint colors are not ported to 1.21.11 yet");
        warnIfPresent(properties, "b", "custom glint colors are not ported to 1.21.11 yet");
        warnIfPresent(properties, "a", "custom glint colors are not ported to 1.21.11 yet");
    }

    public RenderType getItemGlintLayer(boolean translucent) {
        if (translucent) {
            if (this.itemGlintTranslucentLayer == null)
                this.itemGlintTranslucentLayer = createItemGlintLayer("glint_translucent");
            return this.itemGlintTranslucentLayer;
        }

        if (this.itemGlintLayer == null)
            this.itemGlintLayer = createItemGlintLayer("glint");
        return this.itemGlintLayer;
    }

    public RenderType getArmorGlintLayer() {
        if (this.armorGlintLayer == null) {
            RenderSetup.RenderSetupBuilder builder = RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
                    .withTexture("Sampler0", this.texture)
                    .setTextureTransform(getArmorTextureTransform())
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .withForcedSolidModelPhase();
            this.armorGlintLayer = RenderLayerInvoker.citresewn$of("citresewn_armor_glint_" + this.texture, builder.createRenderSetup());
        }

        return this.armorGlintLayer;
    }

    /**
     * 26.3 removed {@code OutputTarget} along with the whole separate-render-target mechanism
     * (there is no {@code LevelRenderer.itemEntityTarget()} any more), so the old
     * "glint" / "glint_translucent" split no longer selects different pipelines. Both variants
     * are now the GLINT pipeline over the custom texture; they are kept as separate cached
     * types only to preserve their distinct names.
     * <p>
     * 26.4 replaced {@code RenderSetup.builder(RenderPipeline)} with an OitStage-aware
     * pipeline provider and added {@code nonOitBuilder(RenderPipeline)}. The custom glint layer
     * uses {@code nonOitBuilder(RenderPipelines.GLINT)} so it is never routed to an OIT stage,
     * which would throw for a render type that has no OIT pipeline set.
     * <p>
     * {@code withForcedSolidModelPhase()} mirrors what vanilla does for its own plain-GLINT
     * render types ({@code trimmed_armor_glint}, {@code patterned_shield_glint}).
     */
    private RenderType createItemGlintLayer(String kind) {
        RenderSetup.RenderSetupBuilder builder = RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
                .withTexture("Sampler0", this.texture)
                .setTextureTransform(getItemTextureTransform())
                .withForcedSolidModelPhase();

        return RenderLayerInvoker.citresewn$of("citresewn_" + kind + "_" + this.texture, builder.createRenderSetup());
    }

    private TextureTransform getItemTextureTransform() {
        if (this.itemTextureTransform == null)
            this.itemTextureTransform = createTextureTransform("citresewn_glint_texturing_" + this.texture, 0.16f);
        return this.itemTextureTransform;
    }

    private TextureTransform getArmorTextureTransform() {
        if (this.armorTextureTransform == null)
            this.armorTextureTransform = createTextureTransform("citresewn_armor_glint_texturing_" + this.texture, 8.0f);
        return this.armorTextureTransform;
    }

    private TextureTransform createTextureTransform(String name, float scale) {
        return new TextureTransform(name, () -> {
            Minecraft client = Minecraft.getInstance();
            double speedMultiplier = client.options.glintSpeed().get() * 8.0d * CITResewnConfig.INSTANCE.type_enchantment_scroll_multiplier * this.speed;
            long time = (long) (Util.getMillis() * speedMultiplier);
            long primaryPeriod = Math.max(1L, Math.round(110000.0d * this.duration));
            long secondaryPeriod = Math.max(1L, Math.round(30000.0d * this.duration));
            float primaryOffset = (time % primaryPeriod) / (float) primaryPeriod;
            float secondaryOffset = (time % secondaryPeriod) / (float) secondaryPeriod;

            return new Matrix4f()
                    .translation(-primaryOffset, secondaryOffset, 0.0f)
                    .rotateZ((float) Math.toRadians(this.rotation))
                    .scale(scale);
        });
    }

    private void warnIfPresent(PropertyGroup properties, String key, String message) {
        for (PropertyValue propertyValue : properties.get("citresewn", key)) {
            warn(message, propertyValue, properties);
            break;
        }
    }

    public static class Container extends CITTypeContainer<TypeEnchantment> implements CITGlobalProperties {
        private final List<CIT<TypeEnchantment>> loaded = new ArrayList<>();

        public Container() {
            super(TypeEnchantment.class, TypeEnchantment::new, "enchantment");
        }

        @Override
        public void load(List<CIT<TypeEnchantment>> parsedCITs) {
            loaded.clear();
            loaded.addAll(parsedCITs);
            loaded.sort(Comparator.comparingInt(cit -> cit.type.layer));
        }

        @Override
        public void dispose() {
            loaded.clear();
        }

        public List<CIT<TypeEnchantment>> getCITs(CITContext context) {
            return resolveRefs(((CITCacheEnchantment) (Object) context.stack).citresewn$getCacheTypeEnchantment().get(context));
        }

        public List<CIT<TypeEnchantment>> getCITs(ItemStack stack, Level world, LivingEntity entity) {
            return resolveRefs(((CITCacheEnchantment) (Object) stack).citresewn$getCacheTypeEnchantment().get(stack, world, entity));
        }

        public List<CIT<TypeEnchantment>> getCITs(ItemStack stack) {
            return resolveRefs(((CITCacheEnchantment) (Object) stack).citresewn$getCacheTypeEnchantment().get(stack, null, null));
        }

        private static List<CIT<TypeEnchantment>> resolveRefs(List<WeakReference<CIT<TypeEnchantment>>> refs) {
            int size = refs.size();
            if (size == 0)
                return List.of();
            if (size == 1) {
                CIT<TypeEnchantment> only = refs.get(0).get();
                return only == null ? List.of() : List.of(only);
            }

            List<CIT<TypeEnchantment>> cits = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                CIT<TypeEnchantment> cit = refs.get(i).get();
                if (cit != null)
                    cits.add(cit);
            }
            return cits.isEmpty() ? List.of() : cits;
        }

        public List<CIT<TypeEnchantment>> getRealTimeCITs(CITContext context) {
            List<CIT<TypeEnchantment>> cits = new ArrayList<>();
            for (CIT<TypeEnchantment> cit : this.loaded)
                if (cit.test(context))
                    cits.add(cit);

            return cits;
        }

        @Override
        public void globalProperty(String key, PropertyValue value) {
        }
    }

    public interface CITCacheEnchantment {
        CITCache.MultiList<TypeEnchantment> citresewn$getCacheTypeEnchantment();
    }

    public interface CITEnchantmentRenderState {
        List<CIT<TypeEnchantment>> citresewn$getTypeEnchantments();
        void citresewn$setTypeEnchantments(List<CIT<TypeEnchantment>> enchantments);
    }
}
